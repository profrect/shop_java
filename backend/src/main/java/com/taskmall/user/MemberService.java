package com.taskmall.user;

import com.taskmall.commission.CommissionRecordResponse;
import com.taskmall.common.BusinessException;
import com.taskmall.commission.CommissionService;
import com.taskmall.securityaccount.LoginLog;
import com.taskmall.securityaccount.LoginLogRepository;
import com.taskmall.securityaccount.LoginLogResponse;
import com.taskmall.vip.VipLevelRepository;
import com.taskmall.wallet.UserWallet;
import com.taskmall.wallet.UserWalletRepository;
import com.taskmall.wallet.WalletLedger;
import com.taskmall.wallet.WalletLedgerDirection;
import com.taskmall.wallet.WalletLedgerRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class MemberService {

    private static final String DEFAULT_MEMBER_GROUP = "默认";
    private static final String DEFAULT_LANGUAGE_CODE = "zh-CN";
    private static final String INVITE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final UserRepository userRepository;
    private final UserWalletRepository walletRepository;
    private final WalletLedgerRepository walletLedgerRepository;
    private final LoginLogRepository loginLogRepository;
    private final CommissionService commissionService;
    private final KycApplicationRepository kycApplicationRepository;
    private final VipLevelRepository vipLevelRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * 注入用户、钱包、返佣和实名申请依赖，会员中心聚合资料、资金、团队、邀请收益和实名状态数据。
     */
    public MemberService(
            UserRepository userRepository,
            UserWalletRepository walletRepository,
            WalletLedgerRepository walletLedgerRepository,
            LoginLogRepository loginLogRepository,
            CommissionService commissionService,
            KycApplicationRepository kycApplicationRepository,
            VipLevelRepository vipLevelRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.walletLedgerRepository = walletLedgerRepository;
        this.loginLogRepository = loginLogRepository;
        this.commissionService = commissionService;
        this.kycApplicationRepository = kycApplicationRepository;
        this.vipLevelRepository = vipLevelRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 查询当前会员资料。未找到用户时中断请求，避免前端继续使用失效登录态展示错误数据。
     */
    @Transactional(readOnly = true)
    public MemberProfile profile(Long userId) {
        return userRepository.findById(userId)
                .map(MemberProfile::from)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
    }

    /**
     * 查询当前用户团队概览。团队关系以注册时写入的 parentId 为准，避免后续改邀请码影响历史归属。
     */
    @Transactional(readOnly = true)
    public TeamOverview teamOverview(Long userId) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        var directMembers = userRepository.findByParentIdOrderByIdDesc(userId).stream()
                .map(TeamMemberResponse::from)
                .toList();
        return new TeamOverview(user.getInviteCode(), directMembers.size(), directMembers);
    }

    /**
     * 查询当前用户邀请返佣记录，资金来源和到账金额由返佣服务统一口径返回。
     */
    @Transactional(readOnly = true)
    public List<CommissionRecordResponse> commissionRecords(Long userId) {
        return commissionService.myRecords(userId);
    }

    /**
     * 查询当前用户最新实名申请，前台用它展示材料提交状态和驳回原因。
     */
    @Transactional(readOnly = true)
    public KycApplicationResponse latestKycApplication(Long userId) {
        return kycApplicationRepository.findFirstByUserIdOrderByIdDesc(userId)
                .map(application -> KycApplicationResponse.from(application, userRepository.findById(userId).orElse(null)))
                .orElse(null);
    }

    /**
     * 用户提交实名材料。用户行锁串行化实名状态，避免提现准入和重复提交并发错位。
     */
    @Transactional
    public KycApplicationResponse submitKycApplication(Long userId, SubmitKycApplicationRequest request) {
        var user = userRepository.findLockedById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        if (user.getKycStatus() == KycStatus.VERIFIED) {
            throw new BusinessException("KYC_ALREADY_VERIFIED", "实名已通过，无需重复提交");
        }
        if (kycApplicationRepository.existsByUserIdAndStatus(userId, KycStatus.PENDING)) {
            throw new BusinessException("KYC_PENDING_EXISTS", "已有实名申请正在审核");
        }

        var application = new KycApplication();
        application.setUserId(userId);
        application.setRealName(request.realName().trim());
        application.setDocumentType(request.documentType());
        application.setDocumentNo(request.documentNo().trim());
        application.setFrontImageUrl(request.frontImageUrl().trim());
        application.setBackImageUrl(cleanOptional(request.backImageUrl()));
        application.setHoldImageUrl(cleanOptional(request.holdImageUrl()));
        application.setStatus(KycStatus.PENDING);
        user.setKycStatus(KycStatus.PENDING);
        userRepository.save(user);
        return KycApplicationResponse.from(kycApplicationRepository.save(application), user);
    }

    /**
     * 后台查询全部实名申请，合并用户账号，方便审核人员按账号定位申请归属。
     */
    @Transactional(readOnly = true)
    public List<KycApplicationResponse> adminKycApplications() {
        var applications = kycApplicationRepository.findAllByOrderByIdDesc();
        var usersById = usersById(applications.stream().map(KycApplication::getUserId).toList());
        return applications.stream()
                .map(application -> KycApplicationResponse.from(application, usersById.get(application.getUserId())))
                .toList();
    }

    /**
     * 后台审核实名申请。申请行锁和用户行锁同时持有，保证审核结论和用户风控状态一致提交。
     */
    @Transactional
    public KycApplicationResponse reviewKycApplication(Long applicationId, Long reviewerId, ReviewKycApplicationRequest request) {
        if (request.status() != KycStatus.VERIFIED && request.status() != KycStatus.REJECTED) {
            throw new BusinessException("INVALID_KYC_REVIEW_STATUS", "实名审核只能通过或驳回");
        }

        var application = kycApplicationRepository.findLockedById(applicationId)
                .orElseThrow(() -> new BusinessException("KYC_APPLICATION_NOT_FOUND", "实名申请不存在"));
        if (application.getStatus() != KycStatus.PENDING) {
            throw new BusinessException("KYC_APPLICATION_REVIEWED", "实名申请已审核");
        }

        var user = userRepository.findLockedById(application.getUserId())
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        application.setStatus(request.status());
        application.setReviewRemark(cleanOptional(request.remark()));
        application.setReviewedBy(reviewerId);
        application.setReviewedAt(java.time.Instant.now());
        user.setKycStatus(request.status());
        userRepository.save(user);
        return KycApplicationResponse.from(kycApplicationRepository.save(application), user);
    }

    /**
     * 后台查询会员运营概览，聚合会员状态和钱包余额，不产生任何业务写入。
     */
    @Transactional(readOnly = true)
    public MemberOpsOverviewResponse memberOpsOverview() {
        return new MemberOpsOverviewResponse(
                userRepository.count(),
                userRepository.countByStatus(UserStatus.ACTIVE),
                userRepository.countByStatus(UserStatus.DISABLED),
                userRepository.countByKycStatus(KycStatus.VERIFIED),
                walletRepository.sumAvailableBalance(),
                walletRepository.sumFrozenBalance()
        );
    }

    /**
     * 后台查询会员运营列表，合并钱包余额、直属人数和最近登录来源，保持只读运营视图。
     */
    @Transactional(readOnly = true)
    public List<MemberOpsMemberResponse> memberOpsMembers() {
        var users = userRepository.findAllByOrderByIdDesc();
        var walletsByUserId = walletsByUserId(users.stream().map(User::getId).toList());
        return users.stream()
                .map(user -> toMemberOpsMember(user, walletsByUserId.get(user.getId())))
                .toList();
    }

    /**
     * 后台查询单会员运营详情，包含近期钱包流水、登录记录和直属下级，只用于排查与运营辅助。
     */
    @Transactional(readOnly = true)
    public MemberOpsDetailResponse memberOpsDetail(Long userId) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        var wallet = walletRepository.findByUserId(userId).orElse(null);
        var ledgers = walletLedgerRepository.findTop50ByUserIdOrderByIdDesc(userId);
        var incomeAmount = ledgers.stream()
                .filter(ledger -> ledger.getDirection() == WalletLedgerDirection.IN || ledger.getDirection() == WalletLedgerDirection.UNFREEZE)
                .map(WalletLedger::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        var outcomeAmount = ledgers.stream()
                .filter(ledger -> ledger.getDirection() == WalletLedgerDirection.OUT || ledger.getDirection() == WalletLedgerDirection.FREEZE)
                .map(WalletLedger::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new MemberOpsDetailResponse(
                toMemberOpsMember(user, wallet),
                incomeAmount,
                outcomeAmount,
                ledgers.stream().map(this::toMemberOpsLedger).toList(),
                loginLogRepository.findTop20ByUserIdOrderByIdDesc(userId).stream().map(LoginLogResponse::from).toList(),
                userRepository.findByParentIdOrderByIdDesc(userId).stream()
                        .map(child -> new MemberOpsTeamMemberResponse(child.getId(), child.getAccount(), child.getVipLevel(), child.getStatus().name(), child.getCreatedAt()))
                        .toList()
        );
    }

    /**
     * 后台查询会员管理筛选项，提供全部、VIP 和分组快捷标签。
     */
    @Transactional(readOnly = true)
    public List<MemberFilterOptionResponse> memberFilterOptions() {
        var options = new java.util.ArrayList<MemberFilterOptionResponse>();
        options.add(new MemberFilterOptionResponse("ALL", "全部", userRepository.count()));
        var maxVipLevel = Math.max(0, userRepository.maxVipLevel());
        for (var level = 0; level <= maxVipLevel; level++) {
            options.add(new MemberFilterOptionResponse("VIP" + level, "VIP" + level, userRepository.countByVipLevel(level)));
        }
        userRepository.findDistinctMemberGroups().stream()
                .filter(group -> group != null && !group.isBlank())
                .forEach(group -> options.add(new MemberFilterOptionResponse("GROUP:" + group, group, userRepository.countByMemberGroup(group))));
        return options;
    }

    /**
     * 后台新增普通会员。该入口只创建账号和空钱包，不写余额，资金仍必须走充值、任务和账变链路。
     */
    @Transactional
    public AdminMemberResponse createAdminMember(CreateAdminMemberRequest request) {
        var account = normalizeAccount(request.account());
        if (userRepository.existsByAccount(account)) {
            throw new BusinessException("ACCOUNT_EXISTS", "账号已存在");
        }
        var vipLevel = request.vipLevel() == null ? 0 : request.vipLevel();
        if (vipLevel < 0 || vipLevelRepository.findByLevelNo(vipLevel).isEmpty()) {
            throw new BusinessException("VIP_LEVEL_NOT_FOUND", "目标 VIP 等级不存在");
        }

        var user = new User();
        user.setAccount(account);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setPasswordUpdatedAt(Instant.now());
        user.setInviteCode(nextInviteCode());
        user.setVipLevel(vipLevel);
        user.setStatus(request.status() == null ? UserStatus.ACTIVE : request.status());
        user.setMemberGroup(normalizeGroup(request.memberGroup()));
        user.setLanguageCode(normalizeLanguage(request.languageCode()));
        user.setWithdrawEnabled(defaultTrue(request.withdrawEnabled()));
        user.setTaskEnabled(defaultTrue(request.taskEnabled()));
        user.setUpgradeRebateEnabled(defaultTrue(request.upgradeRebateEnabled()));
        user.setInviteEnabled(defaultTrue(request.inviteEnabled()));
        bindAdminParent(user, request.parentId(), request.parentInviteCode());

        var savedUser = userRepository.save(user);
        var wallet = new UserWallet();
        wallet.setUserId(savedUser.getId());
        return AdminMemberResponse.from(savedUser, walletRepository.save(wallet));
    }

    /**
     * 后台查询单会员详情，复用会员运营详情模型，包含近期账变、登录轨迹和直属下级。
     */
    @Transactional(readOnly = true)
    public MemberOpsDetailResponse adminMemberDetail(Long userId) {
        return memberOpsDetail(userId);
    }

    /**
     * 后台更新单会员控制项。状态、分组和业务开关只影响后续业务，不回写历史订单和流水。
     */
    @Transactional
    public AdminMemberResponse updateControls(Long userId, UpdateMemberControlsRequest request) {
        var user = userRepository.findLockedById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        applyControls(user, request.status(), request.languageCode(), request.memberGroup(), request.withdrawEnabled(), request.taskEnabled(), request.upgradeRebateEnabled(), request.inviteEnabled());
        userRepository.save(user);
        var wallet = walletRepository.findByUserId(userId).orElse(null);
        return AdminMemberResponse.from(user, wallet);
    }

    /**
     * 后台批量更新会员控制项。该操作不直接改钱，只维护账号状态、分组和后续业务准入开关。
     */
    @Transactional
    public BatchUpdateMemberControlsResponse batchUpdateControls(BatchUpdateMemberControlsRequest request) {
        var userIds = normalizeIds(request.userIds());
        var accountInputs = normalizeAccounts(request.accounts());
        if (userIds.isEmpty() && accountInputs.isEmpty()) {
            throw new BusinessException("MEMBER_BATCH_TARGET_EMPTY", "请选择会员或输入会员账号");
        }
        var usersById = userIds.isEmpty()
                ? Collections.<Long, User>emptyMap()
                : userRepository.findAllById(userIds).stream().collect(Collectors.toMap(User::getId, Function.identity()));
        var usersByAccount = accountInputs.stream()
                .map(account -> userRepository.findByAccount(normalizeAccount(account)).orElse(null))
                .filter(user -> user != null)
                .collect(Collectors.toMap(User::getAccount, Function.identity(), (left, right) -> left));
        var missingAccounts = accountInputs.stream()
                .map(this::normalizeAccount)
                .filter(account -> !usersByAccount.containsKey(account))
                .toList();
        var targetUsers = java.util.stream.Stream.concat(usersById.values().stream(), usersByAccount.values().stream())
                .collect(Collectors.toMap(User::getId, Function.identity(), (left, right) -> left))
                .values()
                .stream()
                .toList();
        if (targetUsers.isEmpty()) {
            throw new BusinessException("MEMBER_BATCH_TARGET_NOT_FOUND", "没有匹配到可调整的会员");
        }

        var updatedUsers = targetUsers.stream()
                .map(user -> {
                    var locked = userRepository.findLockedById(user.getId())
                            .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
                    applyControls(locked, request.status(), request.languageCode(), request.memberGroup(), request.withdrawEnabled(), request.taskEnabled(), request.upgradeRebateEnabled(), request.inviteEnabled());
                    return userRepository.save(locked);
                })
                .toList();
        var walletsByUserId = walletsByUserId(updatedUsers.stream().map(User::getId).toList());
        var responses = updatedUsers.stream()
                .map(user -> AdminMemberResponse.from(user, walletsByUserId.get(user.getId())))
                .toList();
        return new BatchUpdateMemberControlsResponse(responses.size(), responses, missingAccounts);
    }

    /**
     * 后台查询会员列表，并合并钱包余额，方便运营同时查看账号状态和资金状态。
     */
    @Transactional(readOnly = true)
    public List<AdminMemberResponse> adminMembers(String keyword, Integer vipLevel, UserStatus status, KycStatus kycStatus, String memberGroup) {
        var users = userRepository.findAllByOrderByIdDesc().stream()
                .filter(user -> matchesKeyword(user, keyword))
                .filter(user -> vipLevel == null || vipLevel.equals(user.getVipLevel()))
                .filter(user -> status == null || status == user.getStatus())
                .filter(user -> kycStatus == null || kycStatus == user.getKycStatus())
                .filter(user -> isBlank(memberGroup) || normalizeGroup(memberGroup).equals(user.getMemberGroup()))
                .toList();
        var walletsByUserId = walletsByUserId(users.stream().map(User::getId).toList());
        return users.stream()
                .map(user -> AdminMemberResponse.from(user, walletsByUserId.get(user.getId())))
                .toList();
    }

    /**
     * 后台查询会员列表，并合并钱包余额，方便运营同时查看账号状态和资金状态。
     */
    @Transactional(readOnly = true)
    public List<AdminMemberResponse> adminMembers() {
        return adminMembers(null, null, null, null, null);
    }

    /**
     * 后台更新会员状态。禁用账号会阻断后续登录，用于风控或违规账号处理。
     */
    @Transactional
    public AdminMemberResponse updateStatus(Long userId, UserStatus status) {
        var user = userRepository.findLockedById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        user.setStatus(status);
        userRepository.save(user);
        var wallet = walletRepository.findByUserId(userId).orElse(null);
        return AdminMemberResponse.from(user, wallet);
    }

    /**
     * 后台更新实名状态。使用用户行锁串行化审核结果，避免多个后台操作员同时改写审核结论。
     */
    @Transactional
    public AdminMemberResponse updateKycStatus(Long userId, KycStatus status) {
        var user = userRepository.findLockedById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        user.setKycStatus(status);
        userRepository.save(user);
        var wallet = walletRepository.findByUserId(userId).orElse(null);
        return AdminMemberResponse.from(user, wallet);
    }

    /**
     * 后台批量调整会员 VIP 等级。该操作不走购买扣款链路，只用于运营人工修正等级口径。
     */
    @Transactional
    public BatchUpdateMemberVipResponse batchUpdateVip(BatchUpdateMemberVipRequest request) {
        var targetLevel = request.targetVipLevel();
        if (targetLevel == null || targetLevel < 0) {
            throw new BusinessException("VIP_LEVEL_INVALID", "目标 VIP 等级无效");
        }
        if (vipLevelRepository.findByLevelNo(targetLevel).isEmpty()) {
            throw new BusinessException("VIP_LEVEL_NOT_FOUND", "目标 VIP 等级不存在");
        }

        var userIds = normalizeIds(request.userIds());
        var accountInputs = normalizeAccounts(request.accounts());
        if (userIds.isEmpty() && accountInputs.isEmpty()) {
            throw new BusinessException("MEMBER_BATCH_TARGET_EMPTY", "请选择会员或输入会员账号");
        }

        var usersById = userIds.isEmpty()
                ? Collections.<Long, User>emptyMap()
                : userRepository.findAllById(userIds).stream().collect(Collectors.toMap(User::getId, Function.identity()));
        var usersByAccount = accountInputs.stream()
                .map(account -> userRepository.findByAccount(account).orElse(null))
                .filter(user -> user != null)
                .collect(Collectors.toMap(User::getAccount, Function.identity(), (left, right) -> left));
        var missingAccounts = accountInputs.stream()
                .filter(account -> !usersByAccount.containsKey(account))
                .toList();

        var targetUsers = java.util.stream.Stream.concat(usersById.values().stream(), usersByAccount.values().stream())
                .collect(Collectors.toMap(User::getId, Function.identity(), (left, right) -> left))
                .values()
                .stream()
                .toList();
        if (targetUsers.isEmpty()) {
            throw new BusinessException("MEMBER_BATCH_TARGET_NOT_FOUND", "没有匹配到可调整的会员");
        }

        var updatedUsers = targetUsers.stream()
                .map(user -> {
                    var locked = userRepository.findLockedById(user.getId())
                            .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
                    locked.setVipLevel(targetLevel);
                    return userRepository.save(locked);
                })
                .toList();
        var walletsByUserId = walletsByUserId(updatedUsers.stream().map(User::getId).toList());
        var responses = updatedUsers.stream()
                .map(user -> AdminMemberResponse.from(user, walletsByUserId.get(user.getId())))
                .toList();
        return new BatchUpdateMemberVipResponse(targetLevel, responses.size(), responses, missingAccounts);
    }

    /**
     * 将会员、钱包和最近登录信息合并为会员运营列表项。
     */
    private MemberOpsMemberResponse toMemberOpsMember(User user, UserWallet wallet) {
        var latestLogin = loginLogRepository.findTop1ByUserIdOrderByIdDesc(user.getId()).stream().findFirst().orElse(null);
        return new MemberOpsMemberResponse(
                user.getId(),
                user.getAccount(),
                user.getVipLevel(),
                user.getStatus().name(),
                user.getKycStatus().name(),
                user.getInviteCode(),
                user.getParentId(),
                userRepository.countByParentId(user.getId()),
                wallet == null ? BigDecimal.ZERO : wallet.getAvailableBalance(),
                wallet == null ? BigDecimal.ZERO : wallet.getFrozenBalance(),
                latestLogin == null ? null : latestLogin.getCreatedAt(),
                latestLogin == null ? null : latestLogin.getIpAddress(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    /**
     * 将钱包账变转换为会员运营只读展示项。
     */
    private MemberOpsLedgerResponse toMemberOpsLedger(WalletLedger ledger) {
        return new MemberOpsLedgerResponse(
                ledger.getId(),
                ledger.getUserId(),
                ledger.getBizType(),
                ledger.getBizNo(),
                ledger.getDirection(),
                ledger.getAmount(),
                ledger.getBalanceAfter(),
                ledger.getRemark(),
                ledger.getCreatedAt()
        );
    }

    /**
     * 按用户 ID 聚合钱包数据，会员列表缺失钱包时按零余额展示并保留用户记录。
     */
    private java.util.Map<Long, UserWallet> walletsByUserId(List<Long> userIds) {
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return walletRepository.findByUserIdIn(userIds).stream()
                .collect(Collectors.toMap(UserWallet::getUserId, Function.identity()));
    }

    /**
     * 按用户 ID 聚合用户资料，实名审核列表用它补齐申请账号信息。
     */
    private java.util.Map<Long, User> usersById(List<Long> userIds) {
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return userRepository.findAllById(userIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));
    }

    /**
     * 去重并清理用户 ID，批量调整时保留运营输入顺序对应的唯一用户集合。
     */
    private List<Long> normalizeIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return ids.stream()
                .filter(id -> id != null && id > 0)
                .distinct()
                .toList();
    }

    /**
     * 去重并清理会员账号，空行会被忽略，未命中的账号会在响应中返回给后台复核。
     */
    private List<String> normalizeAccounts(List<String> accounts) {
        if (accounts == null || accounts.isEmpty()) {
            return List.of();
        }
        return accounts.stream()
                .filter(account -> account != null && !account.isBlank())
                .map(this::normalizeAccount)
                .distinct()
                .toList();
    }

    /**
     * 统一规范化会员账号，后台新增和批量输入与注册登录保持同一口径。
     */
    private String normalizeAccount(String account) {
        if (account == null || account.isBlank()) {
            throw new BusinessException("ACCOUNT_REQUIRED", "会员账号不能为空");
        }
        return account.trim().toLowerCase();
    }

    /**
     * 生成唯一邀请码。后台新增会员和前台注册共用同样长度和字符集。
     */
    private String nextInviteCode() {
        for (var attempts = 0; attempts < 10; attempts++) {
            var code = randomInviteCode();
            if (!userRepository.existsByInviteCode(code)) {
                return code;
            }
        }
        throw new BusinessException("INVITE_CODE_GENERATE_FAILED", "邀请码生成失败");
    }

    /**
     * 生成 8 位随机邀请码，去掉容易混淆的字符。
     */
    private String randomInviteCode() {
        var builder = new StringBuilder(8);
        for (var index = 0; index < 8; index++) {
            builder.append(INVITE_ALPHABET.charAt(secureRandom.nextInt(INVITE_ALPHABET.length())));
        }
        return builder.toString();
    }

    /**
     * 后台新增会员时绑定上级，支持直接填上级 ID 或邀请码，但不能同时指定两个不一致的上级。
     */
    private void bindAdminParent(User user, Long parentId, String parentInviteCode) {
        User parentById = null;
        User parentByInviteCode = null;
        if (parentId != null) {
            if (parentId <= 0) {
                throw new BusinessException("PARENT_USER_INVALID", "上级会员无效");
            }
            parentById = userRepository.findById(parentId)
                    .orElseThrow(() -> new BusinessException("PARENT_USER_NOT_FOUND", "上级会员不存在"));
        }
        if (parentInviteCode != null && !parentInviteCode.isBlank()) {
            parentByInviteCode = userRepository.findByInviteCode(parentInviteCode.trim().toUpperCase())
                    .orElseThrow(() -> new BusinessException("PARENT_INVITE_CODE_INVALID", "上级邀请码无效"));
        }
        if (parentById != null && parentByInviteCode != null && !parentById.getId().equals(parentByInviteCode.getId())) {
            throw new BusinessException("PARENT_USER_CONFLICT", "上级 ID 与邀请码不一致");
        }
        var parent = parentById == null ? parentByInviteCode : parentById;
        if (parent != null) {
            if (!Boolean.TRUE.equals(parent.getInviteEnabled())) {
                throw new BusinessException("PARENT_INVITE_DISABLED", "上级邀请码已停用");
            }
            user.setParentId(parent.getId());
        }
    }

    /**
     * 应用后台会员控制项。空字段表示不改变原值，布尔字段支持明确打开或关闭。
     */
    private void applyControls(
            User user,
            UserStatus status,
            String languageCode,
            String memberGroup,
            Boolean withdrawEnabled,
            Boolean taskEnabled,
            Boolean upgradeRebateEnabled,
            Boolean inviteEnabled
    ) {
        if (status != null) {
            user.setStatus(status);
        }
        if (languageCode != null) {
            user.setLanguageCode(normalizeLanguage(languageCode));
        }
        if (memberGroup != null) {
            user.setMemberGroup(normalizeGroup(memberGroup));
        }
        if (withdrawEnabled != null) {
            user.setWithdrawEnabled(withdrawEnabled);
        }
        if (taskEnabled != null) {
            user.setTaskEnabled(taskEnabled);
        }
        if (upgradeRebateEnabled != null) {
            user.setUpgradeRebateEnabled(upgradeRebateEnabled);
        }
        if (inviteEnabled != null) {
            user.setInviteEnabled(inviteEnabled);
        }
    }

    /**
     * 会员分组空白时统一进入默认分组，避免后台筛选出现多个空值口径。
     */
    private String normalizeGroup(String memberGroup) {
        if (memberGroup == null || memberGroup.isBlank()) {
            return DEFAULT_MEMBER_GROUP;
        }
        return memberGroup.trim();
    }

    /**
     * 语言编码空白时使用默认语言，后台仅做长度边界，不绑定具体语言表。
     */
    private String normalizeLanguage(String languageCode) {
        if (languageCode == null || languageCode.isBlank()) {
            return DEFAULT_LANGUAGE_CODE;
        }
        return languageCode.trim();
    }

    /**
     * 后台新增会员的业务开关默认开启，只有明确传 false 时才关闭。
     */
    private Boolean defaultTrue(Boolean value) {
        return value == null || value;
    }

    /**
     * 会员列表关键词支持账号、邀请码和 ID 精确命中，便于后台快速定位。
     */
    private boolean matchesKeyword(User user, String keyword) {
        if (isBlank(keyword)) {
            return true;
        }
        var normalized = keyword.trim().toLowerCase();
        return user.getId().toString().equals(normalized)
                || user.getAccount().toLowerCase().contains(normalized)
                || user.getInviteCode().toLowerCase().contains(normalized);
    }

    /**
     * 判断文本是否为空白，服务层筛选和配置清理共用。
     */
    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    /**
     * 清理可选文本字段，空字符串统一存为空值，避免材料和审核备注出现无意义空白。
     */
    private String cleanOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
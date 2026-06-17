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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class MemberService {

    private final UserRepository userRepository;
    private final UserWalletRepository walletRepository;
    private final WalletLedgerRepository walletLedgerRepository;
    private final LoginLogRepository loginLogRepository;
    private final CommissionService commissionService;
    private final KycApplicationRepository kycApplicationRepository;
    private final VipLevelRepository vipLevelRepository;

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
            VipLevelRepository vipLevelRepository
    ) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.walletLedgerRepository = walletLedgerRepository;
        this.loginLogRepository = loginLogRepository;
        this.commissionService = commissionService;
        this.kycApplicationRepository = kycApplicationRepository;
        this.vipLevelRepository = vipLevelRepository;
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
     * 后台查询会员列表，并合并钱包余额，方便运营同时查看账号状态和资金状态。
     */
    @Transactional(readOnly = true)
    public List<AdminMemberResponse> adminMembers() {
        var users = userRepository.findAllByOrderByIdDesc();
        var walletsByUserId = walletsByUserId(users.stream().map(User::getId).toList());
        return users.stream()
                .map(user -> AdminMemberResponse.from(user, walletsByUserId.get(user.getId())))
                .toList();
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
                .map(String::trim)
                .distinct()
                .toList();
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
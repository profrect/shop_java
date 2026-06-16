package com.taskmall.user;

import com.taskmall.commission.CommissionRecordResponse;
import com.taskmall.common.BusinessException;
import com.taskmall.commission.CommissionService;
import com.taskmall.wallet.UserWallet;
import com.taskmall.wallet.UserWalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class MemberService {

    private final UserRepository userRepository;
    private final UserWalletRepository walletRepository;
    private final CommissionService commissionService;
    private final KycApplicationRepository kycApplicationRepository;

    /**
     * 注入用户、钱包、返佣和实名申请依赖，会员中心聚合资料、资金、团队、邀请收益和实名状态数据。
     */
    public MemberService(
            UserRepository userRepository,
            UserWalletRepository walletRepository,
            CommissionService commissionService,
            KycApplicationRepository kycApplicationRepository
    ) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.commissionService = commissionService;
        this.kycApplicationRepository = kycApplicationRepository;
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
     * 清理可选文本字段，空字符串统一存为空值，避免材料和审核备注出现无意义空白。
     */
    private String cleanOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
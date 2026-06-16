package com.taskmall.securityaccount;

import com.taskmall.common.BusinessException;
import com.taskmall.risk.RiskControlService;
import com.taskmall.user.User;
import com.taskmall.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * 账号安全服务，集中处理登录密码、资金密码、找回密码、Google Auth 和 Telegram 绑定边界。
 */
@Service
public class AccountSecurityService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final LoginLogRepository loginLogRepository;
    private final PasswordResetRequestRepository passwordResetRequestRepository;
    private final RiskControlService riskControlService;

    /**
     * 注入用户、密码散列、安全日志和找回申请依赖，敏感凭据变更统一在服务层加锁处理。
     */
    public AccountSecurityService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            LoginLogRepository loginLogRepository,
            PasswordResetRequestRepository passwordResetRequestRepository,
            RiskControlService riskControlService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.loginLogRepository = loginLogRepository;
        this.passwordResetRequestRepository = passwordResetRequestRepository;
        this.riskControlService = riskControlService;
    }

    /**
     * 查询当前用户账号安全概览。响应只返回绑定状态，不泄露密码哈希和 Google Auth 密钥。
     */
    @Transactional(readOnly = true)
    public AccountSecurityOverview overview(Long userId) {
        return AccountSecurityOverview.from(findUser(userId));
    }

    /**
     * 修改登录密码。先锁定用户并校验旧密码，防止登录态被盗后直接覆盖登录凭据。
     */
    @Transactional
    public AccountSecurityOverview changeLoginPassword(Long userId, ChangeLoginPasswordRequest request) {
        riskControlService.ensureSensitiveOperationAllowed(userId, "CHANGE_LOGIN_PASSWORD", false);
        var user = lockUser(userId);
        if (!passwordEncoder.matches(request.oldPassword(), user.getPasswordHash())) {
            throw new BusinessException("INVALID_OLD_PASSWORD", "原登录密码错误");
        }
        if (passwordEncoder.matches(request.newPassword(), user.getPasswordHash())) {
            throw new BusinessException("PASSWORD_UNCHANGED", "新登录密码不能与原密码相同");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setPasswordUpdatedAt(Instant.now());
        return AccountSecurityOverview.from(userRepository.save(user));
    }

    /**
     * 设置或修改资金密码。已有资金密码时必须校验旧资金密码，防止绕过二次资金凭据。
     */
    @Transactional
    public AccountSecurityOverview setFundPassword(Long userId, SetFundPasswordRequest request) {
        var user = lockUser(userId);
        riskControlService.ensureSensitiveOperationAllowed(userId, "SET_FUND_PASSWORD", hasFundPassword(user));
        if (hasFundPassword(user)) {
            if (request.oldFundPassword() == null || request.oldFundPassword().isBlank()) {
                throw new BusinessException("OLD_FUND_PASSWORD_REQUIRED", "请输入原资金密码");
            }
            if (!passwordEncoder.matches(request.oldFundPassword(), user.getFundPasswordHash())) {
                throw new BusinessException("INVALID_OLD_FUND_PASSWORD", "原资金密码错误");
            }
            if (passwordEncoder.matches(request.newFundPassword(), user.getFundPasswordHash())) {
                throw new BusinessException("FUND_PASSWORD_UNCHANGED", "新资金密码不能与原资金密码相同");
            }
        }
        user.setFundPasswordHash(passwordEncoder.encode(request.newFundPassword()));
        user.setFundPasswordUpdatedAt(Instant.now());
        return AccountSecurityOverview.from(userRepository.save(user));
    }

    /**
     * 校验提现等资金动作的资金密码。该方法不改余额，只在资金链路冻结前做强准入判断。
     */
    @Transactional(readOnly = true)
    public void verifyFundPassword(Long userId, String fundPassword) {
        var user = findUser(userId);
        if (!hasFundPassword(user)) {
            throw new BusinessException("FUND_PASSWORD_NOT_SET", "请先设置资金密码");
        }
        if (fundPassword == null || fundPassword.isBlank() || !passwordEncoder.matches(fundPassword, user.getFundPasswordHash())) {
            throw new BusinessException("INVALID_FUND_PASSWORD", "资金密码错误");
        }
    }

    /**
     * 绑定 Google Auth 数据边界。当前不接真实第三方校验，先保存后续可替换的密钥和启用状态。
     */
    @Transactional
    public AccountSecurityOverview bindGoogleAuth(Long userId, BindGoogleAuthRequest request) {
        var user = lockUser(userId);
        user.setGoogleAuthSecret(request.secret().trim());
        user.setGoogleAuthEnabled(true);
        return AccountSecurityOverview.from(userRepository.save(user));
    }

    /**
     * 关闭 Google Auth。关闭时同时清空密钥，避免旧密钥在后续二次校验接入后被继续信任。
     */
    @Transactional
    public AccountSecurityOverview disableGoogleAuth(Long userId) {
        var user = lockUser(userId);
        user.setGoogleAuthEnabled(false);
        user.setGoogleAuthSecret(null);
        return AccountSecurityOverview.from(userRepository.save(user));
    }

    /**
     * 绑定 Telegram 信息。当前只保存用户标识，后续 Bot 授权回调可替换这一保存边界。
     */
    @Transactional
    public AccountSecurityOverview bindTelegram(Long userId, BindTelegramRequest request) {
        var username = cleanOptional(request.username());
        var chatId = cleanOptional(request.chatId());
        if (username == null && chatId == null) {
            throw new BusinessException("TELEGRAM_BINDING_REQUIRED", "请填写 Telegram 用户名或 Chat ID");
        }
        var user = lockUser(userId);
        user.setTelegramUsername(username);
        user.setTelegramChatId(chatId);
        return AccountSecurityOverview.from(userRepository.save(user));
    }

    /**
     * 查询当前用户最近登录日志，帮助用户识别是否存在陌生设备或异常登录。
     */
    @Transactional(readOnly = true)
    public List<LoginLogResponse> myLoginLogs(Long userId) {
        return loginLogRepository.findTop20ByUserIdOrderByIdDesc(userId).stream()
                .map(LoginLogResponse::from)
                .toList();
    }

    /**
     * 提交密码找回申请。申请只保存待审核的新密码哈希，审核通过前不会改变登录密码。
     */
    @Transactional
    public PasswordResetRequestResponse requestPasswordReset(
            RequestPasswordResetRequest request,
            String ipAddress,
            String userAgent
    ) {
        var account = normalizeAccount(request.account());
        var user = userRepository.findByAccount(account)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "账号不存在"));
        if (passwordResetRequestRepository.existsByUserIdAndStatus(user.getId(), PasswordResetStatus.PENDING)) {
            throw new BusinessException("PASSWORD_RESET_PENDING_EXISTS", "已有密码找回申请正在审核");
        }
        var resetRequest = new PasswordResetRequest();
        resetRequest.setUserId(user.getId());
        resetRequest.setAccount(user.getAccount());
        resetRequest.setNewPasswordHash(passwordEncoder.encode(request.newPassword()));
        resetRequest.setContact(request.contact().trim());
        resetRequest.setRemark(cleanOptional(request.remark()));
        resetRequest.setStatus(PasswordResetStatus.PENDING);
        resetRequest.setIpAddress(ipAddress);
        resetRequest.setUserAgent(userAgent);
        return PasswordResetRequestResponse.from(passwordResetRequestRepository.save(resetRequest));
    }

    /**
     * 查询当前用户自己的密码找回申请，便于登录后核对最近申请是否已处理。
     */
    @Transactional(readOnly = true)
    public List<PasswordResetRequestResponse> myPasswordResetRequests(Long userId) {
        return passwordResetRequestRepository.findTop20ByUserIdOrderByIdDesc(userId).stream()
                .map(PasswordResetRequestResponse::from)
                .toList();
    }

    /**
     * 后台查询会员安全状态列表，用于定位未设置资金密码、未绑定二次验证的账号。
     */
    @Transactional(readOnly = true)
    public List<AdminMemberSecurityResponse> adminMemberSecurityOverviews() {
        return userRepository.findAllByOrderByIdDesc().stream()
                .map(AdminMemberSecurityResponse::from)
                .toList();
    }

    /**
     * 后台查询全站登录日志。该接口只读安全证据，不改变账号或资金状态。
     */
    @Transactional(readOnly = true)
    public List<LoginLogResponse> adminLoginLogs() {
        return loginLogRepository.findTop200ByOrderByIdDesc().stream()
                .map(LoginLogResponse::from)
                .toList();
    }

    /**
     * 后台查询密码找回申请，审核员用它处理用户无法登录时的基础找回流程。
     */
    @Transactional(readOnly = true)
    public List<PasswordResetRequestResponse> adminPasswordResetRequests() {
        return passwordResetRequestRepository.findAllByOrderByIdDesc().stream()
                .map(PasswordResetRequestResponse::from)
                .toList();
    }

    /**
     * 后台审核通过密码找回申请。申请行锁和用户行锁一起持有，保证密码只被改写一次。
     */
    @Transactional
    public PasswordResetRequestResponse approvePasswordReset(Long requestId, Long adminId, ReviewPasswordResetRequest request) {
        var resetRequest = lockPasswordResetRequest(requestId);
        ensurePasswordResetPending(resetRequest);
        var user = lockUser(resetRequest.getUserId());
        user.setPasswordHash(resetRequest.getNewPasswordHash());
        user.setPasswordUpdatedAt(Instant.now());
        userRepository.save(user);
        resetRequest.setStatus(PasswordResetStatus.APPROVED);
        resetRequest.setReviewRemark(cleanOptional(request.remark()));
        resetRequest.setReviewedBy(adminId);
        resetRequest.setReviewedAt(Instant.now());
        return PasswordResetRequestResponse.from(passwordResetRequestRepository.save(resetRequest));
    }

    /**
     * 后台驳回密码找回申请。驳回不会改变用户当前密码，只保留审核结论和原因。
     */
    @Transactional
    public PasswordResetRequestResponse rejectPasswordReset(Long requestId, Long adminId, ReviewPasswordResetRequest request) {
        var resetRequest = lockPasswordResetRequest(requestId);
        ensurePasswordResetPending(resetRequest);
        resetRequest.setStatus(PasswordResetStatus.REJECTED);
        resetRequest.setReviewRemark(cleanOptional(request.remark()));
        resetRequest.setReviewedBy(adminId);
        resetRequest.setReviewedAt(Instant.now());
        return PasswordResetRequestResponse.from(passwordResetRequestRepository.save(resetRequest));
    }

    /**
     * 后台重置会员资金密码。该动作只清空资金密码，用户后续提现前必须重新设置。
     */
    @Transactional
    public AdminMemberSecurityResponse adminResetFundPassword(Long userId) {
        riskControlService.ensureSensitiveOperationAllowed(userId, "ADMIN_RESET_FUND_PASSWORD", false);
        var user = lockUser(userId);
        user.setFundPasswordHash(null);
        user.setFundPasswordUpdatedAt(null);
        return AdminMemberSecurityResponse.from(userRepository.save(user));
    }

    /**
     * 后台关闭会员 Google Auth。清空密钥后，后续重新绑定必须由用户重新提交新的密钥边界。
     */
    @Transactional
    public AdminMemberSecurityResponse adminDisableGoogleAuth(Long userId) {
        var user = lockUser(userId);
        user.setGoogleAuthEnabled(false);
        user.setGoogleAuthSecret(null);
        return AdminMemberSecurityResponse.from(userRepository.save(user));
    }

    /**
     * 判断用户是否已设置资金密码，空字符串和空值都视为未设置。
     */
    private boolean hasFundPassword(User user) {
        return user.getFundPasswordHash() != null && !user.getFundPasswordHash().isBlank();
    }

    /**
     * 以普通读方式读取用户，适用于只读安全状态和资金密码校验前置判断。
     */
    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
    }

    /**
     * 以用户行锁读取用户，密码、资金密码和安全绑定变更必须串行化提交。
     */
    private User lockUser(Long userId) {
        return userRepository.findLockedById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
    }

    /**
     * 以申请行锁读取密码找回申请，审核通过和驳回不能并发处理同一条申请。
     */
    private PasswordResetRequest lockPasswordResetRequest(Long requestId) {
        return passwordResetRequestRepository.findLockedById(requestId)
                .orElseThrow(() -> new BusinessException("PASSWORD_RESET_REQUEST_NOT_FOUND", "密码找回申请不存在"));
    }

    /**
     * 确认密码找回申请仍待审核，避免重复通过导致密码被多次覆盖。
     */
    private void ensurePasswordResetPending(PasswordResetRequest request) {
        if (request.getStatus() != PasswordResetStatus.PENDING) {
            throw new BusinessException("PASSWORD_RESET_REVIEWED", "密码找回申请已审核");
        }
    }

    /**
     * 规范化账号大小写，密码找回申请和登录注册保持一致账号口径。
     */
    private String normalizeAccount(String account) {
        return account.trim().toLowerCase();
    }

    /**
     * 清理可选文本，空白字符串统一转为空值，避免绑定信息和审核备注出现无意义空白。
     */
    private String cleanOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
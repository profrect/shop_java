package com.taskmall.securityaccount;

import com.taskmall.common.ApiResponse;
import com.taskmall.security.SecurityContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 账号安全接口。用户侧处理自身安全设置，后台侧处理登录审计、找回审核和敏感绑定重置。
 */
@RestController
@RequestMapping("/security")
public class AccountSecurityController {

    private final AccountSecurityService accountSecurityService;
    private final RequestFingerprintResolver fingerprintResolver;

    /**
     * 注入账号安全服务和请求来源解析器，控制器只负责登录态、权限边界和统一响应包装。
     */
    public AccountSecurityController(AccountSecurityService accountSecurityService, RequestFingerprintResolver fingerprintResolver) {
        this.accountSecurityService = accountSecurityService;
        this.fingerprintResolver = fingerprintResolver;
    }

    /**
     * 当前用户查询账号安全概览，只返回密码、二次验证和 Telegram 的绑定状态。
     */
    @GetMapping("/overview")
    public ApiResponse<AccountSecurityOverview> overview() {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(accountSecurityService.overview(user.id()));
    }

    /**
     * 当前用户修改登录密码。修改前必须校验旧密码，避免登录态被盗后直接改密。
     */
    @PostMapping("/login-password")
    public ApiResponse<AccountSecurityOverview> changeLoginPassword(@Valid @RequestBody ChangeLoginPasswordRequest request) {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(accountSecurityService.changeLoginPassword(user.id(), request));
    }

    /**
     * 当前用户设置或修改资金密码。资金密码会在提现冻结前被强制校验。
     */
    @PostMapping("/fund-password")
    public ApiResponse<AccountSecurityOverview> setFundPassword(@Valid @RequestBody SetFundPasswordRequest request) {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(accountSecurityService.setFundPassword(user.id(), request));
    }

    /**
     * 当前用户绑定 Google Auth。当前先保存可替换校验边界，不接真实第三方策略。
     */
    @PostMapping("/google-auth")
    public ApiResponse<AccountSecurityOverview> bindGoogleAuth(@Valid @RequestBody BindGoogleAuthRequest request) {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(accountSecurityService.bindGoogleAuth(user.id(), request));
    }

    /**
     * 当前用户关闭 Google Auth。关闭会清空密钥，避免旧密钥继续被信任。
     */
    @PostMapping("/google-auth/disable")
    public ApiResponse<AccountSecurityOverview> disableGoogleAuth() {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(accountSecurityService.disableGoogleAuth(user.id()));
    }

    /**
     * 当前用户绑定 Telegram 信息。当前只保存用户标识，为后续 Bot 授权回调保留边界。
     */
    @PostMapping("/telegram")
    public ApiResponse<AccountSecurityOverview> bindTelegram(@Valid @RequestBody BindTelegramRequest request) {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(accountSecurityService.bindTelegram(user.id(), request));
    }

    /**
     * 当前用户查询自己的最近登录记录，用于识别陌生设备或异常来源。
     */
    @GetMapping("/login-logs")
    public ApiResponse<List<LoginLogResponse>> myLoginLogs() {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(accountSecurityService.myLoginLogs(user.id()));
    }

    /**
     * 未登录用户提交密码找回申请。申请只进入后台审核，不会直接修改登录密码。
     */
    @PostMapping("/password-reset-requests")
    public ApiResponse<PasswordResetRequestResponse> requestPasswordReset(
            @Valid @RequestBody RequestPasswordResetRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(accountSecurityService.requestPasswordReset(
                request,
                fingerprintResolver.resolveIpAddress(servletRequest),
                fingerprintResolver.resolveUserAgent(servletRequest)
        ));
    }

    /**
     * 当前用户查询自己的密码找回申请记录，用于核对审核进度和驳回原因。
     */
    @GetMapping("/password-reset-requests")
    public ApiResponse<List<PasswordResetRequestResponse>> myPasswordResetRequests() {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(accountSecurityService.myPasswordResetRequests(user.id()));
    }

    /**
     * 后台查询会员安全状态列表，运营可快速定位未设置资金密码或二次验证的账号。
     */
    @GetMapping("/admin/member-security")
    public ApiResponse<List<AdminMemberSecurityResponse>> adminMemberSecurityOverviews() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(accountSecurityService.adminMemberSecurityOverviews());
    }

    /**
     * 后台查询全站登录日志。该接口只读安全证据，不改变账号或资金状态。
     */
    @GetMapping("/admin/login-logs")
    public ApiResponse<List<LoginLogResponse>> adminLoginLogs() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(accountSecurityService.adminLoginLogs());
    }

    /**
     * 后台查询密码找回申请，审核员据此处理用户无法登录场景。
     */
    @GetMapping("/admin/password-reset-requests")
    public ApiResponse<List<PasswordResetRequestResponse>> adminPasswordResetRequests() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(accountSecurityService.adminPasswordResetRequests());
    }

    /**
     * 后台审核通过密码找回申请。通过后才会替换用户登录密码。
     */
    @PostMapping("/admin/password-reset-requests/{requestId}/approve")
    public ApiResponse<PasswordResetRequestResponse> approvePasswordReset(
            @PathVariable Long requestId,
            @Valid @RequestBody ReviewPasswordResetRequest request
    ) {
        var admin = SecurityContext.requireAdmin();
        return ApiResponse.ok(accountSecurityService.approvePasswordReset(requestId, admin.id(), request));
    }

    /**
     * 后台驳回密码找回申请。驳回不改变用户现有登录密码。
     */
    @PostMapping("/admin/password-reset-requests/{requestId}/reject")
    public ApiResponse<PasswordResetRequestResponse> rejectPasswordReset(
            @PathVariable Long requestId,
            @Valid @RequestBody ReviewPasswordResetRequest request
    ) {
        var admin = SecurityContext.requireAdmin();
        return ApiResponse.ok(accountSecurityService.rejectPasswordReset(requestId, admin.id(), request));
    }

    /**
     * 后台清空会员资金密码。清空后用户必须重新设置资金密码才能提现。
     */
    @PostMapping("/admin/members/{userId}/reset-fund-password")
    public ApiResponse<AdminMemberSecurityResponse> resetFundPassword(@PathVariable Long userId) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(accountSecurityService.adminResetFundPassword(userId));
    }

    /**
     * 后台关闭会员 Google Auth。关闭时清空密钥，避免旧二次验证数据被继续使用。
     */
    @PostMapping("/admin/members/{userId}/disable-google-auth")
    public ApiResponse<AdminMemberSecurityResponse> disableMemberGoogleAuth(@PathVariable Long userId) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(accountSecurityService.adminDisableGoogleAuth(userId));
    }
}
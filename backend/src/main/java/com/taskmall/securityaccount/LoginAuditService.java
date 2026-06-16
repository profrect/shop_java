package com.taskmall.securityaccount;

import com.taskmall.security.AuthUser;
import com.taskmall.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 登录审计服务。认证成功和失败都通过独立事务写日志，避免业务回滚丢失安全证据。
 */
@Service
public class LoginAuditService {

    private final LoginLogRepository loginLogRepository;

    /**
     * 注入登录日志仓储，审计服务只负责保存来源证据，不参与认证判断。
     */
    public LoginAuditService(LoginLogRepository loginLogRepository) {
        this.loginLogRepository = loginLogRepository;
    }

    /**
     * 记录用户实体维度的登录结果。失败且账号不存在时 user 允许为空。
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(User user, String account, boolean success, String failureReason, LoginAuditContext context) {
        save(user == null ? null : user.getId(), user == null ? null : user.getRole().name(), account, success, failureReason, context);
    }

    /**
     * 记录认证用户维度的登录结果，后续如刷新登录态可复用该入口。
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(AuthUser user, String account, boolean success, String failureReason, LoginAuditContext context) {
        save(user == null ? null : user.id(), user == null ? null : user.role().name(), account, success, failureReason, context);
    }

    /**
     * 写入登录日志实体。日志只保存账号、角色、结果和来源，不保存任何密码或 token。
     */
    private void save(Long userId, String role, String account, boolean success, String failureReason, LoginAuditContext context) {
        var log = new LoginLog();
        log.setUserId(userId);
        log.setAccount(trim(account, 64));
        log.setRole(role);
        log.setSuccess(success);
        log.setFailureReason(trim(failureReason, 96));
        log.setIpAddress(context == null ? null : context.ipAddress());
        log.setUserAgent(context == null ? null : context.userAgent());
        loginLogRepository.save(log);
    }

    /**
     * 裁剪登录日志字段，防止异常长账号或失败码影响日志落库。
     */
    private String trim(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
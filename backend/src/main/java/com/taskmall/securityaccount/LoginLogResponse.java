package com.taskmall.securityaccount;

import java.time.Instant;

/**
 * 登录日志响应。用于前台查看自己的最近登录，也用于后台审计全站登录风险。
 */
public record LoginLogResponse(
        Long id,
        Long userId,
        String account,
        String role,
        boolean success,
        String failureReason,
        String ipAddress,
        String userAgent,
        Instant createdAt
) {
    /**
     * 将登录日志实体转换为响应模型，保留安全排查必要字段，不包含任何凭据。
     */
    public static LoginLogResponse from(LoginLog log) {
        return new LoginLogResponse(
                log.getId(),
                log.getUserId(),
                log.getAccount(),
                log.getRole(),
                Boolean.TRUE.equals(log.getSuccess()),
                log.getFailureReason(),
                log.getIpAddress(),
                log.getUserAgent(),
                log.getCreatedAt()
        );
    }
}
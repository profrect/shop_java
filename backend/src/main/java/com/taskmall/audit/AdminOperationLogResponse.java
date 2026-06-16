package com.taskmall.audit;

import java.time.Instant;

/**
 * 后台操作日志响应模型，后台审计页用它展示操作人、接口、结果和耗时。
 */
public record AdminOperationLogResponse(
        Long id,
        Long adminId,
        String adminAccount,
        String method,
        String path,
        String queryString,
        String action,
        Integer statusCode,
        Boolean success,
        Long durationMs,
        String ipAddress,
        String userAgent,
        Instant createdAt
) {
    /**
     * 将审计实体转换为响应模型，不包含任何请求体或敏感业务材料。
     */
    public static AdminOperationLogResponse from(AdminOperationLog log) {
        return new AdminOperationLogResponse(
                log.getId(),
                log.getAdminId(),
                log.getAdminAccount(),
                log.getMethod(),
                log.getPath(),
                log.getQueryString(),
                log.getAction(),
                log.getStatusCode(),
                log.getSuccess(),
                log.getDurationMs(),
                log.getIpAddress(),
                log.getUserAgent(),
                log.getCreatedAt()
        );
    }
}
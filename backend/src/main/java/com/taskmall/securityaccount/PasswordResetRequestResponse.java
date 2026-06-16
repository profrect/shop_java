package com.taskmall.securityaccount;

import java.time.Instant;

/**
 * 密码找回申请响应。后台和前台共用，永远不返回待生效密码哈希。
 */
public record PasswordResetRequestResponse(
        Long id,
        Long userId,
        String account,
        String contact,
        String remark,
        String status,
        String reviewRemark,
        Long reviewedBy,
        Instant reviewedAt,
        String ipAddress,
        String userAgent,
        Instant createdAt,
        Instant updatedAt
) {
    /**
     * 将找回申请实体转换为安全响应模型，隐藏新密码哈希防止凭据泄露。
     */
    public static PasswordResetRequestResponse from(PasswordResetRequest request) {
        return new PasswordResetRequestResponse(
                request.getId(),
                request.getUserId(),
                request.getAccount(),
                request.getContact(),
                request.getRemark(),
                request.getStatus().name(),
                request.getReviewRemark(),
                request.getReviewedBy(),
                request.getReviewedAt(),
                request.getIpAddress(),
                request.getUserAgent(),
                request.getCreatedAt(),
                request.getUpdatedAt()
        );
    }
}
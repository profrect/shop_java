package com.taskmall.user;

import java.time.Instant;

/**
 * 实名申请响应模型，前台展示申请状态，后台展示材料和审核痕迹。
 */
public record KycApplicationResponse(
        Long id,
        Long userId,
        String account,
        String realName,
        KycDocumentType documentType,
        String documentNo,
        String frontImageUrl,
        String backImageUrl,
        String holdImageUrl,
        KycStatus status,
        String reviewRemark,
        Long reviewedBy,
        Instant reviewedAt,
        Instant createdAt,
        Instant updatedAt
) {
    /**
     * 将实名申请和用户账号合并为响应模型，后台审核列表需要同时看到申请材料和账号归属。
     */
    public static KycApplicationResponse from(KycApplication application, User user) {
        return new KycApplicationResponse(
                application.getId(),
                application.getUserId(),
                user == null ? null : user.getAccount(),
                application.getRealName(),
                application.getDocumentType(),
                application.getDocumentNo(),
                application.getFrontImageUrl(),
                application.getBackImageUrl(),
                application.getHoldImageUrl(),
                application.getStatus(),
                application.getReviewRemark(),
                application.getReviewedBy(),
                application.getReviewedAt(),
                application.getCreatedAt(),
                application.getUpdatedAt()
        );
    }
}
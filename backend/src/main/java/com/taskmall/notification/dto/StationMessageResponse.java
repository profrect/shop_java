package com.taskmall.notification.dto;

import com.taskmall.notification.StationMessageTargetType;
import com.taskmall.user.UserRole;

import java.time.Instant;

/**
 * 站内信响应模型，包含收件范围和当前用户已读状态。
 */
public record StationMessageResponse(
        Long id,
        StationMessageTargetType targetType,
        Long recipientUserId,
        String recipientAccount,
        Integer targetVipLevel,
        UserRole targetRole,
        String title,
        String content,
        Long createdBy,
        String createdByAccount,
        Boolean read,
        Instant readAt,
        Instant createdAt
) {
}
package com.taskmall.notification.dto;

import java.time.Instant;

/**
 * 公告弹窗响应模型，前台弹窗和后台配置列表共用同一份结构。
 */
public record NotificationPopupResponse(
        Long id,
        String title,
        String content,
        Integer sortOrder,
        Boolean enabled,
        Instant startAt,
        Instant endAt,
        Instant createdAt,
        Instant updatedAt
) {
}
package com.taskmall.content.dto;

import java.time.Instant;

/**
 * 公告响应模型，前台滚动通知和后台公告管理共用同一数据结构。
 */
public record AnnouncementResponse(
        Long id,
        String languageCode,
        String title,
        String content,
        Integer sortOrder,
        Boolean enabled,
        Instant createdAt
) {
}
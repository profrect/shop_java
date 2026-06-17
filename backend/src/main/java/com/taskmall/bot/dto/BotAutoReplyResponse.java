package com.taskmall.bot.dto;

import java.time.Instant;

/**
 * 后台自动回复规则响应，附带机器人名称便于运营识别规则归属。
 */
public record BotAutoReplyResponse(
        Long id,
        Long botId,
        String botName,
        String keyword,
        String imageUrl,
        String replyContent,
        Integer sortOrder,
        Boolean enabled,
        Instant createdAt,
        Instant updatedAt
) {
}
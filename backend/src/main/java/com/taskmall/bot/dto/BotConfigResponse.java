package com.taskmall.bot.dto;

import java.time.Instant;

/**
 * 后台机器人配置响应，只返回脱敏 Token，避免敏感凭据在页面回显。
 */
public record BotConfigResponse(
        Long id,
        String name,
        String username,
        String tokenMasked,
        Boolean tokenConfigured,
        String webhookUrl,
        String description,
        String remark,
        Boolean enabled,
        Instant createdAt,
        Instant updatedAt
) {
}
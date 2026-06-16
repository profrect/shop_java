package com.taskmall.securityaccount;

import jakarta.validation.constraints.Size;

/**
 * Telegram 绑定请求。当前只保存用户标识，后续接入 Bot 后可替换为真实授权回调。
 */
public record BindTelegramRequest(
        @Size(max = 64) String username,
        @Size(max = 64) String chatId
) {
}
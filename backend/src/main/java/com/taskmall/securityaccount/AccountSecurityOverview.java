package com.taskmall.securityaccount;

import com.taskmall.user.User;

import java.time.Instant;

/**
 * 账号安全概览响应。只暴露绑定状态和更新时间，不返回密码哈希或 Google Secret 明文。
 */
public record AccountSecurityOverview(
        boolean fundPasswordSet,
        Instant passwordUpdatedAt,
        Instant fundPasswordUpdatedAt,
        boolean googleAuthEnabled,
        boolean googleAuthBound,
        String telegramUsername,
        String telegramChatId,
        boolean telegramBound
) {
    /**
     * 从用户安全字段构造前台概览，敏感字段只转换为布尔状态。
     */
    public static AccountSecurityOverview from(User user) {
        return new AccountSecurityOverview(
                user.getFundPasswordHash() != null && !user.getFundPasswordHash().isBlank(),
                user.getPasswordUpdatedAt(),
                user.getFundPasswordUpdatedAt(),
                Boolean.TRUE.equals(user.getGoogleAuthEnabled()),
                user.getGoogleAuthSecret() != null && !user.getGoogleAuthSecret().isBlank(),
                user.getTelegramUsername(),
                user.getTelegramChatId(),
                (user.getTelegramUsername() != null && !user.getTelegramUsername().isBlank())
                        || (user.getTelegramChatId() != null && !user.getTelegramChatId().isBlank())
        );
    }
}
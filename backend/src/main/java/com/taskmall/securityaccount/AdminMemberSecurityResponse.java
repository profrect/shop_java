package com.taskmall.securityaccount;

import com.taskmall.user.KycStatus;
import com.taskmall.user.User;
import com.taskmall.user.UserStatus;

import java.time.Instant;

/**
 * 后台会员安全状态响应。只展示安全绑定状态，不返回任何密码哈希或二次验证密钥。
 */
public record AdminMemberSecurityResponse(
        Long userId,
        String account,
        Integer vipLevel,
        UserStatus status,
        KycStatus kycStatus,
        boolean fundPasswordSet,
        Instant passwordUpdatedAt,
        Instant fundPasswordUpdatedAt,
        boolean googleAuthEnabled,
        boolean googleAuthBound,
        String telegramUsername,
        String telegramChatId,
        boolean telegramBound,
        Instant createdAt,
        Instant updatedAt
) {
    /**
     * 从用户实体构造后台安全状态，所有敏感字段只转成布尔状态给后台操作员判断。
     */
    public static AdminMemberSecurityResponse from(User user) {
        var overview = AccountSecurityOverview.from(user);
        return new AdminMemberSecurityResponse(
                user.getId(),
                user.getAccount(),
                user.getVipLevel(),
                user.getStatus(),
                user.getKycStatus(),
                overview.fundPasswordSet(),
                overview.passwordUpdatedAt(),
                overview.fundPasswordUpdatedAt(),
                overview.googleAuthEnabled(),
                overview.googleAuthBound(),
                overview.telegramUsername(),
                overview.telegramChatId(),
                overview.telegramBound(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
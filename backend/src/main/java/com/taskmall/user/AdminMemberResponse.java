package com.taskmall.user;

import com.taskmall.wallet.UserWallet;

import java.math.BigDecimal;
import java.time.Instant;

public record AdminMemberResponse(
        Long id,
        String account,
        Integer vipLevel,
        String role,
        String kycStatus,
        String inviteCode,
        Long parentId,
        String memberGroup,
        String languageCode,
        Boolean withdrawEnabled,
        Boolean taskEnabled,
        Boolean upgradeRebateEnabled,
        Boolean inviteEnabled,
        String status,
        BigDecimal availableBalance,
        BigDecimal frozenBalance,
        Instant createdAt,
        Instant updatedAt
) {
    /**
     * 将用户资料和钱包余额合并为后台会员列表模型，便于运营在一个列表里判断账号和资金状态。
     */
    public static AdminMemberResponse from(User user, UserWallet wallet) {
        var availableBalance = wallet == null ? BigDecimal.ZERO : wallet.getAvailableBalance();
        var frozenBalance = wallet == null ? BigDecimal.ZERO : wallet.getFrozenBalance();
        return new AdminMemberResponse(
                user.getId(),
                user.getAccount(),
                user.getVipLevel(),
                user.getRole().name(),
                user.getKycStatus().name(),
                user.getInviteCode(),
                user.getParentId(),
                user.getMemberGroup(),
                user.getLanguageCode(),
                user.getWithdrawEnabled(),
                user.getTaskEnabled(),
                user.getUpgradeRebateEnabled(),
                user.getInviteEnabled(),
                user.getStatus().name(),
                availableBalance,
                frozenBalance,
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
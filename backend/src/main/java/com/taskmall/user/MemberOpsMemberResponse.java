package com.taskmall.user;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 会员运营列表项，聚合账号、实名、团队和钱包状态，供后台低风险运营查询。
 */
public record MemberOpsMemberResponse(
        Long id,
        String account,
        Integer vipLevel,
        String status,
        String kycStatus,
        String inviteCode,
        Long parentId,
        long directCount,
        BigDecimal availableBalance,
        BigDecimal frozenBalance,
        Instant lastLoginAt,
        String lastLoginIp,
        Instant createdAt,
        Instant updatedAt
) {
}
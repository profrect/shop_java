package com.taskmall.user;

import java.math.BigDecimal;

/**
 * 会员运营概览，只读汇总会员规模、状态分布和钱包余额规模。
 */
public record MemberOpsOverviewResponse(
        long totalMembers,
        long activeMembers,
        long disabledMembers,
        long kycVerifiedMembers,
        BigDecimal totalAvailableBalance,
        BigDecimal totalFrozenBalance
) {
}
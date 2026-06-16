package com.taskmall.report;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 后台团队返佣报表行，按上级会员聚合团队人数和返佣收益。
 */
public record AdminTeamCommissionReport(
        Long userId,
        String account,
        Integer vipLevel,
        String status,
        Long parentId,
        int directCount,
        int secondLevelCount,
        long commissionCount,
        BigDecimal commissionAmount,
        BigDecimal commissionBaseAmount,
        Instant joinedAt
) {
}
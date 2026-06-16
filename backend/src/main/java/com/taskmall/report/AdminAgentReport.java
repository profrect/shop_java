package com.taskmall.report;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 后台代理列表报表行，按邀请关系聚合直属、团队、充值、任务收益和返佣数据。
 */
public record AdminAgentReport(
        Long userId,
        String account,
        Integer vipLevel,
        String status,
        Long parentId,
        int directCount,
        int secondLevelCount,
        int totalTeamCount,
        BigDecimal ownRechargeAmount,
        BigDecimal directRechargeAmount,
        BigDecimal teamRechargeAmount,
        BigDecimal directTaskRewardAmount,
        BigDecimal teamTaskRewardAmount,
        long commissionCount,
        BigDecimal commissionAmount,
        Instant joinedAt
) {
    /**
     * 固定代理报表字段，团队关系来自当前 parentId，金额来自真实订单和钱包流水。
     */
    public AdminAgentReport {
    }
}
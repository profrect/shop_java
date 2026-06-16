package com.taskmall.report;

import java.math.BigDecimal;

/**
 * 后台充值返利排行行，展示会员自充、团队充值和已结算返佣的只读排行口径。
 */
public record AdminRechargeRebateRankingReport(
        int rankNo,
        Long userId,
        String account,
        Integer vipLevel,
        int directCount,
        int totalTeamCount,
        BigDecimal ownRechargeAmount,
        BigDecimal teamRechargeAmount,
        BigDecimal commissionAmount
) {
    /**
     * 固定充值返利排行字段，排行只展示统计结果，不生成返利或钱包流水。
     */
    public AdminRechargeRebateRankingReport {
    }
}
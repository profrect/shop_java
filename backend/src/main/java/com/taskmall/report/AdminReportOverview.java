package com.taskmall.report;

import java.math.BigDecimal;

/**
 * 后台基础报表响应，统一承载会员、钱包、订单、任务和返佣的核心运营指标。
 */
public record AdminReportOverview(
        Long totalMembers,
        Long activeMembers,
        Long disabledMembers,
        BigDecimal walletAvailableBalance,
        BigDecimal walletFrozenBalance,
        BigDecimal approvedRechargeAmount,
        Long pendingRechargeOrders,
        BigDecimal approvedWithdrawAmount,
        Long pendingWithdrawOrders,
        Long enabledTaskCount,
        Long disabledTaskCount,
        Long claimedTaskRecords,
        Long submittedTaskRecords,
        Long approvedTaskRecords,
        BigDecimal approvedTaskRewardAmount,
        Long settledCommissionCount,
        BigDecimal settledCommissionAmount
) {
    /**
     * 报表字段按业务域聚合，不在前端二次推导，避免不同后台页面统计口径分裂。
     */
    public AdminReportOverview {
    }
}
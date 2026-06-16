package com.taskmall.report;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 后台财务日报行，按自然日聚合充值、提现、账变收入和运营奖励成本。
 */
public record AdminFinancialDailyReport(
        LocalDate reportDate,
        long registeredMembers,
        long approvedRechargeCount,
        BigDecimal approvedRechargeAmount,
        long pendingRechargeCount,
        long approvedWithdrawCount,
        BigDecimal approvedWithdrawAmount,
        long pendingWithdrawCount,
        BigDecimal taskRewardAmount,
        BigDecimal commissionAmount,
        BigDecimal operationRewardAmount,
        BigDecimal transferInAmount,
        BigDecimal transferOutAmount,
        BigDecimal walletIncomeAmount,
        BigDecimal walletOutcomeAmount,
        BigDecimal freezeAmount,
        BigDecimal unfreezeAmount,
        BigDecimal netRechargeWithdrawAmount
) {
    /**
     * 固定财务日报字段，所有金额均来自服务端只读聚合，不允许前端重算资金口径。
     */
    public AdminFinancialDailyReport {
    }
}
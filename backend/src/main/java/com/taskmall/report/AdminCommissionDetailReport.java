package com.taskmall.report;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 后台返佣明细报表行，展示上级、来源下级、来源业务和结算金额。
 */
public record AdminCommissionDetailReport(
        Long id,
        Long userId,
        String account,
        Long sourceUserId,
        String sourceAccount,
        String sourceBizNo,
        BigDecimal baseAmount,
        BigDecimal rate,
        BigDecimal amount,
        String status,
        Instant createdAt
) {
}
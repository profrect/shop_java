package com.taskmall.report;

import java.math.BigDecimal;

/**
 * 后台统计报表行，用统一结构承载不同业务模块的数量和金额指标。
 */
public record AdminStatisticsReport(
        String module,
        String metric,
        Long countValue,
        BigDecimal amountValue,
        String description
) {
    /**
     * 固定统计报表字段，数量和金额分开表达，避免把订单笔数误当作资金金额。
     */
    public AdminStatisticsReport {
    }
}
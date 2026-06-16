package com.taskmall.ranking;

import java.math.BigDecimal;

/**
 * 真实排行榜聚合行，承载用户 ID、账号和聚合金额。
 */
public record RealRankingRow(
        Long userId,
        String account,
        BigDecimal amount
) {
}
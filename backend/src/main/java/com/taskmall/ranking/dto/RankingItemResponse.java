package com.taskmall.ranking.dto;

import com.taskmall.ranking.RankingSource;
import com.taskmall.ranking.RankingType;

import java.math.BigDecimal;

/**
 * 前台排行榜条目响应模型，明确标记真实数据和运营展示数据来源。
 */
public record RankingItemResponse(
        RankingType rankingType,
        RankingSource source,
        Long userId,
        String displayName,
        BigDecimal amount,
        Integer rankNo
) {
}
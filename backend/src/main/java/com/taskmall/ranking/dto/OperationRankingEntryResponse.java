package com.taskmall.ranking.dto;

import com.taskmall.ranking.RankingType;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 后台运营榜单展示数据响应模型，明确展示数据类型、排序和启停状态。
 */
public record OperationRankingEntryResponse(
        Long id,
        RankingType rankingType,
        String displayName,
        BigDecimal amount,
        Integer sortOrder,
        Boolean enabled,
        String remark,
        Instant createdAt,
        Instant updatedAt
) {
}
package com.taskmall.taskcenter.dto;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 任务中心商品响应模型，前台展示和后台配置共用。
 */
public record TaskProductResponse(
        Long id,
        String name,
        String description,
        String imageUrl,
        BigDecimal price,
        Integer investmentDays,
        BigDecimal dailyYieldRate,
        String yieldType,
        String salesStatus,
        String dividendType,
        String dividendTime,
        Boolean immediateDividend,
        BigDecimal bonusAmount,
        BigDecimal maxInvestAmount,
        Integer purchasedProgress,
        BigDecimal originalPrice,
        String productType,
        String investmentNote,
        Integer sortOrder,
        Boolean enabled,
        Instant createdAt,
        Instant updatedAt
) {
}
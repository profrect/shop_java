package com.taskmall.lottery.dto;

import com.taskmall.lottery.LotteryPrizeType;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 抽奖奖品响应模型，前台展示奖池，后台维护奖品配置。
 */
public record LotteryPrizeResponse(
        Long id,
        String name,
        String description,
        LotteryPrizeType prizeType,
        BigDecimal amount,
        Integer weight,
        Integer stock,
        Boolean enabled,
        Instant createdAt,
        Instant updatedAt
) {
}
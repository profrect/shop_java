package com.taskmall.lottery.dto;

import com.taskmall.lottery.LotteryPrizeType;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 抽奖记录响应模型，展示用户命中奖品、金额和是否指定中奖。
 */
public record LotteryRecordResponse(
        Long id,
        Long userId,
        String account,
        Long prizeId,
        String prizeName,
        LotteryPrizeType prizeType,
        BigDecimal amount,
        String bizNo,
        Boolean specified,
        Instant createdAt
) {
}
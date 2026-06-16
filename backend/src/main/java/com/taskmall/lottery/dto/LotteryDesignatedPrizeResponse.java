package com.taskmall.lottery.dto;

import java.time.Instant;

/**
 * 指定中奖响应模型，后台用于查看指定中奖是否已被用户抽奖消耗。
 */
public record LotteryDesignatedPrizeResponse(
        Long id,
        Long userId,
        String account,
        Long prizeId,
        String prizeName,
        Boolean used,
        Long usedRecordId,
        String remark,
        Long createdBy,
        Instant usedAt,
        Instant createdAt,
        Instant updatedAt
) {
}
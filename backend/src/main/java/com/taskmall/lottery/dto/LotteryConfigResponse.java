package com.taskmall.lottery.dto;

import java.time.Instant;

/**
 * 抽奖全局配置响应模型，前台展示抽奖规则，后台维护启停和每日次数。
 */
public record LotteryConfigResponse(
        Long id,
        Integer dailyDrawLimit,
        Boolean enabled,
        String description,
        Instant createdAt,
        Instant updatedAt
) {
}
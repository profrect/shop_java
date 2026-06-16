package com.taskmall.lottery.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 后台保存抽奖全局配置的请求体，控制入口启停和用户每日抽奖次数。
 */
public record SaveLotteryConfigRequest(
        @NotNull @Min(1) Integer dailyDrawLimit,
        @NotNull Boolean enabled,
        @Size(max = 500) String description
) {
}
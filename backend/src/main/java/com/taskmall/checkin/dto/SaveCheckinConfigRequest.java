package com.taskmall.checkin.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * 后台保存签到配置的请求体，控制每日奖励金额和签到入口启停状态。
 */
public record SaveCheckinConfigRequest(
        @NotNull @DecimalMin(value = "0.01") BigDecimal rewardAmount,
        @NotNull Boolean enabled,
        @Size(max = 255) String description
) {
}
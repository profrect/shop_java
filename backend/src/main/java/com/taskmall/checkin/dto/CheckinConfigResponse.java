package com.taskmall.checkin.dto;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 签到配置响应模型，前台用于展示今日奖励，后台用于维护启停和奖励金额。
 */
public record CheckinConfigResponse(
        Long id,
        BigDecimal rewardAmount,
        Boolean enabled,
        String description,
        Instant createdAt,
        Instant updatedAt
) {
}
package com.taskmall.checkin.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * 签到记录响应模型，展示用户每日签到奖励和入账业务号。
 */
public record CheckinRecordResponse(
        Long id,
        Long userId,
        String account,
        LocalDate checkinDate,
        BigDecimal rewardAmount,
        String bizNo,
        Instant createdAt
) {
}
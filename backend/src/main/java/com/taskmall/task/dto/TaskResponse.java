package com.taskmall.task.dto;

import com.taskmall.task.TaskRecordStatus;
import com.taskmall.task.TaskRewardMode;
import com.taskmall.task.TaskStatus;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 任务响应模型，给前台和后台复用任务配置及当前用户领取状态。
 */
public record TaskResponse(
        Long id,
        String title,
        String description,
        BigDecimal reward,
        TaskRewardMode rewardMode,
        Integer requiredVipLevel,
        Integer dailyClaimLimit,
        BigDecimal minAvailableBalance,
        TaskStatus status,
        Long recordId,
        TaskRecordStatus recordStatus,
        Instant createdAt
) {
}
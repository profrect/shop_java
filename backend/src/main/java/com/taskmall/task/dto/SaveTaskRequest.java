package com.taskmall.task.dto;

import com.taskmall.task.TaskRewardMode;
import com.taskmall.task.TaskStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * 后台创建或更新任务配置的请求体。
 */
public record SaveTaskRequest(
        @NotBlank @Size(max = 128) String title,
        @Size(max = 2000) String description,
        @NotNull @DecimalMin("0.00000001") BigDecimal reward,
        @NotNull TaskRewardMode rewardMode,
        @NotNull @Min(0) Integer requiredVipLevel,
        @NotNull @Min(0) Integer dailyClaimLimit,
        @NotNull @DecimalMin("0.00000000") BigDecimal minAvailableBalance,
        @NotNull TaskStatus status
) {
}
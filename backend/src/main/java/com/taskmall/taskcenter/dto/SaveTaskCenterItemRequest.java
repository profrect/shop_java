package com.taskmall.taskcenter.dto;

import com.taskmall.taskcenter.TaskCenterItemStatus;
import com.taskmall.taskcenter.TaskCenterItemType;
import com.taskmall.taskcenter.TaskCenterRewardMode;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * 后台创建或更新任务中心任务的请求体。
 */
public record SaveTaskCenterItemRequest(
        Long productId,
        @NotBlank @Size(max = 128) String title,
        @Size(max = 2000) String description,
        @NotNull TaskCenterItemType taskType,
        @NotNull @DecimalMin("0.00000001") BigDecimal reward,
        @NotNull TaskCenterRewardMode rewardMode,
        @NotNull @Min(0) Integer requiredVipLevel,
        @NotNull @Min(0) Integer dailyClaimLimit,
        @NotNull @DecimalMin("0.00000000") BigDecimal minAvailableBalance,
        @NotNull Boolean proofRequired,
        @Size(max = 500) String proofRequirement,
        @NotNull TaskCenterItemStatus status,
        @NotNull @Min(0) Integer sortOrder
) {
}
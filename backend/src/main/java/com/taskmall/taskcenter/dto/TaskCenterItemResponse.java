package com.taskmall.taskcenter.dto;

import com.taskmall.taskcenter.TaskCenterItemStatus;
import com.taskmall.taskcenter.TaskCenterItemType;
import com.taskmall.taskcenter.TaskCenterRecordStatus;
import com.taskmall.taskcenter.TaskCenterRewardMode;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 任务中心任务响应模型，合并商品信息和当前用户领取状态。
 */
public record TaskCenterItemResponse(
        Long id,
        Long productId,
        String productName,
        String productImageUrl,
        String title,
        String description,
        TaskCenterItemType taskType,
        BigDecimal reward,
        TaskCenterRewardMode rewardMode,
        Integer requiredVipLevel,
        Integer dailyClaimLimit,
        BigDecimal minAvailableBalance,
        Boolean proofRequired,
        String proofRequirement,
        TaskCenterItemStatus status,
        Integer sortOrder,
        Long recordId,
        TaskCenterRecordStatus recordStatus,
        Instant createdAt,
        Instant updatedAt
) {
}
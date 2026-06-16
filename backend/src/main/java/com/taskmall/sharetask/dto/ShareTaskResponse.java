package com.taskmall.sharetask.dto;

import com.taskmall.sharetask.ShareTaskRecordStatus;
import com.taskmall.sharetask.ShareTaskStatus;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 分享任务响应模型，给前台和后台复用任务配置及当前用户领取状态。
 */
public record ShareTaskResponse(
        Long id,
        String title,
        String description,
        BigDecimal reward,
        Integer requiredVipLevel,
        Integer dailyClaimLimit,
        String proofRequirement,
        ShareTaskStatus status,
        Long recordId,
        ShareTaskRecordStatus recordStatus,
        Instant createdAt,
        Instant updatedAt
) {
}
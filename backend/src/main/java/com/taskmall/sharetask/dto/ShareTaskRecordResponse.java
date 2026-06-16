package com.taskmall.sharetask.dto;

import com.taskmall.sharetask.ShareTaskRecordStatus;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 分享任务记录响应模型，聚合任务标题、用户账号、提交凭证和审核结果。
 */
public record ShareTaskRecordResponse(
        Long id,
        Long userId,
        String account,
        Long shareTaskId,
        String shareTaskTitle,
        ShareTaskRecordStatus status,
        BigDecimal reward,
        String proofText,
        String proofImageUrl,
        String bizNo,
        String reviewRemark,
        Long reviewedBy,
        Instant submittedAt,
        Instant reviewedAt,
        Instant createdAt,
        Instant updatedAt
) {
}
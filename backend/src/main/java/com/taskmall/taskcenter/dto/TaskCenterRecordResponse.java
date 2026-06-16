package com.taskmall.taskcenter.dto;

import com.taskmall.taskcenter.TaskCenterItemType;
import com.taskmall.taskcenter.TaskCenterRecordStatus;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 任务中心记录响应模型，给前台记录页和后台审核页复用。
 */
public record TaskCenterRecordResponse(
        Long id,
        Long userId,
        String account,
        Long taskItemId,
        String taskTitle,
        TaskCenterItemType taskType,
        String productName,
        Long planId,
        String planName,
        Long planRecordId,
        TaskCenterRecordStatus status,
        BigDecimal reward,
        String bizNo,
        String proofText,
        String proofImageUrl,
        String submitNote,
        String reviewRemark,
        Long reviewedBy,
        Instant submittedAt,
        Instant reviewedAt,
        Instant createdAt,
        Instant updatedAt
) {
}
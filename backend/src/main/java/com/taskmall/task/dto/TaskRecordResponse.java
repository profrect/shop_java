package com.taskmall.task.dto;

import com.taskmall.task.TaskRecordStatus;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 用户任务记录响应，聚合任务标题和领取后的结算状态。
 */
public record TaskRecordResponse(
        Long id,
        Long taskId,
        String taskTitle,
        TaskRecordStatus status,
        BigDecimal reward,
        String submitNote,
        Instant submittedAt,
        Instant reviewedAt,
        Instant createdAt
) {
}
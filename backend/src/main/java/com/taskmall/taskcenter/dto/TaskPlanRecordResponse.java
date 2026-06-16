package com.taskmall.taskcenter.dto;

import com.taskmall.taskcenter.TaskPlanRecordSource;
import com.taskmall.taskcenter.TaskPlanRecordStatus;

import java.time.Instant;

/**
 * 用户任务计划记录响应模型，展示计划来源、进度和完成状态。
 */
public record TaskPlanRecordResponse(
        Long id,
        Long userId,
        String account,
        Long planId,
        String planName,
        TaskPlanRecordStatus status,
        TaskPlanRecordSource source,
        Integer currentStep,
        Integer totalSteps,
        Instant assignedAt,
        Instant completedAt,
        Instant createdAt,
        Instant updatedAt
) {
}
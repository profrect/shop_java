package com.taskmall.taskcenter.dto;

import com.taskmall.taskcenter.TaskPlanRecordStatus;
import com.taskmall.taskcenter.TaskPlanStatus;

import java.time.Instant;
import java.util.List;

/**
 * 任务计划响应模型，包含计划配置、任务组合和当前用户参与状态。
 */
public record TaskPlanResponse(
        Long id,
        String name,
        String description,
        Integer requiredVipLevel,
        Integer maxMembers,
        Boolean autoAssignEnabled,
        TaskPlanStatus status,
        Integer sortOrder,
        List<Long> taskItemIds,
        List<String> taskItemTitles,
        Long currentUserPlanRecordId,
        TaskPlanRecordStatus currentUserPlanRecordStatus,
        Instant createdAt,
        Instant updatedAt
) {
}
package com.taskmall.taskcenter.dto;

import com.taskmall.taskcenter.TaskPlanStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * 后台创建或更新任务计划的请求体，任务组合按 taskItemIds 整体替换。
 */
public record SaveTaskPlanRequest(
        @NotBlank @Size(max = 128) String name,
        @Size(max = 2000) String description,
        @NotNull @Min(0) Integer requiredVipLevel,
        @NotNull @Min(0) Integer maxMembers,
        @NotNull Boolean autoAssignEnabled,
        @NotNull TaskPlanStatus status,
        @NotNull @Min(0) Integer sortOrder,
        List<Long> taskItemIds
) {
}
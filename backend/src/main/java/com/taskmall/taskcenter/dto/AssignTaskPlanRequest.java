package com.taskmall.taskcenter.dto;

import jakarta.validation.constraints.NotNull;

/**
 * 后台人工拉入任务计划的请求体。
 */
public record AssignTaskPlanRequest(
        @NotNull Long userId
) {
}
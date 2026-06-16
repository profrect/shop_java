package com.taskmall.task.dto;

import jakarta.validation.constraints.Size;

/**
 * 用户提交任务时携带的凭证或备注。
 */
public record SubmitTaskRequest(
        @Size(max = 500) String note
) {
}
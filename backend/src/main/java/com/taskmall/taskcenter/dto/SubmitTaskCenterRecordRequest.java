package com.taskmall.taskcenter.dto;

import jakarta.validation.constraints.Size;

/**
 * 用户提交任务中心任务凭证的请求体。
 */
public record SubmitTaskCenterRecordRequest(
        @Size(max = 1000) String proofText,
        @Size(max = 500) String proofImageUrl,
        @Size(max = 500) String note
) {
}
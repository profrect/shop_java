package com.taskmall.sharetask.dto;

import jakarta.validation.constraints.Size;

/**
 * 用户提交分享任务凭证的请求体，允许提交文字说明、链接或截图地址。
 */
public record SubmitShareTaskRequest(
        @Size(max = 1000) String proofText,
        @Size(max = 500) String proofImageUrl
) {
}
package com.taskmall.sharetask.dto;

import com.taskmall.sharetask.ShareTaskStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * 后台创建或更新分享任务配置的请求体。
 */
public record SaveShareTaskRequest(
        @NotBlank @Size(max = 128) String title,
        @Size(max = 2000) String description,
        @NotNull @DecimalMin("0.00000001") BigDecimal reward,
        @NotNull @Min(0) Integer requiredVipLevel,
        @NotNull @Min(0) Integer dailyClaimLimit,
        @Size(max = 500) String proofRequirement,
        @NotNull ShareTaskStatus status
) {
}
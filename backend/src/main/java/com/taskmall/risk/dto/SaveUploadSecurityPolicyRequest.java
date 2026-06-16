package com.taskmall.risk.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 保存上传安全策略请求，后续上传入口会按该策略校验大小、后缀和 MIME。
 */
public record SaveUploadSecurityPolicyRequest(
        @NotBlank @Size(max = 64) String policyCode,
        @NotBlank @Size(max = 128) String name,
        @NotNull @Min(1) Integer maxFileSizeMb,
        @NotBlank @Size(max = 500) String allowedExtensions,
        @NotBlank @Size(max = 1000) String allowedMimeTypes,
        @NotNull Boolean enabled,
        @Size(max = 500) String remark
) {
}
package com.taskmall.risk.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 保存敏感操作规则请求，后台通过它调整资金密码和 Google Auth 的二次校验要求。
 */
public record SaveSensitiveOperationRuleRequest(
        @NotBlank @Size(max = 64) String operationCode,
        @NotBlank @Size(max = 128) String name,
        @NotNull Boolean fundPasswordRequired,
        @NotNull Boolean googleAuthRequired,
        @NotNull Boolean enabled,
        @Size(max = 500) String remark
) {
}
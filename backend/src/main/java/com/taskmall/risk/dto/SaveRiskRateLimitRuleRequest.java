package com.taskmall.risk.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 保存限流规则请求，后台通过它维护本地请求频率保护策略。
 */
public record SaveRiskRateLimitRuleRequest(
        @NotBlank String ruleCode,
        @NotBlank String name,
        @NotBlank String pathPattern,
        @NotBlank String methods,
        @NotNull @Min(1) Integer windowSeconds,
        @NotNull @Min(1) Integer maxRequests,
        @NotNull Boolean enabled,
        @NotNull Integer sortOrder,
        String remark
) {
}
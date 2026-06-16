package com.taskmall.risk.dto;

import com.taskmall.risk.RiskIpRuleType;
import com.taskmall.risk.RiskScope;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 保存 IP 风控规则请求，后台通过它维护本地黑白名单。
 */
public record SaveRiskIpRuleRequest(
        @NotNull RiskIpRuleType ruleType,
        @NotNull RiskScope scope,
        @NotBlank String ipPattern,
        @NotNull Boolean enabled,
        String remark
) {
}
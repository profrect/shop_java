package com.taskmall.risk.dto;

/**
 * 风控概览响应，后台仪表用于快速判断规则数量和最近事件规模。
 */
public record RiskOverviewResponse(
        long ipRuleCount,
        long rateLimitRuleCount,
        long sensitiveOperationRuleCount,
        long cloudflareRuleCount,
        long uploadPolicyCount,
        long riskEventCount
) {
}
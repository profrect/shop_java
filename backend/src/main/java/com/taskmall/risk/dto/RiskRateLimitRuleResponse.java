package com.taskmall.risk.dto;

import com.taskmall.risk.RiskRateLimitRule;

import java.time.Instant;

/**
 * 限流规则响应，后台用于展示路径、方法、窗口和阈值。
 */
public record RiskRateLimitRuleResponse(
        Long id,
        String ruleCode,
        String name,
        String pathPattern,
        String methods,
        Integer windowSeconds,
        Integer maxRequests,
        Boolean enabled,
        Integer sortOrder,
        String remark,
        Instant createdAt,
        Instant updatedAt
) {
    /**
     * 从实体转换为响应对象，统一后台限流配置展示口径。
     */
    public static RiskRateLimitRuleResponse from(RiskRateLimitRule rule) {
        return new RiskRateLimitRuleResponse(
                rule.getId(),
                rule.getRuleCode(),
                rule.getName(),
                rule.getPathPattern(),
                rule.getMethods(),
                rule.getWindowSeconds(),
                rule.getMaxRequests(),
                rule.getEnabled(),
                rule.getSortOrder(),
                rule.getRemark(),
                rule.getCreatedAt(),
                rule.getUpdatedAt()
        );
    }
}
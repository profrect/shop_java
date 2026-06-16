package com.taskmall.risk.dto;

import com.taskmall.risk.RiskIpRule;
import com.taskmall.risk.RiskIpRuleType;
import com.taskmall.risk.RiskScope;

import java.time.Instant;

/**
 * IP 风控规则响应，后台用于展示黑白名单配置和审计来源。
 */
public record RiskIpRuleResponse(
        Long id,
        RiskIpRuleType ruleType,
        RiskScope scope,
        String ipPattern,
        Boolean enabled,
        String remark,
        Long createdBy,
        Instant createdAt,
        Instant updatedAt
) {
    /**
     * 从实体转换为响应对象，避免前端直接依赖 JPA 实体结构。
     */
    public static RiskIpRuleResponse from(RiskIpRule rule) {
        return new RiskIpRuleResponse(
                rule.getId(),
                rule.getRuleType(),
                rule.getScope(),
                rule.getIpPattern(),
                rule.getEnabled(),
                rule.getRemark(),
                rule.getCreatedBy(),
                rule.getCreatedAt(),
                rule.getUpdatedAt()
        );
    }
}
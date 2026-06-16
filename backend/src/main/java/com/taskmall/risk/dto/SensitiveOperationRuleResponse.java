package com.taskmall.risk.dto;

import com.taskmall.risk.SensitiveOperationRule;

import java.time.Instant;

/**
 * 敏感操作规则响应，后台用它查看资金密码和 Google Auth 的二次校验策略。
 */
public record SensitiveOperationRuleResponse(
        Long id,
        String operationCode,
        String name,
        Boolean fundPasswordRequired,
        Boolean googleAuthRequired,
        Boolean enabled,
        String remark,
        Instant updatedAt
) {
    /**
     * 从实体转换为响应，避免前端直接依赖 JPA 实体结构。
     */
    public static SensitiveOperationRuleResponse from(SensitiveOperationRule rule) {
        return new SensitiveOperationRuleResponse(
                rule.getId(),
                rule.getOperationCode(),
                rule.getName(),
                rule.getFundPasswordRequired(),
                rule.getGoogleAuthRequired(),
                rule.getEnabled(),
                rule.getRemark(),
                rule.getUpdatedAt()
        );
    }
}
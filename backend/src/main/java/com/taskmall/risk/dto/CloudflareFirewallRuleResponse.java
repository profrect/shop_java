package com.taskmall.risk.dto;

import com.taskmall.risk.CloudflareFirewallRule;
import com.taskmall.risk.CloudflareRuleType;
import com.taskmall.risk.CloudflareTargetType;

import java.time.Instant;

/**
 * Cloudflare 防火墙规则响应，后台用于查看本地配置和第三方同步边界状态。
 */
public record CloudflareFirewallRuleResponse(
        Long id,
        CloudflareRuleType ruleType,
        CloudflareTargetType targetType,
        String targetValue,
        Boolean enabled,
        Boolean cloudflareSyncEnabled,
        String externalRuleId,
        String syncStatus,
        String remark,
        Long createdBy,
        Instant createdAt,
        Instant updatedAt
) {
    /**
     * 从实体转换为响应，当前不返回任何外部 API 凭据。
     */
    public static CloudflareFirewallRuleResponse from(CloudflareFirewallRule rule) {
        return new CloudflareFirewallRuleResponse(
                rule.getId(),
                rule.getRuleType(),
                rule.getTargetType(),
                rule.getTargetValue(),
                rule.getEnabled(),
                rule.getCloudflareSyncEnabled(),
                rule.getExternalRuleId(),
                rule.getSyncStatus(),
                rule.getRemark(),
                rule.getCreatedBy(),
                rule.getCreatedAt(),
                rule.getUpdatedAt()
        );
    }
}
package com.taskmall.risk.dto;

import com.taskmall.risk.CloudflareRuleType;
import com.taskmall.risk.CloudflareTargetType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 保存 Cloudflare 防火墙规则请求，当前只维护本地配置和后续同步边界。
 */
public record SaveCloudflareFirewallRuleRequest(
        @NotNull CloudflareRuleType ruleType,
        @NotNull CloudflareTargetType targetType,
        @NotBlank @Size(max = 128) String targetValue,
        @NotNull Boolean enabled,
        @NotNull Boolean cloudflareSyncEnabled,
        @Size(max = 128) String externalRuleId,
        @Size(max = 64) String syncStatus,
        @Size(max = 500) String remark
) {
}
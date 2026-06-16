package com.taskmall.risk;

/**
 * 风控事件类型，用于审计 IP 拦截、限流、降级和第三方同步边界。
 */
public enum RiskEventType {
    IP_RULE,
    RATE_LIMIT,
    RATE_LIMIT_DEGRADED,
    CLOUDFLARE_SYNC,
    SENSITIVE_OPERATION
}
package com.taskmall.risk;

/**
 * 请求风控上下文，集中承载过滤器提取的来源、身份、路径和方法信息。
 */
public record RiskRequestContext(
        String ipAddress,
        Long userId,
        String account,
        String method,
        String path,
        RiskScope scope
) {
}
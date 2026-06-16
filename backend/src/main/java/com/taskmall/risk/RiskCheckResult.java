package com.taskmall.risk;

/**
 * 请求级风控处理结果，过滤器根据它决定继续放行还是立即返回统一错误响应。
 */
public record RiskCheckResult(
        RiskDecision decision,
        String code,
        String message,
        Long ruleId,
        String ruleCode
) {
    /**
     * 构造放行结果，后续过滤器不需要关心具体规则来源。
     */
    public static RiskCheckResult allow() {
        return new RiskCheckResult(RiskDecision.ALLOW, "OK", "success", null, null);
    }

    /**
     * 构造拦截结果，保留命中规则方便事件审计。
     */
    public static RiskCheckResult block(String code, String message, Long ruleId, String ruleCode) {
        return new RiskCheckResult(RiskDecision.BLOCK, code, message, ruleId, ruleCode);
    }

    /**
     * 返回是否拦截，过滤器用它保持主流程分支清晰。
     */
    public boolean blocked() {
        return decision == RiskDecision.BLOCK;
    }
}
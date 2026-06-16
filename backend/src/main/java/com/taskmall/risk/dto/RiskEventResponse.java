package com.taskmall.risk.dto;

import com.taskmall.risk.RiskDecision;
import com.taskmall.risk.RiskEvent;
import com.taskmall.risk.RiskEventType;

import java.time.Instant;

/**
 * 风控事件响应，后台用于查看最近 IP、限流、降级和敏感操作命中记录。
 */
public record RiskEventResponse(
        Long id,
        RiskEventType eventType,
        RiskDecision decision,
        String ipAddress,
        Long userId,
        String account,
        String method,
        String path,
        Long ruleId,
        String ruleCode,
        String message,
        Instant createdAt
) {
    /**
     * 从实体转换为响应，保持事件只读展示，不暴露内部异常堆栈。
     */
    public static RiskEventResponse from(RiskEvent event) {
        return new RiskEventResponse(
                event.getId(),
                event.getEventType(),
                event.getDecision(),
                event.getIpAddress(),
                event.getUserId(),
                event.getAccount(),
                event.getMethod(),
                event.getPath(),
                event.getRuleId(),
                event.getRuleCode(),
                event.getMessage(),
                event.getCreatedAt()
        );
    }
}
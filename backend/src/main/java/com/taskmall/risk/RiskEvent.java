package com.taskmall.risk;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * 风控事件实体，记录 IP 拦截、限流、降级和敏感操作策略事件。
 */
@Entity
@Table(name = "risk_events")
public class RiskEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 64)
    private RiskEventType eventType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private RiskDecision decision;

    @Column(length = 64)
    private String ipAddress;

    private Long userId;

    @Column(length = 64)
    private String account;

    @Column(length = 16)
    private String method;

    @Column(length = 512)
    private String path;

    private Long ruleId;

    @Column(length = 64)
    private String ruleCode;

    @Column(length = 500)
    private String message;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * 事件落库时写入创建时间。风控事件只追加，不更新。
     */
    @PrePersist
    void prePersist() {
        createdAt = Instant.now();
    }

    /**
     * 返回事件主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 返回事件类型。
     */
    public RiskEventType getEventType() {
        return eventType;
    }

    /**
     * 设置事件类型。
     */
    public void setEventType(RiskEventType eventType) {
        this.eventType = eventType;
    }

    /**
     * 返回处理结论。
     */
    public RiskDecision getDecision() {
        return decision;
    }

    /**
     * 设置处理结论。
     */
    public void setDecision(RiskDecision decision) {
        this.decision = decision;
    }

    /**
     * 返回来源 IP。
     */
    public String getIpAddress() {
        return ipAddress;
    }

    /**
     * 设置来源 IP。
     */
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    /**
     * 返回登录用户 ID，游客态请求为空。
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置登录用户 ID。
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 返回登录账号，游客态请求为空。
     */
    public String getAccount() {
        return account;
    }

    /**
     * 设置登录账号。
     */
    public void setAccount(String account) {
        this.account = account;
    }

    /**
     * 返回 HTTP 方法。
     */
    public String getMethod() {
        return method;
    }

    /**
     * 设置 HTTP 方法。
     */
    public void setMethod(String method) {
        this.method = method;
    }

    /**
     * 返回请求路径。
     */
    public String getPath() {
        return path;
    }

    /**
     * 设置请求路径。
     */
    public void setPath(String path) {
        this.path = path;
    }

    /**
     * 返回命中的规则 ID。
     */
    public Long getRuleId() {
        return ruleId;
    }

    /**
     * 设置命中的规则 ID。
     */
    public void setRuleId(Long ruleId) {
        this.ruleId = ruleId;
    }

    /**
     * 返回命中的规则编码。
     */
    public String getRuleCode() {
        return ruleCode;
    }

    /**
     * 设置命中的规则编码。
     */
    public void setRuleCode(String ruleCode) {
        this.ruleCode = ruleCode;
    }

    /**
     * 返回事件说明。
     */
    public String getMessage() {
        return message;
    }

    /**
     * 设置事件说明。
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * 返回事件创建时间。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }
}
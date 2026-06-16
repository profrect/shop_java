package com.taskmall.risk;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * 接口限流规则实体，过滤器按路径、方法、IP 和登录用户共同构造限流键。
 */
@Entity
@Table(name = "risk_rate_limit_rules")
public class RiskRateLimitRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String ruleCode;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(nullable = false, length = 256)
    private String pathPattern;

    @Column(nullable = false, length = 128)
    private String methods = "*";

    @Column(nullable = false)
    private Integer windowSeconds = 60;

    @Column(nullable = false)
    private Integer maxRequests = 60;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(nullable = false)
    private Integer sortOrder = 0;

    @Column(length = 500)
    private String remark;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 创建限流规则时写入时间，规则通常由迁移或后台管理员创建。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 调整限流阈值或启停状态时刷新更新时间。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 返回规则主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 返回规则编码，风控事件用它记录命中的限流规则。
     */
    public String getRuleCode() {
        return ruleCode;
    }

    /**
     * 设置规则编码，编码全局唯一，便于事件审计。
     */
    public void setRuleCode(String ruleCode) {
        this.ruleCode = ruleCode;
    }

    /**
     * 返回规则名称，后台配置页展示给管理员。
     */
    public String getName() {
        return name;
    }

    /**
     * 设置规则名称，名称应描述限流保护的业务入口。
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 返回路径匹配表达式，支持精确路径和星号通配。
     */
    public String getPathPattern() {
        return pathPattern;
    }

    /**
     * 设置路径匹配表达式，过滤器会按排序值命中第一条有效规则。
     */
    public void setPathPattern(String pathPattern) {
        this.pathPattern = pathPattern;
    }

    /**
     * 返回 HTTP 方法集合，星号表示不限方法。
     */
    public String getMethods() {
        return methods;
    }

    /**
     * 设置 HTTP 方法集合，逗号分隔，保存前由服务层转为大写。
     */
    public void setMethods(String methods) {
        this.methods = methods;
    }

    /**
     * 返回限流窗口秒数，窗口内请求数超过阈值会被拒绝。
     */
    public Integer getWindowSeconds() {
        return windowSeconds;
    }

    /**
     * 设置限流窗口秒数，服务层保证最小为 1 秒。
     */
    public void setWindowSeconds(Integer windowSeconds) {
        this.windowSeconds = windowSeconds;
    }

    /**
     * 返回窗口内最大请求数。
     */
    public Integer getMaxRequests() {
        return maxRequests;
    }

    /**
     * 设置窗口内最大请求数，服务层保证最小为 1 次。
     */
    public void setMaxRequests(Integer maxRequests) {
        this.maxRequests = maxRequests;
    }

    /**
     * 返回启停状态，停用规则不会执行限流。
     */
    public Boolean getEnabled() {
        return enabled;
    }

    /**
     * 设置启停状态，便于临时关闭限流观察业务流量。
     */
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 返回排序值，越小越早匹配。
     */
    public Integer getSortOrder() {
        return sortOrder;
    }

    /**
     * 设置排序值，用于控制多条规则命中优先级。
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 返回后台备注。
     */
    public String getRemark() {
        return remark;
    }

    /**
     * 设置后台备注。
     */
    public void setRemark(String remark) {
        this.remark = remark;
    }

    /**
     * 返回创建时间。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * 返回更新时间。
     */
    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
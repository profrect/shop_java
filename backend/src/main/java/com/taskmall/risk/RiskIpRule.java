package com.taskmall.risk;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * IP 黑白名单规则实体，前置过滤器会按作用域和启停状态执行准入判断。
 */
@Entity
@Table(name = "risk_ip_rules")
public class RiskIpRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private RiskIpRuleType ruleType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private RiskScope scope = RiskScope.ALL;

    @Column(nullable = false, length = 128)
    private String ipPattern;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(length = 500)
    private String remark;

    private Long createdBy;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 创建规则时写入时间，便于后台追踪规则来源和生效时间。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 规则调整后刷新更新时间，方便管理员排查最近一次风控变更。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 返回规则主键，后台编辑和事件审计通过它关联具体命中的规则。
     */
    public Long getId() {
        return id;
    }

    /**
     * 返回规则类型，ALLOW 表示白名单，BLOCK 表示黑名单。
     */
    public RiskIpRuleType getRuleType() {
        return ruleType;
    }

    /**
     * 设置规则类型，过滤时黑名单优先拦截，白名单用于跳过黑名单判断。
     */
    public void setRuleType(RiskIpRuleType ruleType) {
        this.ruleType = ruleType;
    }

    /**
     * 返回作用域，决定规则作用于全站、前台或后台接口。
     */
    public RiskScope getScope() {
        return scope;
    }

    /**
     * 设置作用域，避免后台风控规则误伤前台用户或反向混用。
     */
    public void setScope(RiskScope scope) {
        this.scope = scope;
    }

    /**
     * 返回 IP 匹配表达式，支持精确 IP、通配符和 CIDR。
     */
    public String getIpPattern() {
        return ipPattern;
    }

    /**
     * 设置 IP 匹配表达式，服务层会先清理空白再保存。
     */
    public void setIpPattern(String ipPattern) {
        this.ipPattern = ipPattern;
    }

    /**
     * 返回启停状态，停用规则不会被过滤器执行。
     */
    public Boolean getEnabled() {
        return enabled;
    }

    /**
     * 设置启停状态，停用用于临时观察而不是删除历史配置。
     */
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 返回后台备注，用于说明封禁或放行原因。
     */
    public String getRemark() {
        return remark;
    }

    /**
     * 设置后台备注，备注不会对前台暴露。
     */
    public void setRemark(String remark) {
        this.remark = remark;
    }

    /**
     * 返回创建管理员 ID，便于审计规则来源。
     */
    public Long getCreatedBy() {
        return createdBy;
    }

    /**
     * 设置创建管理员 ID，系统种子规则可为空。
     */
    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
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
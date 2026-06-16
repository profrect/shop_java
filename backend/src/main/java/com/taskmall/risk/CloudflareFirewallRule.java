package com.taskmall.risk;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * Cloudflare 黑白名单配置实体，当前只保存本地配置和第三方同步边界状态。
 */
@Entity
@Table(name = "cloudflare_firewall_rules")
public class CloudflareFirewallRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private CloudflareRuleType ruleType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private CloudflareTargetType targetType;

    @Column(nullable = false, length = 128)
    private String targetValue;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(nullable = false)
    private Boolean cloudflareSyncEnabled = false;

    @Column(length = 128)
    private String externalRuleId;

    @Column(nullable = false, length = 64)
    private String syncStatus = "LOCAL_ONLY";

    @Column(length = 500)
    private String remark;

    private Long createdBy;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 创建 Cloudflare 规则时写入时间，方便审计本地配置来源。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 规则或同步状态变化时刷新更新时间。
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
     * 返回黑白名单类型。
     */
    public CloudflareRuleType getRuleType() {
        return ruleType;
    }

    /**
     * 设置黑白名单类型。
     */
    public void setRuleType(CloudflareRuleType ruleType) {
        this.ruleType = ruleType;
    }

    /**
     * 返回目标类型，例如 IP、CIDR、国家或 ASN。
     */
    public CloudflareTargetType getTargetType() {
        return targetType;
    }

    /**
     * 设置目标类型。
     */
    public void setTargetType(CloudflareTargetType targetType) {
        this.targetType = targetType;
    }

    /**
     * 返回目标值，当前只保存本地配置不调用外部 API。
     */
    public String getTargetValue() {
        return targetValue;
    }

    /**
     * 设置目标值，服务层会清理空白。
     */
    public void setTargetValue(String targetValue) {
        this.targetValue = targetValue;
    }

    /**
     * 返回启停状态，停用规则不会进入同步计划。
     */
    public Boolean getEnabled() {
        return enabled;
    }

    /**
     * 设置启停状态。
     */
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 返回是否允许后续 Cloudflare 同步，当前仅作为边界标记。
     */
    public Boolean getCloudflareSyncEnabled() {
        return cloudflareSyncEnabled;
    }

    /**
     * 设置是否允许 Cloudflare 同步，不包含任何真实 API 密钥。
     */
    public void setCloudflareSyncEnabled(Boolean cloudflareSyncEnabled) {
        this.cloudflareSyncEnabled = cloudflareSyncEnabled;
    }

    /**
     * 返回外部规则 ID，真实同步接入后可回写该字段。
     */
    public String getExternalRuleId() {
        return externalRuleId;
    }

    /**
     * 设置外部规则 ID。
     */
    public void setExternalRuleId(String externalRuleId) {
        this.externalRuleId = externalRuleId;
    }

    /**
     * 返回同步状态，默认 LOCAL_ONLY 表示仅本地保存。
     */
    public String getSyncStatus() {
        return syncStatus;
    }

    /**
     * 设置同步状态，当前不会实际调用 Cloudflare API。
     */
    public void setSyncStatus(String syncStatus) {
        this.syncStatus = syncStatus;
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
     * 返回创建管理员 ID。
     */
    public Long getCreatedBy() {
        return createdBy;
    }

    /**
     * 设置创建管理员 ID。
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
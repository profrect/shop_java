package com.taskmall.risk;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * 敏感操作二次校验规则，记录不同业务动作是否要求资金密码或 Google Auth。
 */
@Entity
@Table(name = "sensitive_operation_rules")
public class SensitiveOperationRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String operationCode;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(nullable = false)
    private Boolean fundPasswordRequired = false;

    @Column(nullable = false)
    private Boolean googleAuthRequired = false;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(length = 500)
    private String remark;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 首次保存时写更新时间，便于后台展示当前策略版本。
     */
    @PrePersist
    void prePersist() {
        updatedAt = Instant.now();
    }

    /**
     * 修改策略后刷新更新时间。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 返回策略主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 返回操作编码，业务服务以稳定编码查询二次校验策略。
     */
    public String getOperationCode() {
        return operationCode;
    }

    /**
     * 设置操作编码，编码全局唯一。
     */
    public void setOperationCode(String operationCode) {
        this.operationCode = operationCode;
    }

    /**
     * 返回策略名称，后台用于展示操作含义。
     */
    public String getName() {
        return name;
    }

    /**
     * 设置策略名称。
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 返回是否要求资金密码。
     */
    public Boolean getFundPasswordRequired() {
        return fundPasswordRequired;
    }

    /**
     * 设置是否要求资金密码，提现和转账默认开启。
     */
    public void setFundPasswordRequired(Boolean fundPasswordRequired) {
        this.fundPasswordRequired = fundPasswordRequired;
    }

    /**
     * 返回是否要求 Google Auth，当前作为可替换校验边界。
     */
    public Boolean getGoogleAuthRequired() {
        return googleAuthRequired;
    }

    /**
     * 设置是否要求 Google Auth，未接真实策略时不应强制开启。
     */
    public void setGoogleAuthRequired(Boolean googleAuthRequired) {
        this.googleAuthRequired = googleAuthRequired;
    }

    /**
     * 返回启停状态，停用后业务按现有硬编码安全校验兜底。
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
     * 返回更新时间。
     */
    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
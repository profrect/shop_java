package com.taskmall.content;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * 监管机构展示配置，用于前台展示合规说明、监管机构或资金安全背书信息。
 */
@Entity
@Table(name = "regulatory_agencies")
public class RegulatoryAgency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(length = 512)
    private String logoUrl;

    @Column(length = 512)
    private String websiteUrl;

    @Column(nullable = false)
    private Integer sortOrder = 0;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 首次保存监管机构时写入时间，方便后台判断配置创建顺序。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 后台调整名称、链接、排序或启停时更新时间，便于追踪前台展示变化。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 获取监管机构主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取监管机构或合规信息名称。
     */
    public String getName() {
        return name;
    }

    /**
     * 设置监管机构或合规信息名称，前台列表以该名称作为主展示文案。
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 获取监管机构说明，用于补充展示合规职责或资金安全说明。
     */
    public String getDescription() {
        return description;
    }

    /**
     * 设置监管机构说明，空值表示前台只展示名称和链接。
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * 获取监管机构 Logo 地址。
     */
    public String getLogoUrl() {
        return logoUrl;
    }

    /**
     * 设置监管机构 Logo 地址，用于前台合规卡片的品牌展示。
     */
    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    /**
     * 获取监管机构官网或说明链接。
     */
    public String getWebsiteUrl() {
        return websiteUrl;
    }

    /**
     * 设置监管机构官网或说明链接，前台点击时会跳转到该地址。
     */
    public void setWebsiteUrl(String websiteUrl) {
        this.websiteUrl = websiteUrl;
    }

    /**
     * 获取排序值，数值越小越靠前展示。
     */
    public Integer getSortOrder() {
        return sortOrder;
    }

    /**
     * 设置排序值，后台用它控制多个监管信息的展示优先级。
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 获取启用状态。
     */
    public Boolean getEnabled() {
        return enabled;
    }

    /**
     * 设置启用状态，停用后前台不会继续展示该监管信息。
     */
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 获取创建时间。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }
}
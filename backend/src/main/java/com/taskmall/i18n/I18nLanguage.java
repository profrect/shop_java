package com.taskmall.i18n;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * 平台语言配置，控制前台可切换语言和后台可维护的文案范围。
 */
@Entity
@Table(name = "i18n_languages")
public class I18nLanguage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 16)
    private String code;

    @Column(nullable = false, length = 64)
    private String name;

    @Column(nullable = false, length = 64)
    private String nativeName;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(nullable = false)
    private Boolean defaultLanguage = false;

    @Column(nullable = false)
    private Integer sortOrder = 0;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 首次保存时写入创建和更新时间，语言配置变更需要可追踪的后台时间口径。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 语言名称、启停或默认语言变更时刷新更新时间，方便运营确认当前语言状态。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 获取语言主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取语言编码，前后台接口使用该编码选择文案和内容。
     */
    public String getCode() {
        return code;
    }

    /**
     * 设置语言编码，编码作为内容和文案的稳定关联键。
     */
    public void setCode(String code) {
        this.code = code;
    }

    /**
     * 获取语言英文或后台管理名称。
     */
    public String getName() {
        return name;
    }

    /**
     * 设置语言英文或后台管理名称。
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 获取语言本地名称，前台语言切换器优先展示该名称。
     */
    public String getNativeName() {
        return nativeName;
    }

    /**
     * 设置语言本地名称，帮助用户识别自己熟悉的语言。
     */
    public void setNativeName(String nativeName) {
        this.nativeName = nativeName;
    }

    /**
     * 获取语言启用状态，停用语言不会出现在前台切换器。
     */
    public Boolean getEnabled() {
        return enabled;
    }

    /**
     * 设置语言启用状态，停用不会删除已有翻译数据。
     */
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 获取默认语言标记，默认语言用于内容和文案缺失时兜底。
     */
    public Boolean getDefaultLanguage() {
        return defaultLanguage;
    }

    /**
     * 设置默认语言标记，同一时间服务层只允许一个默认语言生效。
     */
    public void setDefaultLanguage(Boolean defaultLanguage) {
        this.defaultLanguage = defaultLanguage;
    }

    /**
     * 获取语言排序值，数值越小越靠前展示。
     */
    public Integer getSortOrder() {
        return sortOrder;
    }

    /**
     * 设置语言排序值，后台用它控制前台切换器展示顺序。
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 获取语言创建时间。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * 获取语言更新时间。
     */
    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
package com.taskmall.content;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * 内容文章配置，承载帮助中心、协议、隐私政策和公司简介等静态运营内容。
 */
@Entity
@Table(name = "content_articles")
public class ContentArticle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 16)
    private String languageCode = "zh-CN";

    @Column(nullable = false, length = 128)
    private String title;

    @Column(length = 255)
    private String summary;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ContentArticleCategory category;

    @Column(nullable = false)
    private Integer sortOrder = 0;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 首次保存时写入时间，确保文章内容在后台有稳定的创建审计口径。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 文章内容、分类、排序或启停变化时刷新时间，便于定位内容版本变化。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 获取文章主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取文章语言编码，前台内容入口按当前语言读取文章版本。
     */
    public String getLanguageCode() {
        return languageCode;
    }

    /**
     * 设置文章语言编码，协议、帮助和简介可按语言分别维护。
     */
    public void setLanguageCode(String languageCode) {
        this.languageCode = languageCode;
    }

    /**
     * 获取文章标题。
     */
    public String getTitle() {
        return title;
    }

    /**
     * 设置文章标题。
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * 获取文章摘要。
     */
    public String getSummary() {
        return summary;
    }

    /**
     * 设置文章摘要，用于列表页快速说明内容用途。
     */
    public void setSummary(String summary) {
        this.summary = summary;
    }

    /**
     * 获取文章正文。
     */
    public String getContent() {
        return content;
    }

    /**
     * 设置文章正文。
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * 获取文章分类。
     */
    public ContentArticleCategory getCategory() {
        return category;
    }

    /**
     * 设置文章分类，前台会按分类组织帮助、协议和公司信息入口。
     */
    public void setCategory(ContentArticleCategory category) {
        this.category = category;
    }

    /**
     * 获取文章排序值，数值越小越优先展示。
     */
    public Integer getSortOrder() {
        return sortOrder;
    }

    /**
     * 设置文章排序值，运营可用它控制同分类内容展示顺序。
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 获取文章启用状态。
     */
    public Boolean getEnabled() {
        return enabled;
    }

    /**
     * 设置文章启用状态，停用后前台不会继续展示该内容。
     */
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 获取文章创建时间。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }
}
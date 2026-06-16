package com.taskmall.content;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * 首页轮播配置，承载运营主推入口、活动入口和任务引导内容。
 */
@Entity
@Table(name = "content_banners")
public class ContentBanner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 16)
    private String languageCode = "zh-CN";

    @Column(nullable = false, length = 128)
    private String title;

    @Column(length = 255)
    private String subtitle;

    @Column(length = 512)
    private String imageUrl;

    @Column(length = 512)
    private String linkUrl;

    @Column(nullable = false)
    private Integer sortOrder = 0;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 首次保存时写入时间，确保新轮播在后台排序和审计中有稳定创建口径。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 后台调整轮播内容、排序或启停状态时刷新时间，便于追踪首页展示变化。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 获取轮播主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取轮播语言编码，前台按该语言过滤首页运营内容。
     */
    public String getLanguageCode() {
        return languageCode;
    }

    /**
     * 设置轮播语言编码，新增内容默认归属中文，避免老内容升级后丢失展示。
     */
    public void setLanguageCode(String languageCode) {
        this.languageCode = languageCode;
    }

    /**
     * 获取轮播标题。
     */
    public String getTitle() {
        return title;
    }

    /**
     * 设置轮播标题。
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * 获取轮播副标题。
     */
    public String getSubtitle() {
        return subtitle;
    }

    /**
     * 设置轮播副标题。
     */
    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    /**
     * 获取轮播图片地址。
     */
    public String getImageUrl() {
        return imageUrl;
    }

    /**
     * 设置轮播图片地址。
     */
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    /**
     * 获取轮播点击跳转地址。
     */
    public String getLinkUrl() {
        return linkUrl;
    }

    /**
     * 设置轮播点击跳转地址。
     */
    public void setLinkUrl(String linkUrl) {
        this.linkUrl = linkUrl;
    }

    /**
     * 获取轮播排序值，数值越小越靠前展示。
     */
    public Integer getSortOrder() {
        return sortOrder;
    }

    /**
     * 设置轮播排序值，后台通过它控制首页资源优先级。
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 获取轮播启用状态。
     */
    public Boolean getEnabled() {
        return enabled;
    }

    /**
     * 设置轮播启用状态，停用后前台不会继续曝光该入口。
     */
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 获取轮播创建时间。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }
}
package com.taskmall.content;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * 平台公告配置，承载首页滚动通知、充值提现提示和运营公告。
 */
@Entity
@Table(name = "content_announcements")
public class ContentAnnouncement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 16)
    private String languageCode = "zh-CN";

    @Column(nullable = false, length = 128)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false)
    private Integer sortOrder = 0;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 首次保存时写入时间，便于公告按创建和排序维度进行后台管理。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 公告内容、排序或启停变化时刷新时间，便于定位前台通知变更来源。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 获取公告主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取公告语言编码，前台公告栏按当前语言读取内容。
     */
    public String getLanguageCode() {
        return languageCode;
    }

    /**
     * 设置公告语言编码，后台按语言维护不同公告版本。
     */
    public void setLanguageCode(String languageCode) {
        this.languageCode = languageCode;
    }

    /**
     * 获取公告标题。
     */
    public String getTitle() {
        return title;
    }

    /**
     * 设置公告标题。
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * 获取公告正文。
     */
    public String getContent() {
        return content;
    }

    /**
     * 设置公告正文。
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * 获取公告排序值，数值越小越优先展示。
     */
    public Integer getSortOrder() {
        return sortOrder;
    }

    /**
     * 设置公告排序值，运营可用它控制滚动通知优先级。
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 获取公告启用状态。
     */
    public Boolean getEnabled() {
        return enabled;
    }

    /**
     * 设置公告启用状态，停用后前台不会继续展示该公告。
     */
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 获取公告创建时间。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }
}
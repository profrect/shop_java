package com.taskmall.notification;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * 公告弹窗配置实体，只控制前台弹窗展示，不影响站内信状态和资金状态。
 */
@Entity
@Table(name = "notification_popups")
public class NotificationPopup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 128)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false)
    private Integer sortOrder = 0;

    @Column(nullable = false)
    private Boolean enabled = true;

    private Instant startAt;

    private Instant endAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 首次创建弹窗配置时写入时间，便于后台核对运营配置来源。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 弹窗内容、排序或启停变化时刷新更新时间，帮助运营追踪最近调整。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 获取弹窗主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取弹窗标题。
     */
    public String getTitle() {
        return title;
    }

    /**
     * 设置弹窗标题，标题会直接展示给前台用户。
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * 获取弹窗正文。
     */
    public String getContent() {
        return content;
    }

    /**
     * 设置弹窗正文，正文只用于通知展示，不会触发任何业务状态变更。
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * 获取排序值，排序越小越优先展示。
     */
    public Integer getSortOrder() {
        return sortOrder;
    }

    /**
     * 设置排序值，用于控制多个弹窗的前台展示顺序。
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 获取启停状态，停用后前台不会再读取该弹窗。
     */
    public Boolean getEnabled() {
        return enabled;
    }

    /**
     * 设置启停状态，停用只影响展示，不删除历史配置。
     */
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 获取弹窗开始展示时间，空值表示立即生效。
     */
    public Instant getStartAt() {
        return startAt;
    }

    /**
     * 设置弹窗开始展示时间，用于运营活动的定时开放。
     */
    public void setStartAt(Instant startAt) {
        this.startAt = startAt;
    }

    /**
     * 获取弹窗结束展示时间，空值表示长期有效。
     */
    public Instant getEndAt() {
        return endAt;
    }

    /**
     * 设置弹窗结束展示时间，到期后前台不再展示。
     */
    public void setEndAt(Instant endAt) {
        this.endAt = endAt;
    }

    /**
     * 获取创建时间。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * 获取更新时间。
     */
    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
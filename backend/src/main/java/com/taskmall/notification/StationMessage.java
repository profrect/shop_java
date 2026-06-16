package com.taskmall.notification;

import com.taskmall.user.UserRole;
import jakarta.persistence.*;

import java.time.Instant;

/**
 * 站内信实体，保存消息正文和收件范围，已读状态由独立表记录。
 */
@Entity
@Table(name = "station_messages")
public class StationMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private StationMessageTargetType targetType = StationMessageTargetType.ALL;

    private Long recipientUserId;

    private Integer targetVipLevel;

    @Enumerated(EnumType.STRING)
    @Column(length = 32)
    private UserRole targetRole;

    @Column(nullable = false, length = 128)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false)
    private Long createdBy;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * 创建站内信时写入发送时间，收件箱按该时间倒序展示。
     */
    @PrePersist
    void prePersist() {
        createdAt = Instant.now();
    }

    /**
     * 获取站内信主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取站内信目标范围，服务层用它判断消息是否对当前用户可见。
     */
    public StationMessageTargetType getTargetType() {
        return targetType;
    }

    /**
     * 设置站内信目标范围，范围决定广播、定向、VIP 或角色消息的可见边界。
     */
    public void setTargetType(StationMessageTargetType targetType) {
        this.targetType = targetType;
    }

    /**
     * 获取收件会员 ID，空值表示全站广播。
     */
    public Long getRecipientUserId() {
        return recipientUserId;
    }

    /**
     * 设置收件会员 ID，定向消息必须指定用户，全站广播保持空值。
     */
    public void setRecipientUserId(Long recipientUserId) {
        this.recipientUserId = recipientUserId;
    }

    /**
     * 获取目标 VIP 等级，VIP 消息按该等级及以上会员可见。
     */
    public Integer getTargetVipLevel() {
        return targetVipLevel;
    }

    /**
     * 设置目标 VIP 等级，避免运营消息误发给等级不足的会员。
     */
    public void setTargetVipLevel(Integer targetVipLevel) {
        this.targetVipLevel = targetVipLevel;
    }

    /**
     * 获取目标角色，角色消息按 MEMBER 或 ADMIN 边界展示。
     */
    public UserRole getTargetRole() {
        return targetRole;
    }

    /**
     * 设置目标角色，后台可用于区分会员侧通知和管理员侧通知。
     */
    public void setTargetRole(UserRole targetRole) {
        this.targetRole = targetRole;
    }

    /**
     * 获取消息标题。
     */
    public String getTitle() {
        return title;
    }

    /**
     * 设置消息标题，标题会展示在用户收件箱和后台列表中。
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * 获取消息正文。
     */
    public String getContent() {
        return content;
    }

    /**
     * 设置消息正文，正文只保存通知内容，不触发业务动作。
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * 获取发送管理员 ID，便于后台审计消息来源。
     */
    public Long getCreatedBy() {
        return createdBy;
    }

    /**
     * 设置发送管理员 ID，站内信必须能追踪到具体后台操作者。
     */
    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    /**
     * 获取发送时间。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }
}
package com.taskmall.notification;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * 站内信已读记录实体，用独立唯一约束保证同一用户同一消息只标记一次已读。
 */
@Entity
@Table(name = "station_message_reads")
public class StationMessageRead {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long messageId;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, updatable = false)
    private Instant readAt;

    /**
     * 首次标记已读时写入时间，重复标记由唯一约束和服务层幂等处理兜底。
     */
    @PrePersist
    void prePersist() {
        readAt = Instant.now();
    }

    /**
     * 获取已读记录主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取已读消息 ID。
     */
    public Long getMessageId() {
        return messageId;
    }

    /**
     * 设置已读消息 ID。
     */
    public void setMessageId(Long messageId) {
        this.messageId = messageId;
    }

    /**
     * 获取已读用户 ID。
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置已读用户 ID，必须与当前登录用户一致。
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 获取已读时间。
     */
    public Instant getReadAt() {
        return readAt;
    }
}
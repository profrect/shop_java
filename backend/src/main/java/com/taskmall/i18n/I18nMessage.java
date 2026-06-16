package com.taskmall.i18n;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * 多语言文案配置，承载前台固定入口文案和可配置提示语。
 */
@Entity
@Table(name = "i18n_messages", uniqueConstraints = @UniqueConstraint(name = "uk_i18n_messages_language_key", columnNames = {"language_code", "message_key"}))
public class I18nMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 16)
    private String languageCode;

    @Column(nullable = false, length = 128)
    private String messageKey;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String messageValue;

    @Column(length = 255)
    private String description;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 首次保存时写入创建和更新时间，方便后台追踪文案来源。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 文案内容或说明变更时刷新更新时间，便于定位前台展示变化。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 获取文案主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取语言编码，文案按语言隔离维护。
     */
    public String getLanguageCode() {
        return languageCode;
    }

    /**
     * 设置语言编码，必须对应已存在语言配置。
     */
    public void setLanguageCode(String languageCode) {
        this.languageCode = languageCode;
    }

    /**
     * 获取文案键，前台通过稳定键读取对应语言值。
     */
    public String getMessageKey() {
        return messageKey;
    }

    /**
     * 设置文案键，键名不随具体语言变化。
     */
    public void setMessageKey(String messageKey) {
        this.messageKey = messageKey;
    }

    /**
     * 获取文案值，前台最终展示该内容。
     */
    public String getMessageValue() {
        return messageValue;
    }

    /**
     * 设置文案值，空值会由服务层拒绝，避免前台出现空白入口。
     */
    public void setMessageValue(String messageValue) {
        this.messageValue = messageValue;
    }

    /**
     * 获取文案说明，后台用它解释该键的业务位置。
     */
    public String getDescription() {
        return description;
    }

    /**
     * 设置文案说明，帮助运营维护时理解影响范围。
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * 获取文案创建时间。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * 获取文案更新时间。
     */
    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
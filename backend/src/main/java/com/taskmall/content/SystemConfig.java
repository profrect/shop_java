package com.taskmall.content;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * 系统配置项，保存站点名称、客服入口、公司信息和协议文章入口等全局运营配置。
 */
@Entity
@Table(name = "system_configs")
public class SystemConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 96)
    private String configKey;

    @Column(columnDefinition = "TEXT")
    private String configValue;

    @Column(length = 255)
    private String description;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 首次保存配置时写入创建和更新时间，确保后台能追踪配置初始化时点。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 配置值被后台调整时刷新时间，便于排查站点展示内容何时发生变化。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 获取配置主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取稳定配置键，服务层按固定键组装前台可读的站点配置。
     */
    public String getConfigKey() {
        return configKey;
    }

    /**
     * 设置稳定配置键，新增配置项时必须保持全局唯一，避免覆盖其他业务配置。
     */
    public void setConfigKey(String configKey) {
        this.configKey = configKey;
    }

    /**
     * 获取配置值，空值代表该配置暂不对前台展示。
     */
    public String getConfigValue() {
        return configValue;
    }

    /**
     * 设置配置值，服务层会在写入前清理空白，避免无效内容进入前台展示。
     */
    public void setConfigValue(String configValue) {
        this.configValue = configValue;
    }

    /**
     * 获取配置说明，后台排查配置用途时使用。
     */
    public String getDescription() {
        return description;
    }

    /**
     * 设置配置说明，说明不参与前台展示，只用于后台维护识别。
     */
    public void setDescription(String description) {
        this.description = description;
    }
}
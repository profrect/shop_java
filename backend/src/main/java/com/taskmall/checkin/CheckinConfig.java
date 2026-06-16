package com.taskmall.checkin;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 签到配置，控制每日签到是否开放以及单次签到奖励金额。
 */
@Entity
@Table(name = "checkin_configs")
public class CheckinConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal rewardAmount = BigDecimal.ZERO;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(length = 255)
    private String description;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 首次保存配置时写入时间，便于后台识别配置初始化来源。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 奖励金额或启停状态变化时刷新时间，便于排查签到策略调整时点。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 获取签到配置主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取每日签到奖励金额。
     */
    public BigDecimal getRewardAmount() {
        return rewardAmount;
    }

    /**
     * 设置每日签到奖励金额，签到时会按当时配置快照写入记录。
     */
    public void setRewardAmount(BigDecimal rewardAmount) {
        this.rewardAmount = rewardAmount;
    }

    /**
     * 获取签到启用状态。
     */
    public Boolean getEnabled() {
        return enabled;
    }

    /**
     * 设置签到启用状态，停用后用户不能继续签到领奖。
     */
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 获取配置说明。
     */
    public String getDescription() {
        return description;
    }

    /**
     * 设置配置说明，用于后台提示签到奖励策略。
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * 获取配置创建时间。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * 获取配置更新时间。
     */
    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
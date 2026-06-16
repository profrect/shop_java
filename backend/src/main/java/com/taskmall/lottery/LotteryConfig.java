package com.taskmall.lottery;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * 抽奖全局配置实体，控制抽奖入口启停和用户每日抽奖次数。
 */
@Entity
@Table(name = "lottery_configs")
public class LotteryConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer dailyDrawLimit = 1;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 首次保存时写入创建和更新时间，保证后台配置可追踪。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 后台更新抽奖配置时刷新更新时间。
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
     * 获取每日抽奖次数上限。
     */
    public Integer getDailyDrawLimit() {
        return dailyDrawLimit;
    }

    /**
     * 设置每日抽奖次数上限。
     */
    public void setDailyDrawLimit(Integer dailyDrawLimit) {
        this.dailyDrawLimit = dailyDrawLimit;
    }

    /**
     * 获取抽奖入口启停状态。
     */
    public Boolean getEnabled() {
        return enabled;
    }

    /**
     * 设置抽奖入口启停状态。
     */
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 获取抽奖说明。
     */
    public String getDescription() {
        return description;
    }

    /**
     * 设置抽奖说明。
     */
    public void setDescription(String description) {
        this.description = description;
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
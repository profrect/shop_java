package com.taskmall.task;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 任务配置实体，对应后台维护的任务大厅商品化任务。
 */
@Entity
@Table(name = "tasks")
public class MallTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 128)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal reward = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private TaskRewardMode rewardMode = TaskRewardMode.FIXED;

    @Column(nullable = false)
    private Integer requiredVipLevel = 0;

    @Column(nullable = false)
    private Integer dailyClaimLimit = 0;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal minAvailableBalance = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private TaskStatus status = TaskStatus.ENABLED;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 首次保存时写入创建和更新时间，避免依赖数据库默认值回填到实体。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 每次更新任务配置时刷新更新时间，便于后台识别最近改动。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 获取任务主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取任务标题。
     */
    public String getTitle() {
        return title;
    }

    /**
     * 设置任务标题。
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * 获取任务说明。
     */
    public String getDescription() {
        return description;
    }

    /**
     * 设置任务说明。
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * 获取任务基础奖励金额。
     */
    public BigDecimal getReward() {
        return reward;
    }

    /**
     * 设置任务基础奖励金额，实际到账金额会在领取时按收益模式计算并快照到任务记录。
     */
    public void setReward(BigDecimal reward) {
        this.reward = reward;
    }

    /**
     * 获取任务收益模式，固定收益直接用基础奖励，VIP 加成会叠加会员权益系数。
     */
    public TaskRewardMode getRewardMode() {
        return rewardMode;
    }

    /**
     * 设置任务收益模式，用于后台区分标准任务和会员加成任务。
     */
    public void setRewardMode(TaskRewardMode rewardMode) {
        this.rewardMode = rewardMode;
    }

    /**
     * 获取领取任务所需的最低 VIP 等级。
     */
    public Integer getRequiredVipLevel() {
        return requiredVipLevel;
    }

    /**
     * 设置领取任务所需的最低 VIP 等级。
     */
    public void setRequiredVipLevel(Integer requiredVipLevel) {
        this.requiredVipLevel = requiredVipLevel;
    }

    /**
     * 获取该任务每天允许被领取的总次数，0 表示不限制任务库存。
     */
    public Integer getDailyClaimLimit() {
        return dailyClaimLimit;
    }

    /**
     * 设置该任务每天允许被领取的总次数，用于控制高收益任务每日发放规模。
     */
    public void setDailyClaimLimit(Integer dailyClaimLimit) {
        this.dailyClaimLimit = dailyClaimLimit;
    }

    /**
     * 获取领取任务所需的最低可用余额，0 表示不要求余额门槛。
     */
    public BigDecimal getMinAvailableBalance() {
        return minAvailableBalance;
    }

    /**
     * 设置领取任务所需的最低可用余额，用于高价值任务的资金门槛风控。
     */
    public void setMinAvailableBalance(BigDecimal minAvailableBalance) {
        this.minAvailableBalance = minAvailableBalance;
    }

    /**
     * 获取任务启用状态。
     */
    public TaskStatus getStatus() {
        return status;
    }

    /**
     * 设置任务启用状态。
     */
    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    /**
     * 获取任务创建时间。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }
}
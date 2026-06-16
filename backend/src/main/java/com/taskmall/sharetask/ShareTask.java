package com.taskmall.sharetask;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 分享任务配置实体，保存运营配置的分享任务奖励、门槛和提交凭证要求。
 */
@Entity
@Table(name = "share_tasks")
public class ShareTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 128)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal reward = BigDecimal.ZERO;

    @Column(nullable = false)
    private Integer requiredVipLevel = 0;

    @Column(nullable = false)
    private Integer dailyClaimLimit = 0;

    @Column(length = 500)
    private String proofRequirement;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ShareTaskStatus status = ShareTaskStatus.ENABLED;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 首次保存时写入创建和更新时间，保证后台列表能按配置时间展示。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 后台更新分享任务配置时刷新更新时间，方便运营识别最近改动。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 获取分享任务主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取分享任务标题。
     */
    public String getTitle() {
        return title;
    }

    /**
     * 设置分享任务标题。
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * 获取分享任务说明。
     */
    public String getDescription() {
        return description;
    }

    /**
     * 设置分享任务说明。
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * 获取审核通过后发放的奖励金额。
     */
    public BigDecimal getReward() {
        return reward;
    }

    /**
     * 设置审核通过后发放的奖励金额。
     */
    public void setReward(BigDecimal reward) {
        this.reward = reward;
    }

    /**
     * 获取领取分享任务所需的最低 VIP 等级。
     */
    public Integer getRequiredVipLevel() {
        return requiredVipLevel;
    }

    /**
     * 设置领取分享任务所需的最低 VIP 等级。
     */
    public void setRequiredVipLevel(Integer requiredVipLevel) {
        this.requiredVipLevel = requiredVipLevel;
    }

    /**
     * 获取每日可领取数量上限，0 表示不限制该分享任务当天领取总量。
     */
    public Integer getDailyClaimLimit() {
        return dailyClaimLimit;
    }

    /**
     * 设置每日可领取数量上限，用于控制分享任务奖励发放规模。
     */
    public void setDailyClaimLimit(Integer dailyClaimLimit) {
        this.dailyClaimLimit = dailyClaimLimit;
    }

    /**
     * 获取分享凭证要求，前台用它提示用户提交截图或链接。
     */
    public String getProofRequirement() {
        return proofRequirement;
    }

    /**
     * 设置分享凭证要求。
     */
    public void setProofRequirement(String proofRequirement) {
        this.proofRequirement = proofRequirement;
    }

    /**
     * 获取分享任务启停状态。
     */
    public ShareTaskStatus getStatus() {
        return status;
    }

    /**
     * 设置分享任务启停状态。
     */
    public void setStatus(ShareTaskStatus status) {
        this.status = status;
    }

    /**
     * 获取分享任务创建时间。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * 获取分享任务更新时间。
     */
    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
package com.taskmall.taskcenter;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 任务中心任务配置实体，将商品任务、视频任务和 VA 任务统一为可领取、可审核、可发奖的配置。
 */
@Entity
@Table(name = "task_center_items")
public class TaskCenterItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long productId;

    @Column(nullable = false, length = 128)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private TaskCenterItemType taskType = TaskCenterItemType.PRODUCT;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal reward = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private TaskCenterRewardMode rewardMode = TaskCenterRewardMode.FIXED;

    @Column(nullable = false)
    private Integer requiredVipLevel = 0;

    @Column(nullable = false)
    private Integer dailyClaimLimit = 0;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal minAvailableBalance = BigDecimal.ZERO;

    @Column(nullable = false)
    private Boolean proofRequired = true;

    @Column(length = 500)
    private String proofRequirement;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private TaskCenterItemStatus status = TaskCenterItemStatus.ENABLED;

    @Column(nullable = false)
    private Integer sortOrder = 0;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 首次保存任务配置时写入创建和更新时间，领取记录会快照关键配置，历史记录不依赖后续配置变更。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 任务中心配置变更时刷新更新时间，便于后台识别最近调整。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 获取任务配置主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取关联商品 ID。
     */
    public Long getProductId() {
        return productId;
    }

    /**
     * 设置关联商品 ID，允许为空以支持纯视频或 VA 任务。
     */
    public void setProductId(Long productId) {
        this.productId = productId;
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
     * 获取任务类型。
     */
    public TaskCenterItemType getTaskType() {
        return taskType;
    }

    /**
     * 设置任务类型，前后台按类型展示商品、视频和 VA 任务入口。
     */
    public void setTaskType(TaskCenterItemType taskType) {
        this.taskType = taskType;
    }

    /**
     * 获取基础奖励金额。
     */
    public BigDecimal getReward() {
        return reward;
    }

    /**
     * 设置基础奖励金额，实际到账金额会在领取时快照。
     */
    public void setReward(BigDecimal reward) {
        this.reward = reward;
    }

    /**
     * 获取收益模式。
     */
    public TaskCenterRewardMode getRewardMode() {
        return rewardMode;
    }

    /**
     * 设置收益模式，VIP 加成会按领取时用户等级计算。
     */
    public void setRewardMode(TaskCenterRewardMode rewardMode) {
        this.rewardMode = rewardMode;
    }

    /**
     * 获取领取所需最低 VIP 等级。
     */
    public Integer getRequiredVipLevel() {
        return requiredVipLevel;
    }

    /**
     * 设置领取所需最低 VIP 等级。
     */
    public void setRequiredVipLevel(Integer requiredVipLevel) {
        this.requiredVipLevel = requiredVipLevel;
    }

    /**
     * 获取任务每日领取总量上限，0 表示不限量。
     */
    public Integer getDailyClaimLimit() {
        return dailyClaimLimit;
    }

    /**
     * 设置任务每日领取总量上限，配合任务行锁防止并发突破库存。
     */
    public void setDailyClaimLimit(Integer dailyClaimLimit) {
        this.dailyClaimLimit = dailyClaimLimit;
    }

    /**
     * 获取领取任务所需最低可用余额。
     */
    public BigDecimal getMinAvailableBalance() {
        return minAvailableBalance;
    }

    /**
     * 设置领取任务所需最低可用余额，该字段只做准入校验，不冻结或扣减资金。
     */
    public void setMinAvailableBalance(BigDecimal minAvailableBalance) {
        this.minAvailableBalance = minAvailableBalance;
    }

    /**
     * 获取是否要求提交凭证。
     */
    public Boolean getProofRequired() {
        return proofRequired;
    }

    /**
     * 设置是否要求提交凭证，不要求凭证的任务提交时仍需走审核状态流转。
     */
    public void setProofRequired(Boolean proofRequired) {
        this.proofRequired = proofRequired;
    }

    /**
     * 获取凭证要求说明。
     */
    public String getProofRequirement() {
        return proofRequirement;
    }

    /**
     * 设置凭证要求说明。
     */
    public void setProofRequirement(String proofRequirement) {
        this.proofRequirement = proofRequirement;
    }

    /**
     * 获取任务启停状态。
     */
    public TaskCenterItemStatus getStatus() {
        return status;
    }

    /**
     * 设置任务启停状态，停用只阻止新领取，不改变历史记录。
     */
    public void setStatus(TaskCenterItemStatus status) {
        this.status = status;
    }

    /**
     * 获取排序值。
     */
    public Integer getSortOrder() {
        return sortOrder;
    }

    /**
     * 设置排序值，数值越小越靠前。
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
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
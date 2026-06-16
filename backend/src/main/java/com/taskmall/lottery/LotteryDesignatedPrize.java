package com.taskmall.lottery;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * 后台指定中奖实体，保存某个用户下一次抽奖应命中的奖品和使用状态。
 */
@Entity
@Table(name = "lottery_designated_prizes")
public class LotteryDesignatedPrize {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long prizeId;

    @Column(nullable = false)
    private Boolean used = false;

    private Long usedRecordId;

    @Column(length = 500)
    private String remark;

    @Column(nullable = false)
    private Long createdBy;

    private Instant usedAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 首次保存时写入创建和更新时间，指定中奖属于后台强干预，需要保留操作时间线。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 使用或更新指定中奖时刷新更新时间。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 获取指定中奖主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取被指定中奖的用户 ID。
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置被指定中奖的用户 ID。
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 获取指定奖品 ID。
     */
    public Long getPrizeId() {
        return prizeId;
    }

    /**
     * 设置指定奖品 ID。
     */
    public void setPrizeId(Long prizeId) {
        this.prizeId = prizeId;
    }

    /**
     * 获取指定中奖是否已被用户抽奖消耗。
     */
    public Boolean getUsed() {
        return used;
    }

    /**
     * 设置指定中奖是否已被消耗。
     */
    public void setUsed(Boolean used) {
        this.used = used;
    }

    /**
     * 获取消耗该指定中奖的抽奖记录 ID。
     */
    public Long getUsedRecordId() {
        return usedRecordId;
    }

    /**
     * 设置消耗该指定中奖的抽奖记录 ID。
     */
    public void setUsedRecordId(Long usedRecordId) {
        this.usedRecordId = usedRecordId;
    }

    /**
     * 获取后台指定中奖备注。
     */
    public String getRemark() {
        return remark;
    }

    /**
     * 设置后台指定中奖备注。
     */
    public void setRemark(String remark) {
        this.remark = remark;
    }

    /**
     * 获取创建指定中奖的管理员 ID。
     */
    public Long getCreatedBy() {
        return createdBy;
    }

    /**
     * 设置创建指定中奖的管理员 ID。
     */
    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    /**
     * 获取指定中奖被使用的时间。
     */
    public Instant getUsedAt() {
        return usedAt;
    }

    /**
     * 设置指定中奖被使用的时间。
     */
    public void setUsedAt(Instant usedAt) {
        this.usedAt = usedAt;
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
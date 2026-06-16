package com.taskmall.checkin;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * 用户签到记录，按用户和日期唯一，确保每日签到奖励只能领取一次。
 */
@Entity
@Table(name = "checkin_records", uniqueConstraints = {
        @UniqueConstraint(name = "uk_checkin_records_user_date", columnNames = {"user_id", "checkin_date"})
})
public class CheckinRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private LocalDate checkinDate;

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal rewardAmount;

    @Column(nullable = false, unique = true, length = 64)
    private String bizNo;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * 首次保存签到记录时写入时间，作为奖励入账和签到行为的审计时间。
     */
    @PrePersist
    void prePersist() {
        createdAt = Instant.now();
    }

    /**
     * 获取签到记录主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取签到用户 ID。
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置签到用户 ID，用户和日期共同决定每日幂等边界。
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 获取签到日期。
     */
    public LocalDate getCheckinDate() {
        return checkinDate;
    }

    /**
     * 设置签到日期，同一用户同一天只能存在一条记录。
     */
    public void setCheckinDate(LocalDate checkinDate) {
        this.checkinDate = checkinDate;
    }

    /**
     * 获取本次签到奖励金额。
     */
    public BigDecimal getRewardAmount() {
        return rewardAmount;
    }

    /**
     * 设置本次签到奖励金额，金额按签到时配置快照保存，后续调配置不影响历史记录。
     */
    public void setRewardAmount(BigDecimal rewardAmount) {
        this.rewardAmount = rewardAmount;
    }

    /**
     * 获取签到入账业务号。
     */
    public String getBizNo() {
        return bizNo;
    }

    /**
     * 设置签到入账业务号，钱包流水以它做幂等防止重复入账。
     */
    public void setBizNo(String bizNo) {
        this.bizNo = bizNo;
    }

    /**
     * 获取签到创建时间。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }
}
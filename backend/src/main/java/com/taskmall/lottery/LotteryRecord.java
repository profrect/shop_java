package com.taskmall.lottery;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 抽奖记录实体，保存用户每次抽奖命中的奖品快照和入账业务号。
 */
@Entity
@Table(name = "lottery_records")
public class LotteryRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long prizeId;

    @Column(nullable = false, length = 128)
    private String prizeName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private LotteryPrizeType prizeType;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal amount = BigDecimal.ZERO;

    @Column(nullable = false, length = 64, unique = true)
    private String bizNo;

    @Column(nullable = false)
    private Boolean specified = false;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * 首次保存时写入抽奖时间，抽奖记录是最终结果，不允许后续状态流转覆盖时间。
     */
    @PrePersist
    void prePersist() {
        createdAt = Instant.now();
    }

    /**
     * 获取抽奖记录主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取抽奖用户 ID。
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置抽奖用户 ID。
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 获取命中奖品 ID。
     */
    public Long getPrizeId() {
        return prizeId;
    }

    /**
     * 设置命中奖品 ID。
     */
    public void setPrizeId(Long prizeId) {
        this.prizeId = prizeId;
    }

    /**
     * 获取命中奖品名称快照。
     */
    public String getPrizeName() {
        return prizeName;
    }

    /**
     * 设置命中奖品名称快照。
     */
    public void setPrizeName(String prizeName) {
        this.prizeName = prizeName;
    }

    /**
     * 获取命中奖品类型快照。
     */
    public LotteryPrizeType getPrizeType() {
        return prizeType;
    }

    /**
     * 设置命中奖品类型快照。
     */
    public void setPrizeType(LotteryPrizeType prizeType) {
        this.prizeType = prizeType;
    }

    /**
     * 获取余额类奖品金额快照。
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * 设置余额类奖品金额快照。
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * 获取钱包入账业务号，非余额奖也保留业务号用于追踪。
     */
    public String getBizNo() {
        return bizNo;
    }

    /**
     * 设置钱包入账业务号。
     */
    public void setBizNo(String bizNo) {
        this.bizNo = bizNo;
    }

    /**
     * 获取是否为后台指定中奖。
     */
    public Boolean getSpecified() {
        return specified;
    }

    /**
     * 设置是否为后台指定中奖。
     */
    public void setSpecified(Boolean specified) {
        this.specified = specified;
    }

    /**
     * 获取抽奖时间。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }
}
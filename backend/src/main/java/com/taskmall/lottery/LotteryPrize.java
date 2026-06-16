package com.taskmall.lottery;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 抽奖奖品实体，保存奖品类型、中奖金额、权重、库存和启停状态。
 */
@Entity
@Table(name = "lottery_prizes")
public class LotteryPrize {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private LotteryPrizeType prizeType = LotteryPrizeType.BALANCE;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal amount = BigDecimal.ZERO;

    @Column(nullable = false)
    private Integer weight = 1;

    @Column(nullable = false)
    private Integer stock = 0;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 首次保存时写入创建和更新时间，保证奖品配置可追踪。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 后台更新奖品配置或扣减库存时刷新更新时间。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 获取奖品主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取奖品名称。
     */
    public String getName() {
        return name;
    }

    /**
     * 设置奖品名称。
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 获取奖品说明。
     */
    public String getDescription() {
        return description;
    }

    /**
     * 设置奖品说明。
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * 获取奖品类型，余额类会触发钱包入账。
     */
    public LotteryPrizeType getPrizeType() {
        return prizeType;
    }

    /**
     * 设置奖品类型。
     */
    public void setPrizeType(LotteryPrizeType prizeType) {
        this.prizeType = prizeType;
    }

    /**
     * 获取余额类奖品金额。
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * 设置余额类奖品金额。
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * 获取中奖权重，权重越大被抽中的概率越高。
     */
    public Integer getWeight() {
        return weight;
    }

    /**
     * 设置中奖权重。
     */
    public void setWeight(Integer weight) {
        this.weight = weight;
    }

    /**
     * 获取奖品库存，0 表示不限库存。
     */
    public Integer getStock() {
        return stock;
    }

    /**
     * 设置奖品库存，0 表示不限库存。
     */
    public void setStock(Integer stock) {
        this.stock = stock;
    }

    /**
     * 获取奖品启停状态。
     */
    public Boolean getEnabled() {
        return enabled;
    }

    /**
     * 设置奖品启停状态。
     */
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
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
package com.taskmall.vip;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * VIP 等级配置实体，承载升级价格、每日任务额度和收益系数等会员权益。
 */
@Entity
@Table(name = "vip_levels")
public class VipLevel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Integer levelNo;

    @Column(nullable = false, length = 64)
    private String name;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal price = BigDecimal.ZERO;

    @Column(nullable = false)
    private Integer dailyTaskLimit = 0;

    @Column(nullable = false, precision = 10, scale = 6)
    private BigDecimal commissionRate = BigDecimal.ZERO;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 首次保存时写入创建和更新时间，保证实体时间与数据库默认值一致。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * VIP 权益被后台调整时刷新更新时间，便于排查配置变更影响。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 获取 VIP 配置主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取用户实际持有的 VIP 等级数字。
     */
    public Integer getLevelNo() {
        return levelNo;
    }

    /**
     * 设置用户实际持有的 VIP 等级数字。
     */
    public void setLevelNo(Integer levelNo) {
        this.levelNo = levelNo;
    }

    /**
     * 获取 VIP 展示名称。
     */
    public String getName() {
        return name;
    }

    /**
     * 设置 VIP 展示名称。
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 获取升级到该 VIP 等级需要支付的金额。
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * 设置升级到该 VIP 等级需要支付的金额。
     */
    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    /**
     * 获取该 VIP 等级每日可领取任务数量。
     */
    public Integer getDailyTaskLimit() {
        return dailyTaskLimit;
    }

    /**
     * 设置该 VIP 等级每日可领取任务数量。
     */
    public void setDailyTaskLimit(Integer dailyTaskLimit) {
        this.dailyTaskLimit = dailyTaskLimit;
    }

    /**
     * 获取该 VIP 等级的收益系数。
     */
    public BigDecimal getCommissionRate() {
        return commissionRate;
    }

    /**
     * 设置该 VIP 等级的收益系数。
     */
    public void setCommissionRate(BigDecimal commissionRate) {
        this.commissionRate = commissionRate;
    }

    /**
     * 获取 VIP 等级是否开放购买和使用。
     */
    public Boolean getEnabled() {
        return enabled;
    }

    /**
     * 设置 VIP 等级是否开放购买和使用。
     */
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 获取 VIP 等级创建时间。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }
}
package com.taskmall.ranking;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 运营榜单展示数据实体，只用于前台展示混排，不参与任何钱包、任务或充值结算。
 */
@Entity
@Table(name = "operation_ranking_entries")
public class OperationRankingEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private RankingType rankingType;

    @Column(nullable = false, length = 128)
    private String displayName;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal amount = BigDecimal.ZERO;

    @Column(nullable = false)
    private Integer sortOrder = 0;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(length = 500)
    private String remark;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 首次保存运营展示数据时写入时间，方便后台追踪展示数据创建来源。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 后台调整展示金额、排序或启停时刷新更新时间。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 获取运营展示数据主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取所属排行榜类型。
     */
    public RankingType getRankingType() {
        return rankingType;
    }

    /**
     * 设置所属排行榜类型。
     */
    public void setRankingType(RankingType rankingType) {
        this.rankingType = rankingType;
    }

    /**
     * 获取前台展示名称，运营数据不要求绑定真实用户。
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * 设置前台展示名称，通常使用脱敏账号或运营昵称。
     */
    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    /**
     * 获取展示金额，该金额只用于榜单展示，不进入钱包余额。
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * 设置展示金额，该金额不得被其他资金模块消费。
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * 获取排序值，排序越小越靠前。
     */
    public Integer getSortOrder() {
        return sortOrder;
    }

    /**
     * 设置排序值，用于运营控制展示顺序。
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 获取启停状态，停用后不进入前台展示混排。
     */
    public Boolean getEnabled() {
        return enabled;
    }

    /**
     * 设置启停状态，停用不会删除历史运营展示配置。
     */
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 获取后台备注，便于说明该展示数据的运营用途。
     */
    public String getRemark() {
        return remark;
    }

    /**
     * 设置后台备注，备注不会在前台展示。
     */
    public void setRemark(String remark) {
        this.remark = remark;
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
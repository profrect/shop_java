package com.taskmall.taskcenter;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 任务中心商品实体，承载任务展示所需的商品名称、图片、价格和启停状态。
 */
@Entity
@Table(name = "task_products")
public class TaskProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 500)
    private String imageUrl;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal price = BigDecimal.ZERO;

    @Column(nullable = false)
    private Integer investmentDays = 1;

    @Column(nullable = false, precision = 12, scale = 4)
    private BigDecimal dailyYieldRate = BigDecimal.ZERO;

    @Column(nullable = false, length = 32)
    private String yieldType = "FIXED";

    @Column(nullable = false, length = 32)
    private String salesStatus = "ON_SALE";

    @Column(nullable = false, length = 32)
    private String dividendType = "AFTER_REVIEW";

    @Column(length = 64)
    private String dividendTime;

    @Column(nullable = false)
    private Boolean immediateDividend = false;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal bonusAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal maxInvestAmount = BigDecimal.ZERO;

    @Column(nullable = false)
    private Integer purchasedProgress = 0;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal originalPrice = BigDecimal.ZERO;

    @Column(nullable = false, length = 32)
    private String productType = "INVESTMENT";

    @Column(length = 1000)
    private String investmentNote;

    @Column(nullable = false)
    private Integer sortOrder = 0;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 首次保存商品时写入创建和更新时间，避免依赖数据库默认值回填到实体。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 商品配置变更时刷新更新时间，便于后台识别最近调整。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 获取商品主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取商品名称。
     */
    public String getName() {
        return name;
    }

    /**
     * 设置商品名称。
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 获取商品说明。
     */
    public String getDescription() {
        return description;
    }

    /**
     * 设置商品说明。
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * 获取商品图片地址。
     */
    public String getImageUrl() {
        return imageUrl;
    }

    /**
     * 设置商品图片地址，当前只保存 URL，不处理二进制上传。
     */
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    /**
     * 获取商品展示价格。
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * 设置商品展示价格，任务中心不会基于该字段直接扣款。
     */
    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getInvestmentDays() {
        return investmentDays;
    }

    public void setInvestmentDays(Integer investmentDays) {
        this.investmentDays = investmentDays;
    }

    public BigDecimal getDailyYieldRate() {
        return dailyYieldRate;
    }

    public void setDailyYieldRate(BigDecimal dailyYieldRate) {
        this.dailyYieldRate = dailyYieldRate;
    }

    public String getYieldType() {
        return yieldType;
    }

    public void setYieldType(String yieldType) {
        this.yieldType = yieldType;
    }

    public String getSalesStatus() {
        return salesStatus;
    }

    public void setSalesStatus(String salesStatus) {
        this.salesStatus = salesStatus;
    }

    public String getDividendType() {
        return dividendType;
    }

    public void setDividendType(String dividendType) {
        this.dividendType = dividendType;
    }

    public String getDividendTime() {
        return dividendTime;
    }

    public void setDividendTime(String dividendTime) {
        this.dividendTime = dividendTime;
    }

    public Boolean getImmediateDividend() {
        return immediateDividend;
    }

    public void setImmediateDividend(Boolean immediateDividend) {
        this.immediateDividend = immediateDividend;
    }

    public BigDecimal getBonusAmount() {
        return bonusAmount;
    }

    public void setBonusAmount(BigDecimal bonusAmount) {
        this.bonusAmount = bonusAmount;
    }

    public BigDecimal getMaxInvestAmount() {
        return maxInvestAmount;
    }

    public void setMaxInvestAmount(BigDecimal maxInvestAmount) {
        this.maxInvestAmount = maxInvestAmount;
    }

    public Integer getPurchasedProgress() {
        return purchasedProgress;
    }

    public void setPurchasedProgress(Integer purchasedProgress) {
        this.purchasedProgress = purchasedProgress;
    }

    public BigDecimal getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(BigDecimal originalPrice) {
        this.originalPrice = originalPrice;
    }

    public String getProductType() {
        return productType;
    }

    public void setProductType(String productType) {
        this.productType = productType;
    }

    public String getInvestmentNote() {
        return investmentNote;
    }

    public void setInvestmentNote(String investmentNote) {
        this.investmentNote = investmentNote;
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
     * 获取商品是否启用。
     */
    public Boolean getEnabled() {
        return enabled;
    }

    /**
     * 设置商品是否启用，停用后不会影响已领取任务记录。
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
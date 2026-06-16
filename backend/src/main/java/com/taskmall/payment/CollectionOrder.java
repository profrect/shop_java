package com.taskmall.payment;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 归集订单框架，记录资金从业务地址归集到平台地址的人工或适配器处理过程。
 */
@Entity
@Table(name = "collection_orders")
public class CollectionOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String orderNo;

    @Column(nullable = false)
    private Long channelId;

    @Column(nullable = false, length = 192)
    private String sourceAddress;

    @Column(nullable = false, length = 192)
    private String targetAddress;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal amount;

    @Column(nullable = false, length = 16)
    private String currency = "USDT";

    @Column(nullable = false, length = 32)
    private String network;

    @Column(length = 128)
    private String txHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private PaymentOrderStatus status = PaymentOrderStatus.PENDING;

    @Column(length = 64)
    private String adapterStatus;

    @Column(length = 500)
    private String remark;

    @Column(nullable = false)
    private Long createdBy;

    private Instant reviewedAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 创建归集订单时记录时间。归集订单不影响用户钱包，只作为链上资产处理审计。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 归集订单状态或哈希变更时刷新时间，方便后台追踪执行进度。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 返回归集订单主键，用于后台列表定位。
     */
    public Long getId() {
        return id;
    }

    /**
     * 返回归集订单号，外部适配器可用作幂等键。
     */
    public String getOrderNo() {
        return orderNo;
    }

    /**
     * 设置归集订单号，创建后不应变更。
     */
    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    /**
     * 返回通道 ID，归集网络和默认目标地址来自该通道。
     */
    public Long getChannelId() {
        return channelId;
    }

    /**
     * 设置通道 ID，便于回溯归集策略。
     */
    public void setChannelId(Long channelId) {
        this.channelId = channelId;
    }

    /**
     * 返回来源地址，表示需要归集的业务收款地址。
     */
    public String getSourceAddress() {
        return sourceAddress;
    }

    /**
     * 设置来源地址，真实链上校验由后续适配器完成。
     */
    public void setSourceAddress(String sourceAddress) {
        this.sourceAddress = sourceAddress;
    }

    /**
     * 返回目标地址，通常来自通道配置的归集地址。
     */
    public String getTargetAddress() {
        return targetAddress;
    }

    /**
     * 设置目标地址，不能保存私钥或外部凭据。
     */
    public void setTargetAddress(String targetAddress) {
        this.targetAddress = targetAddress;
    }

    /**
     * 返回归集金额，金额为正数。
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * 设置归集金额，服务层会先完成金额校验。
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * 返回币种，创建时从通道复制。
     */
    public String getCurrency() {
        return currency;
    }

    /**
     * 设置币种，归集订单保留创建时的通道快照。
     */
    public void setCurrency(String currency) {
        this.currency = currency;
    }

    /**
     * 返回链网络，创建时从通道复制。
     */
    public String getNetwork() {
        return network;
    }

    /**
     * 设置链网络，便于人工核对链上执行结果。
     */
    public void setNetwork(String network) {
        this.network = network;
    }

    /**
     * 返回链上交易哈希，归集完成后可由后台写入。
     */
    public String getTxHash() {
        return txHash;
    }

    /**
     * 设置链上交易哈希，方便后续审计和对账。
     */
    public void setTxHash(String txHash) {
        this.txHash = txHash;
    }

    /**
     * 返回归集订单状态，状态变化不影响用户钱包。
     */
    public PaymentOrderStatus getStatus() {
        return status;
    }

    /**
     * 设置归集订单状态，终态状态会记录处理时间。
     */
    public void setStatus(PaymentOrderStatus status) {
        this.status = status;
    }

    /**
     * 返回外部适配器状态，便于记录自动化处理阶段。
     */
    public String getAdapterStatus() {
        return adapterStatus;
    }

    /**
     * 设置外部适配器状态，不作为资金账务依据。
     */
    public void setAdapterStatus(String adapterStatus) {
        this.adapterStatus = adapterStatus;
    }

    /**
     * 返回备注，用于人工归集说明。
     */
    public String getRemark() {
        return remark;
    }

    /**
     * 设置备注，备注不参与资金计算。
     */
    public void setRemark(String remark) {
        this.remark = remark;
    }

    /**
     * 返回创建管理员 ID，归集订单必须可追溯到后台操作者。
     */
    public Long getCreatedBy() {
        return createdBy;
    }

    /**
     * 设置创建管理员 ID，后台创建时取当前管理员。
     */
    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    /**
     * 返回处理完成时间，终态状态写入。
     */
    public Instant getReviewedAt() {
        return reviewedAt;
    }

    /**
     * 设置处理完成时间，方便归集订单审计。
     */
    public void setReviewedAt(Instant reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    /**
     * 返回创建时间，归集订单列表按该时间倒序展示。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * 返回更新时间，后台可按它观察处理进度。
     */
    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
package com.taskmall.payment;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 支付订单框架，用于记录 USDT 自动回调和自动提现适配边界。
 */
@Entity
@Table(name = "payment_orders")
public class PaymentOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String orderNo;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long channelId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private PaymentOrderType orderType;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal amount;

    @Column(nullable = false, length = 16)
    private String currency = "USDT";

    @Column(nullable = false, length = 32)
    private String network;

    @Column(length = 192)
    private String address;

    @Column(length = 128)
    private String txHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private PaymentOrderStatus status = PaymentOrderStatus.PENDING;

    @Column(length = 64)
    private String adapterStatus;

    @Column(columnDefinition = "TEXT")
    private String callbackPayload;

    @Column(length = 500)
    private String remark;

    private Instant reviewedAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 创建支付订单时记录时间，订单只记录外部适配边界，不直接变更钱包。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 支付订单状态变化时刷新时间，方便后台追踪适配器处理进度。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 返回订单主键，用于后台列表定位。
     */
    public Long getId() {
        return id;
    }

    /**
     * 返回支付订单号，外部适配器可用它做请求幂等键。
     */
    public String getOrderNo() {
        return orderNo;
    }

    /**
     * 设置支付订单号，创建后不应变更。
     */
    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    /**
     * 返回用户 ID，支付订单必须能回溯到会员。
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置用户 ID，后台订单和用户侧订单共用该归属字段。
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 返回通道 ID，订单创建时固定通道来源。
     */
    public Long getChannelId() {
        return channelId;
    }

    /**
     * 设置通道 ID，便于回溯通道配置和网络。
     */
    public void setChannelId(Long channelId) {
        this.channelId = channelId;
    }

    /**
     * 返回订单类型，区分充值回调和提现出款。
     */
    public PaymentOrderType getOrderType() {
        return orderType;
    }

    /**
     * 设置订单类型，类型决定后续适配器处理方向。
     */
    public void setOrderType(PaymentOrderType orderType) {
        this.orderType = orderType;
    }

    /**
     * 返回订单金额，金额为正数。
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * 设置订单金额，服务层会先完成金额校验。
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * 返回订单币种，创建时从通道复制。
     */
    public String getCurrency() {
        return currency;
    }

    /**
     * 设置订单币种，保证订单快照不受后续通道修改影响。
     */
    public void setCurrency(String currency) {
        this.currency = currency;
    }

    /**
     * 返回订单网络，创建时从通道复制。
     */
    public String getNetwork() {
        return network;
    }

    /**
     * 设置订单网络，便于人工核对链上记录。
     */
    public void setNetwork(String network) {
        this.network = network;
    }

    /**
     * 返回收款或出款地址，按订单类型解释含义。
     */
    public String getAddress() {
        return address;
    }

    /**
     * 设置收款或出款地址，不包含任何私钥或敏感凭据。
     */
    public void setAddress(String address) {
        this.address = address;
    }

    /**
     * 返回链上交易哈希，人工或适配器处理完成后可写入。
     */
    public String getTxHash() {
        return txHash;
    }

    /**
     * 设置链上交易哈希，便于订单审计和对账。
     */
    public void setTxHash(String txHash) {
        this.txHash = txHash;
    }

    /**
     * 返回订单状态，状态变化不直接代表钱包已变动。
     */
    public PaymentOrderStatus getStatus() {
        return status;
    }

    /**
     * 设置订单状态，资金入账仍必须走现有钱包订单审核链路。
     */
    public void setStatus(PaymentOrderStatus status) {
        this.status = status;
    }

    /**
     * 返回外部适配器状态，方便记录第三方返回码或内部处理阶段。
     */
    public String getAdapterStatus() {
        return adapterStatus;
    }

    /**
     * 设置外部适配器状态，不作为钱包变动依据。
     */
    public void setAdapterStatus(String adapterStatus) {
        this.adapterStatus = adapterStatus;
    }

    /**
     * 返回回调原始载荷摘要，当前用于审计保存，不作为指令执行。
     */
    public String getCallbackPayload() {
        return callbackPayload;
    }

    /**
     * 设置回调原始载荷摘要，所有外部数据都视为不可信数据。
     */
    public void setCallbackPayload(String callbackPayload) {
        this.callbackPayload = callbackPayload;
    }

    /**
     * 返回备注，记录人工处理说明或适配器边界说明。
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
     * 返回审核或处理完成时间，用于后台审计。
     */
    public Instant getReviewedAt() {
        return reviewedAt;
    }

    /**
     * 设置审核或处理完成时间，终态状态变化时写入。
     */
    public void setReviewedAt(Instant reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    /**
     * 返回创建时间，支付订单列表按该时间倒序展示。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * 返回更新时间，后台可按它判断适配处理是否停滞。
     */
    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
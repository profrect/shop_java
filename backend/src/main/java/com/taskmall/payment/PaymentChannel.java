package com.taskmall.payment;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 支付通道配置，保存币种、网络、收款地址、归集地址和自动化开关边界。
 */
@Entity
@Table(name = "payment_channels")
public class PaymentChannel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String channelCode;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(nullable = false, length = 16)
    private String currency = "USDT";

    @Column(nullable = false, length = 32)
    private String network;

    @Column(length = 192)
    private String depositAddress;

    @Column(length = 192)
    private String collectionAddress;

    @Column(nullable = false)
    private Boolean withdrawEnabled = true;

    @Column(nullable = false)
    private Boolean rechargeEnabled = true;

    @Column(nullable = false)
    private Boolean autoCallbackEnabled = false;

    @Column(nullable = false)
    private Boolean autoWithdrawEnabled = false;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal minRechargeAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal minWithdrawAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal withdrawFee = BigDecimal.ZERO;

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
     * 创建通道时写入时间，通道配置属于运营资产，需要完整追踪创建时间。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 通道配置变更时刷新更新时间，便于后台判断最近一次运维调整。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 返回通道主键，支付订单和归集订单通过它绑定通道配置。
     */
    public Long getId() {
        return id;
    }

    /**
     * 返回通道编码，运营侧用于区分不同网络和适配器边界。
     */
    public String getChannelCode() {
        return channelCode;
    }

    /**
     * 设置通道编码，编码全局唯一，避免订单回溯时混淆通道来源。
     */
    public void setChannelCode(String channelCode) {
        this.channelCode = channelCode;
    }

    /**
     * 返回通道名称，用于前后台展示。
     */
    public String getName() {
        return name;
    }

    /**
     * 设置通道名称，方便运营识别通道用途。
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 返回通道币种，当前默认 USDT，后续可扩展多币种。
     */
    public String getCurrency() {
        return currency;
    }

    /**
     * 设置通道币种，订单创建时会复制该币种快照。
     */
    public void setCurrency(String currency) {
        this.currency = currency;
    }

    /**
     * 返回通道网络，例如 TRC20 或 ERC20。
     */
    public String getNetwork() {
        return network;
    }

    /**
     * 设置通道网络，前台充值和提现会按网络展示。
     */
    public void setNetwork(String network) {
        this.network = network;
    }

    /**
     * 返回充值收款地址，当前作为展示和人工核对使用。
     */
    public String getDepositAddress() {
        return depositAddress;
    }

    /**
     * 设置充值收款地址，不在代码中写死真实外部凭据。
     */
    public void setDepositAddress(String depositAddress) {
        this.depositAddress = depositAddress;
    }

    /**
     * 返回归集目标地址，归集订单会复制该地址作为默认目标。
     */
    public String getCollectionAddress() {
        return collectionAddress;
    }

    /**
     * 设置归集目标地址，真实链上归集由后续适配器执行。
     */
    public void setCollectionAddress(String collectionAddress) {
        this.collectionAddress = collectionAddress;
    }

    /**
     * 返回提现是否启用，前台提现通道列表和后台下单都会检查它。
     */
    public Boolean getWithdrawEnabled() {
        return withdrawEnabled;
    }

    /**
     * 设置提现启停，关闭后不允许新建提现支付订单。
     */
    public void setWithdrawEnabled(Boolean withdrawEnabled) {
        this.withdrawEnabled = withdrawEnabled;
    }

    /**
     * 返回充值是否启用，前台充值通道列表会按该字段过滤。
     */
    public Boolean getRechargeEnabled() {
        return rechargeEnabled;
    }

    /**
     * 设置充值启停，关闭后不允许用户选择该通道提交充值订单。
     */
    public void setRechargeEnabled(Boolean rechargeEnabled) {
        this.rechargeEnabled = rechargeEnabled;
    }

    /**
     * 返回自动回调开关，当前只作为适配边界，不主动调用第三方。
     */
    public Boolean getAutoCallbackEnabled() {
        return autoCallbackEnabled;
    }

    /**
     * 设置自动回调开关，真实回调接入后才会读取该策略执行。
     */
    public void setAutoCallbackEnabled(Boolean autoCallbackEnabled) {
        this.autoCallbackEnabled = autoCallbackEnabled;
    }

    /**
     * 返回自动提现开关，当前只作为适配边界，不发起真实链上转账。
     */
    public Boolean getAutoWithdrawEnabled() {
        return autoWithdrawEnabled;
    }

    /**
     * 设置自动提现开关，真实出款适配器接入后才会读取该策略执行。
     */
    public void setAutoWithdrawEnabled(Boolean autoWithdrawEnabled) {
        this.autoWithdrawEnabled = autoWithdrawEnabled;
    }

    /**
     * 返回最低充值金额，前台提示和后端创建订单会使用同一规则。
     */
    public BigDecimal getMinRechargeAmount() {
        return minRechargeAmount;
    }

    /**
     * 设置最低充值金额，配置值不能为负数。
     */
    public void setMinRechargeAmount(BigDecimal minRechargeAmount) {
        this.minRechargeAmount = minRechargeAmount;
    }

    /**
     * 返回最低提现金额，提现支付订单创建时用于准入校验。
     */
    public BigDecimal getMinWithdrawAmount() {
        return minWithdrawAmount;
    }

    /**
     * 设置最低提现金额，配置值不能为负数。
     */
    public void setMinWithdrawAmount(BigDecimal minWithdrawAmount) {
        this.minWithdrawAmount = minWithdrawAmount;
    }

    /**
     * 返回提现手续费，当前仅进入支付订单展示，不直接从钱包额外扣除。
     */
    public BigDecimal getWithdrawFee() {
        return withdrawFee;
    }

    /**
     * 设置提现手续费，后续若接入实际扣费必须另走钱包流水。
     */
    public void setWithdrawFee(BigDecimal withdrawFee) {
        this.withdrawFee = withdrawFee;
    }

    /**
     * 返回排序值，前台通道列表按该值排序。
     */
    public Integer getSortOrder() {
        return sortOrder;
    }

    /**
     * 设置排序值，值越小展示越靠前。
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 返回通道总启停状态，关闭后不对前台开放。
     */
    public Boolean getEnabled() {
        return enabled;
    }

    /**
     * 设置通道总启停状态，历史订单保留原通道快照。
     */
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 返回运营备注，用于说明通道限制或接入状态。
     */
    public String getRemark() {
        return remark;
    }

    /**
     * 设置运营备注，不参与资金计算。
     */
    public void setRemark(String remark) {
        this.remark = remark;
    }

    /**
     * 返回创建时间，后台列表按它追踪通道来源。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * 返回更新时间，后台列表按它判断通道最近维护时间。
     */
    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
package com.taskmall.wallet;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "wallet_ledgers")
public class WalletLedger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long walletId;

    @Column(nullable = false, length = 64)
    private String bizType;

    @Column(nullable = false, length = 96)
    private String bizNo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private WalletLedgerDirection direction;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal amount;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal balanceAfter;

    @Column(length = 255)
    private String remark;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * 创建账变时记录发生时间，资金审计以账变落库时间作为追踪依据。
     */
    @PrePersist
    void prePersist() {
        createdAt = Instant.now();
    }

    /**
     * 返回账变主键，用于后台列表和排查定位。
     */
    public Long getId() {
        return id;
    }

    /**
     * 返回账变归属用户，账变必须能回溯到具体会员。
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置账变归属用户，必须与钱包归属用户一致。
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 返回账变所属钱包 ID，便于多钱包扩展时定位资金账户。
     */
    public Long getWalletId() {
        return walletId;
    }

    /**
     * 设置账变所属钱包 ID，本次余额快照来自同一钱包。
     */
    public void setWalletId(Long walletId) {
        this.walletId = walletId;
    }

    /**
     * 返回业务类型，用于区分充值、提现、任务收益和 VIP 扣款等资金来源。
     */
    public String getBizType() {
        return bizType;
    }

    /**
     * 设置业务类型，配合业务单号形成幂等键，防止同一业务重复入账。
     */
    public void setBizType(String bizType) {
        this.bizType = bizType;
    }

    /**
     * 返回业务单号，资金审计可通过它反查原始订单或任务记录。
     */
    public String getBizNo() {
        return bizNo;
    }

    /**
     * 设置业务单号，必须在同一业务类型下保持唯一。
     */
    public void setBizNo(String bizNo) {
        this.bizNo = bizNo;
    }

    /**
     * 返回账变方向，前台用它区分收入、支出、冻结和解冻。
     */
    public WalletLedgerDirection getDirection() {
        return direction;
    }

    /**
     * 设置账变方向，方向必须与实际余额变化一致，避免审计口径混乱。
     */
    public void setDirection(WalletLedgerDirection direction) {
        this.direction = direction;
    }

    /**
     * 返回本次变动金额，金额为正数，方向由 direction 表达。
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * 设置本次变动金额，调用方需先校验金额大于零。
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * 返回变动后的可用余额快照，用于用户对账和后台审计。
     */
    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    /**
     * 设置变动后的可用余额快照，必须在钱包余额更新后写入。
     */
    public void setBalanceAfter(BigDecimal balanceAfter) {
        this.balanceAfter = balanceAfter;
    }

    /**
     * 返回账变备注，展示资金来源或审核说明。
     */
    public String getRemark() {
        return remark;
    }

    /**
     * 设置账变备注，避免前台只看到业务编号无法理解资金变化原因。
     */
    public void setRemark(String remark) {
        this.remark = remark;
    }

    /**
     * 返回账变创建时间，流水列表按该时间倒序展示。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }
}
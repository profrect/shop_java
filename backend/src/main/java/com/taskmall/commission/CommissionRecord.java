package com.taskmall.commission;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "commission_records")
public class CommissionRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long sourceUserId;

    @Column(nullable = false, unique = true, length = 96)
    private String sourceBizNo;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal baseAmount;

    @Column(nullable = false, precision = 10, scale = 6)
    private BigDecimal rate;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private CommissionRecordStatus status = CommissionRecordStatus.SETTLED;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * 返佣记录创建时写入结算时间，资金入账和记录落库在同一事务内完成。
     */
    @PrePersist
    void prePersist() {
        createdAt = Instant.now();
    }

    /**
     * 返回返佣记录主键，用于前台流水列表定位。
     */
    public Long getId() {
        return id;
    }

    /**
     * 返回获得返佣的上级用户 ID。
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置获得返佣的上级用户 ID，资金入账会进入该用户钱包。
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 返回产生收益的下级用户 ID，前台团队返佣记录用它说明来源。
     */
    public Long getSourceUserId() {
        return sourceUserId;
    }

    /**
     * 设置产生收益的下级用户 ID，后续代理报表可按来源用户聚合。
     */
    public void setSourceUserId(Long sourceUserId) {
        this.sourceUserId = sourceUserId;
    }

    /**
     * 返回返佣来源业务号，当前对应下级任务记录号。
     */
    public String getSourceBizNo() {
        return sourceBizNo;
    }

    /**
     * 设置返佣来源业务号，并作为幂等键防止同一任务收益重复返佣。
     */
    public void setSourceBizNo(String sourceBizNo) {
        this.sourceBizNo = sourceBizNo;
    }

    /**
     * 返回下级本次任务收益金额，返佣金额按它乘以费率计算。
     */
    public BigDecimal getBaseAmount() {
        return baseAmount;
    }

    /**
     * 设置下级本次任务收益金额，作为返佣计算基数。
     */
    public void setBaseAmount(BigDecimal baseAmount) {
        this.baseAmount = baseAmount;
    }

    /**
     * 返回结算时采用的返佣比例，避免后续 VIP 配置变更影响历史记录。
     */
    public BigDecimal getRate() {
        return rate;
    }

    /**
     * 设置结算时采用的返佣比例，必须来自上级当前 VIP 配置。
     */
    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }

    /**
     * 返回本次返佣到账金额。
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * 设置本次返佣到账金额，金额必须大于零才会入账。
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * 返回返佣状态，当前基础版采用创建即结算。
     */
    public CommissionRecordStatus getStatus() {
        return status;
    }

    /**
     * 设置返佣状态，后续可扩展待审核或撤销状态。
     */
    public void setStatus(CommissionRecordStatus status) {
        this.status = status;
    }

    /**
     * 返回返佣记录创建时间，前台按时间展示返佣历史。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }
}
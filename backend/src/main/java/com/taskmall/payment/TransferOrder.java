package com.taskmall.payment;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 站内转账订单，记录同平台用户之间的 USDT 余额划转结果。
 */
@Entity
@Table(name = "transfer_orders")
public class TransferOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String orderNo;

    @Column(nullable = false)
    private Long fromUserId;

    @Column(nullable = false)
    private Long toUserId;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal amount;

    @Column(nullable = false, length = 16)
    private String currency = "USDT";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private TransferOrderStatus status = TransferOrderStatus.COMPLETED;

    @Column(length = 255)
    private String remark;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 创建转账订单时写入时间。转账和两侧钱包流水在同一事务中完成。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 更新订单时刷新时间，保留后续扩展审核状态的审计能力。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 返回订单主键，用于列表展示和审计定位。
     */
    public Long getId() {
        return id;
    }

    /**
     * 返回转账订单号，两侧钱包流水使用该订单号派生幂等键。
     */
    public String getOrderNo() {
        return orderNo;
    }

    /**
     * 设置转账订单号，创建后不应再变更。
     */
    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    /**
     * 返回转出用户 ID，钱包扣减发生在该用户钱包。
     */
    public Long getFromUserId() {
        return fromUserId;
    }

    /**
     * 设置转出用户 ID，必须是当前登录用户或后续明确授权的后台动作。
     */
    public void setFromUserId(Long fromUserId) {
        this.fromUserId = fromUserId;
    }

    /**
     * 返回转入用户 ID，钱包增加发生在该用户钱包。
     */
    public Long getToUserId() {
        return toUserId;
    }

    /**
     * 设置转入用户 ID，创建前需要确认用户存在且不能等于转出用户。
     */
    public void setToUserId(Long toUserId) {
        this.toUserId = toUserId;
    }

    /**
     * 返回转账金额，金额为正数。
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * 设置转账金额，服务层会先完成金额校验。
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * 返回转账币种，当前固定 USDT。
     */
    public String getCurrency() {
        return currency;
    }

    /**
     * 返回转账状态，当前创建即完成。
     */
    public TransferOrderStatus getStatus() {
        return status;
    }

    /**
     * 设置转账状态，后续风控审核扩展时可从待审进入完成。
     */
    public void setStatus(TransferOrderStatus status) {
        this.status = status;
    }

    /**
     * 返回用户备注，用于双方对账识别转账原因。
     */
    public String getRemark() {
        return remark;
    }

    /**
     * 设置用户备注，备注不参与资金计算。
     */
    public void setRemark(String remark) {
        this.remark = remark;
    }

    /**
     * 返回创建时间，前后台转账记录按该时间排序。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * 返回更新时间，保留后续状态流转审计能力。
     */
    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
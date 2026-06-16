package com.taskmall.wallet;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "user_wallets")
public class UserWallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long userId;

    @Column(nullable = false, length = 16)
    private String currency = "USDT";

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal availableBalance = BigDecimal.ZERO;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal frozenBalance = BigDecimal.ZERO;

    /**
     * 乐观锁版本号，配合显式钱包行锁作为资金并发保护的最后防线。
     */
    @Version
    private Long version;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 钱包创建时初始化时间，注册用户创建钱包和后续补建钱包都走同一套规则。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 任意余额变动都会刷新更新时间，便于后台核对最近资金变化。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 返回钱包主键，账变流水会用它固定本次资金账户。
     */
    public Long getId() {
        return id;
    }

    /**
     * 返回钱包归属用户 ID，资金操作必须以用户维度定位钱包。
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置钱包归属用户，注册初始化后不应再变更。
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 返回钱包币种，当前 MVP 固定使用 USDT，后续可扩展多币种钱包。
     */
    public String getCurrency() {
        return currency;
    }

    /**
     * 返回可用余额，充值通过、任务收益会增加它，提现冻结和 VIP 购买会减少它。
     */
    public BigDecimal getAvailableBalance() {
        return availableBalance;
    }

    /**
     * 设置可用余额。调用方必须在事务和钱包行锁内完成金额校验后再写入。
     */
    public void setAvailableBalance(BigDecimal availableBalance) {
        this.availableBalance = availableBalance;
    }

    /**
     * 返回冻结余额，提现待审核资金会先进入冻结区，避免重复提现。
     */
    public BigDecimal getFrozenBalance() {
        return frozenBalance;
    }

    /**
     * 设置冻结余额。审核通过扣减冻结，审核驳回再解冻回可用余额。
     */
    public void setFrozenBalance(BigDecimal frozenBalance) {
        this.frozenBalance = frozenBalance;
    }
}
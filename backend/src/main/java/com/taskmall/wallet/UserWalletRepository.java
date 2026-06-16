package com.taskmall.wallet;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface UserWalletRepository extends JpaRepository<UserWallet, Long> {

    /**
     * 汇总全部用户可用余额，后台报表用它观察平台当前未消耗资金规模。
     */
    @Query("select coalesce(sum(wallet.availableBalance), 0) from UserWallet wallet")
    BigDecimal sumAvailableBalance();

    /**
     * 汇总全部用户冻结余额，提现待审资金和其他冻结场景会进入该口径。
     */
    @Query("select coalesce(sum(wallet.frozenBalance), 0) from UserWallet wallet")
    BigDecimal sumFrozenBalance();

    /**
     * 按用户读取钱包概览，适用于只读展示余额的场景。
     */
    Optional<UserWallet> findByUserId(Long userId);

    /**
     * 批量读取会员钱包，后台会员列表用它一次性合并余额，避免逐个用户查询。
     */
    List<UserWallet> findByUserIdIn(List<Long> userIds);

    /**
     * 以写锁读取用户钱包。充值审核、提现冻结/解冻、任务收益和 VIP 扣款都必须先锁钱包再改余额。
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<UserWallet> findWithLockByUserId(Long userId);
}
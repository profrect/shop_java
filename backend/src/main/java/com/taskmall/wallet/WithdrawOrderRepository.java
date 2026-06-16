package com.taskmall.wallet;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface WithdrawOrderRepository extends JpaRepository<WithdrawOrder, Long> {

    /**
     * 按订单状态统计提现金额，报表把已通过提现视为实际出款。
     */
    @Query("select coalesce(sum(withdrawOrder.amount), 0) from WithdrawOrder withdrawOrder where withdrawOrder.status = :status")
    BigDecimal sumAmountByStatus(WalletOrderStatus status);

    /**
     * 按订单状态统计提现笔数，待审数量直接反映后台审核压力。
     */
    long countByStatus(WalletOrderStatus status);

    /**
     * 审核提现订单时使用行锁，防止同一冻结金额被重复扣减或重复解冻。
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select withdrawOrder from WithdrawOrder withdrawOrder where withdrawOrder.id = :id")
    Optional<WithdrawOrder> findLockedById(Long id);

    /**
     * 按用户倒序查询提现订单，供前台展示最新记录。
     */
    List<WithdrawOrder> findByUserIdOrderByIdDesc(Long userId);

    /**
     * 倒序查询全部提现订单，供后台审核列表使用。
     */
    List<WithdrawOrder> findAllByOrderByIdDesc();
}
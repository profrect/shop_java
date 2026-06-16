package com.taskmall.wallet;

import com.taskmall.ranking.RealRankingRow;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface RechargeOrderRepository extends JpaRepository<RechargeOrder, Long> {

    /**
     * 按订单状态统计充值金额，报表只把已审核通过的充值计入实收。
     */
    @Query("select coalesce(sum(rechargeOrder.amount), 0) from RechargeOrder rechargeOrder where rechargeOrder.status = :status")
    BigDecimal sumAmountByStatus(WalletOrderStatus status);

    /**
     * 按订单状态统计充值笔数，后台用它区分待审、通过和驳回规模。
     */
    long countByStatus(WalletOrderStatus status);

    /**
     * 审核充值订单时使用行锁，防止同一订单被重复审核导致重复入账。
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select rechargeOrder from RechargeOrder rechargeOrder where rechargeOrder.id = :id")
    Optional<RechargeOrder> findLockedById(Long id);

    /**
     * 按用户倒序查询充值订单，供前台展示最新记录。
     */
    List<RechargeOrder> findByUserIdOrderByIdDesc(Long userId);

    /**
     * 倒序查询全部充值订单，供后台审核列表使用。
     */
    List<RechargeOrder> findAllByOrderByIdDesc();

    /**
     * 聚合真实充值榜，只统计审核通过订单，运营展示数据不会进入该真实口径。
     */
    @Query("""
            select new com.taskmall.ranking.RealRankingRow(rechargeOrder.userId, appUser.account, coalesce(sum(rechargeOrder.amount), 0))
            from RechargeOrder rechargeOrder
            join User appUser on appUser.id = rechargeOrder.userId
            where rechargeOrder.status = com.taskmall.wallet.WalletOrderStatus.APPROVED
            group by rechargeOrder.userId, appUser.account
            order by coalesce(sum(rechargeOrder.amount), 0) desc, rechargeOrder.userId desc
            """)
    List<RealRankingRow> aggregateApprovedRechargeRanking();
}
package com.taskmall.wallet;

import com.taskmall.ranking.RealRankingRow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * 钱包账变仓储，提供流水查询和业务幂等检查。
 */
public interface WalletLedgerRepository extends JpaRepository<WalletLedger, Long> {

    /**
     * 按用户倒序查询账变流水，前台用于核对每一次余额变化。
     */
    List<WalletLedger> findByUserIdOrderByIdDesc(Long userId);

    /**
     * 查询用户最近账变流水，会员运营详情页只读展示近期资金证据。
     */
    List<WalletLedger> findTop50ByUserIdOrderByIdDesc(Long userId);

    /**
     * 判断业务流水是否已存在，防止任务收益或 VIP 扣款重复入账。
     */
    boolean existsByBizTypeAndBizNo(String bizType, String bizNo);

    /**
     * 聚合真实综合收益榜，只统计收入方向钱包流水，运营展示数据不会进入该真实口径。
     */
    @Query("""
            select new com.taskmall.ranking.RealRankingRow(walletLedger.userId, appUser.account, coalesce(sum(walletLedger.amount), 0))
            from WalletLedger walletLedger
            join User appUser on appUser.id = walletLedger.userId
            where walletLedger.direction = com.taskmall.wallet.WalletLedgerDirection.IN
            group by walletLedger.userId, appUser.account
            order by coalesce(sum(walletLedger.amount), 0) desc, walletLedger.userId desc
            """)
    List<RealRankingRow> aggregateIncomeRanking();
}
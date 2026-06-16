package com.taskmall.lottery;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * 抽奖奖品仓储，负责奖品配置、启用奖品池和库存锁定读取。
 */
public interface LotteryPrizeRepository extends JpaRepository<LotteryPrize, Long> {

    /**
     * 后台查询全部奖品配置，按最新配置倒序展示。
     */
    List<LotteryPrize> findAllByOrderByIdDesc();

    /**
     * 查询启用奖品池，用户抽奖只会从启用奖品中命中。
     */
    List<LotteryPrize> findByEnabledTrueOrderByIdAsc();

    /**
     * 以写锁读取启用奖品池，权重随机和库存扣减必须在同一奖池快照下完成。
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select prize from LotteryPrize prize where prize.enabled = true order by prize.id asc")
    List<LotteryPrize> findLockedByEnabledTrueOrderByIdAsc();

    /**
     * 抽奖命中奖品后锁定奖品行，用于串行化库存扣减。
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select prize from LotteryPrize prize where prize.id = :id")
    Optional<LotteryPrize> findLockedById(Long id);
}
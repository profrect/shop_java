package com.taskmall.lottery;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

/**
 * 指定中奖仓储，负责后台指定记录查询和用户抽奖时锁定下一条未使用指定奖品。
 */
public interface LotteryDesignatedPrizeRepository extends JpaRepository<LotteryDesignatedPrize, Long> {

    /**
     * 后台查询全部指定中奖记录，按最新创建倒序展示。
     */
    List<LotteryDesignatedPrize> findAllByOrderByIdDesc();

    /**
     * 用户抽奖时锁定最早一条未使用指定中奖，确保指定记录只能消费一次。
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<LotteryDesignatedPrize> findFirstByUserIdAndUsedFalseOrderByIdAsc(Long userId);
}
package com.taskmall.lottery;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

/**
 * 抽奖记录仓储，负责用户抽奖次数统计和前后台抽奖记录查询。
 */
public interface LotteryRecordRepository extends JpaRepository<LotteryRecord, Long> {

    /**
     * 查询用户抽奖记录，前台按最新记录倒序展示。
     */
    List<LotteryRecord> findByUserIdOrderByIdDesc(Long userId);

    /**
     * 查询用户最近抽奖记录，前台状态页只展示近期结果，避免一次返回全部历史。
     */
    List<LotteryRecord> findTop30ByUserIdOrderByIdDesc(Long userId);

    /**
     * 后台查询全部抽奖记录，用于核对中奖和发放情况。
     */
    List<LotteryRecord> findAllByOrderByIdDesc();

    /**
     * 统计用户当天抽奖次数，用于执行每日抽奖上限。
     */
    long countByUserIdAndCreatedAtGreaterThanEqual(Long userId, Instant startedAt);
}
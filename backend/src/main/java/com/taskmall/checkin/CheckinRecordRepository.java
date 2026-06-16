package com.taskmall.checkin;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 签到记录仓储，负责每日幂等检查、用户记录和后台全量记录查询。
 */
public interface CheckinRecordRepository extends JpaRepository<CheckinRecord, Long> {

    /**
     * 判断用户某天是否已签到，签到接口用它拦截重复领奖。
     */
    boolean existsByUserIdAndCheckinDate(Long userId, LocalDate checkinDate);

    /**
     * 查询用户某天签到记录，前台状态接口用它返回今日记录。
     */
    Optional<CheckinRecord> findByUserIdAndCheckinDate(Long userId, LocalDate checkinDate);

    /**
     * 查询用户最近签到记录，前台展示签到历史时按最新倒序展示。
     */
    List<CheckinRecord> findTop30ByUserIdOrderByIdDesc(Long userId);

    /**
     * 查询全部签到记录，后台用于查看用户签到和奖励发放情况。
     */
    List<CheckinRecord> findAllByOrderByIdDesc();
}
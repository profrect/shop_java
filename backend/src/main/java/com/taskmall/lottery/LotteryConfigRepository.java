package com.taskmall.lottery;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

/**
 * 抽奖配置仓储，负责读取和锁定唯一抽奖全局配置。
 */
public interface LotteryConfigRepository extends JpaRepository<LotteryConfig, Long> {

    /**
     * 后台保存配置时按固定顺序锁定配置行，避免并发覆盖。
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<LotteryConfig> findAllByOrderByIdAsc();

    /**
     * 读取当前抽奖配置，前台状态和抽奖接口共用同一配置口径。
     */
    Optional<LotteryConfig> findFirstByOrderByIdAsc();
}
package com.taskmall.checkin;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

/**
 * 签到配置仓储，负责读取和锁定唯一签到配置。
 */
public interface CheckinConfigRepository extends JpaRepository<CheckinConfig, Long> {

    /**
     * 以写锁读取签到配置，后台调整配置时避免并发覆盖。
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<CheckinConfig> findAllByOrderByIdAsc();

    /**
     * 读取首个签到配置，前台查询状态和签到时使用当前配置口径。
     */
    Optional<CheckinConfig> findFirstByOrderByIdAsc();
}
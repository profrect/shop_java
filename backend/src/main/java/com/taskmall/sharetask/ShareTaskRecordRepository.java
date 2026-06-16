package com.taskmall.sharetask;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * 分享任务记录仓储，承载领取判重、提交审核状态流转和后台记录查询。
 */
public interface ShareTaskRecordRepository extends JpaRepository<ShareTaskRecord, Long> {

    /**
     * 查询用户分享任务记录，前台用于展示领取、提交和审核结果。
     */
    List<ShareTaskRecord> findByUserIdOrderByIdDesc(Long userId);

    /**
     * 后台查询全部分享任务记录，审核页按最新记录倒序展示。
     */
    List<ShareTaskRecord> findAllByOrderByIdDesc();

    /**
     * 判断用户是否已经领取过某个分享任务，避免重复领取后重复审核发奖。
     */
    boolean existsByUserIdAndShareTaskId(Long userId, Long shareTaskId);

    /**
     * 统计某个分享任务当天领取数量，用于执行任务级每日发放上限。
     */
    long countByShareTaskIdAndCreatedAtGreaterThanEqual(Long shareTaskId, Instant startedAt);

    /**
     * 提交或审核分享任务时锁定记录，保证状态只能按领取到提交到审核结果推进。
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select record from ShareTaskRecord record where record.id = :id")
    Optional<ShareTaskRecord> findLockedById(Long id);
}
package com.taskmall.taskcenter;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * 任务中心记录仓储，负责领取判重、审核状态流转和计划进度统计。
 */
public interface TaskCenterRecordRepository extends JpaRepository<TaskCenterRecord, Long> {

    /**
     * 查询用户任务中心记录，前台展示领取、提交和审核状态。
     */
    List<TaskCenterRecord> findByUserIdOrderByIdDesc(Long userId);

    /**
     * 后台查询全部任务中心记录，审核页按最新记录倒序展示。
     */
    List<TaskCenterRecord> findAllByOrderByIdDesc();

    /**
     * 判断用户是否已领取某个任务，避免同一任务重复生成奖励记录。
     */
    boolean existsByUserIdAndTaskItemId(Long userId, Long taskItemId);

    /**
     * 统计任务当天领取数量，用于执行任务级每日领取上限。
     */
    long countByTaskItemIdAndCreatedAtGreaterThanEqual(Long taskItemId, Instant startedAt);

    /**
     * 统计计划内已通过任务数量，用于推进计划完成进度。
     */
    long countByPlanRecordIdAndStatus(Long planRecordId, TaskCenterRecordStatus status);

    /**
     * 以写锁读取任务记录，保证提交、审核和入账状态只能串行推进。
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select record from TaskCenterRecord record where record.id = :id")
    Optional<TaskCenterRecord> findLockedById(Long id);
}
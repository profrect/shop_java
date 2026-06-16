package com.taskmall.taskcenter;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * 用户任务计划记录仓储，负责计划分配判重、进度更新和后台记录查询。
 */
public interface TaskPlanRecordRepository extends JpaRepository<TaskPlanRecord, Long> {

    /**
     * 查询用户计划记录，前台展示当前参与计划和完成进度。
     */
    List<TaskPlanRecord> findByUserIdOrderByIdDesc(Long userId);

    /**
     * 后台查询全部计划记录，便于审计人工分配和自动拉入结果。
     */
    List<TaskPlanRecord> findAllByOrderByIdDesc();

    /**
     * 判断用户是否已被拉入某计划，避免重复生成计划记录和任务记录。
     */
    boolean existsByUserIdAndPlanId(Long userId, Long planId);

    /**
     * 统计计划当前参与人数，用于执行计划名额上限。
     */
    long countByPlanId(Long planId);

    /**
     * 以写锁读取计划记录，审核通过计划内任务时串行推进计划进度。
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select record from TaskPlanRecord record where record.id = :id")
    Optional<TaskPlanRecord> findLockedById(Long id);
}
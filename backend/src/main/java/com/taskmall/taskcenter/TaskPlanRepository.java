package com.taskmall.taskcenter;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * 任务计划仓储，负责后台计划配置、自动拉入计划筛选和计划行锁读取。
 */
public interface TaskPlanRepository extends JpaRepository<TaskPlan, Long> {

    /**
     * 后台按排序和最新 ID 查询全部计划，包含停用计划便于恢复。
     */
    List<TaskPlan> findAllByOrderBySortOrderAscIdDesc();

    /**
     * 前台只展示启用计划，自动拉入状态会在响应中体现。
     */
    List<TaskPlan> findByStatusOrderBySortOrderAscIdDesc(TaskPlanStatus status);

    /**
     * 查询开启自动拉入且启用的计划，用户进入任务中心时可触发最小自动分配。
     */
    List<TaskPlan> findByAutoAssignEnabledTrueAndStatusOrderBySortOrderAscIdDesc(TaskPlanStatus status);

    /**
     * 以写锁读取计划配置，人工分配和自动拉入都用它保护名额上限。
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select plan from TaskPlan plan where plan.id = :id")
    Optional<TaskPlan> findLockedById(Long id);
}
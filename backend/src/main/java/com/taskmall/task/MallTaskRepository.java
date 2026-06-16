package com.taskmall.task;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * 任务配置仓储，负责前台可见任务和后台配置列表的数据读取。
 */
public interface MallTaskRepository extends JpaRepository<MallTask, Long> {

    /**
     * 按创建顺序倒序查询全部任务，后台配置页用它展示最新配置。
     */
    List<MallTask> findAllByOrderByIdDesc();

    /**
     * 按任务上下架状态统计任务数量，后台报表用它展示任务供给规模。
     */
    long countByStatus(TaskStatus status);

    /**
     * 查询已启用任务，前台任务大厅只展示可领取的任务。
     */
    List<MallTask> findByStatusOrderByIdDesc(TaskStatus status);

    /**
     * 领取任务时锁定任务配置，确保读取到的奖励和等级门槛在本次领取中稳定。
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select task from MallTask task where task.id = :id")
    Optional<MallTask> findLockedById(Long id);
}
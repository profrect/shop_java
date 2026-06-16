package com.taskmall.sharetask;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * 分享任务配置仓储，负责前台可见任务、后台配置列表和领取时任务行锁读取。
 */
public interface ShareTaskRepository extends JpaRepository<ShareTask, Long> {

    /**
     * 查询全部分享任务配置，后台配置页按最新创建倒序展示。
     */
    List<ShareTask> findAllByOrderByIdDesc();

    /**
     * 查询已启用分享任务，前台只展示可领取的分享任务。
     */
    List<ShareTask> findByStatusOrderByIdDesc(ShareTaskStatus status);

    /**
     * 领取或后台更新分享任务时锁定配置行，保证奖励和状态在当前事务内稳定。
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select shareTask from ShareTask shareTask where shareTask.id = :id")
    Optional<ShareTask> findLockedById(Long id);
}
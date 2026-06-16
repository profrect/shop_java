package com.taskmall.taskcenter;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * 任务中心配置仓储，承载任务展示、后台维护和领取时行锁读取。
 */
public interface TaskCenterItemRepository extends JpaRepository<TaskCenterItem, Long> {

    /**
     * 后台按排序和最新 ID 查询全部任务，包含停用任务便于恢复。
     */
    List<TaskCenterItem> findAllByOrderBySortOrderAscIdDesc();

    /**
     * 前台只展示启用任务，排序值越小越靠前。
     */
    List<TaskCenterItem> findByStatusOrderBySortOrderAscIdDesc(TaskCenterItemStatus status);

    /**
     * 查询指定商品下的任务，后台商品详情后续扩展可复用该入口。
     */
    List<TaskCenterItem> findByProductId(Long productId);

    /**
     * 领取或更新任务时锁定任务配置，保证奖励、门槛和库存读取稳定。
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select item from TaskCenterItem item where item.id = :id")
    Optional<TaskCenterItem> findLockedById(Long id);
}
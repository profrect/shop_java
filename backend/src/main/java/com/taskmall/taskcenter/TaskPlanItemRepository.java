package com.taskmall.taskcenter;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 任务计划明细仓储，负责维护计划与任务中心任务的组合关系。
 */
public interface TaskPlanItemRepository extends JpaRepository<TaskPlanItem, Long> {

    /**
     * 按计划内排序查询任务明细，自动拉入时按这个顺序生成用户任务记录。
     */
    List<TaskPlanItem> findByPlanIdOrderBySortOrderAscIdAsc(Long planId);

    /**
     * 删除计划旧明细，后台更新计划时整体替换任务组合，避免旧任务残留。
     */
    void deleteByPlanId(Long planId);
}
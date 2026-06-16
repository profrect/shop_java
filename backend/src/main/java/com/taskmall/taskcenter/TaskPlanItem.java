package com.taskmall.taskcenter;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * 任务计划明细实体，记录计划内任务顺序，自动拉入时按该顺序生成用户任务记录。
 */
@Entity
@Table(name = "task_plan_items")
public class TaskPlanItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long planId;

    @Column(nullable = false)
    private Long taskItemId;

    @Column(nullable = false)
    private Integer sortOrder = 0;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * 首次保存计划明细时写入创建时间，便于审计计划任务组合来源。
     */
    @PrePersist
    void prePersist() {
        createdAt = Instant.now();
    }

    /**
     * 获取计划明细主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取计划 ID。
     */
    public Long getPlanId() {
        return planId;
    }

    /**
     * 设置计划 ID。
     */
    public void setPlanId(Long planId) {
        this.planId = planId;
    }

    /**
     * 获取任务中心任务 ID。
     */
    public Long getTaskItemId() {
        return taskItemId;
    }

    /**
     * 设置任务中心任务 ID。
     */
    public void setTaskItemId(Long taskItemId) {
        this.taskItemId = taskItemId;
    }

    /**
     * 获取计划内任务排序值。
     */
    public Integer getSortOrder() {
        return sortOrder;
    }

    /**
     * 设置计划内任务排序值，自动拉入后按该值生成任务顺序。
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 获取创建时间。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }
}
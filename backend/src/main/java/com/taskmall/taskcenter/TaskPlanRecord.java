package com.taskmall.taskcenter;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * 用户任务计划记录实体，保存用户被计划拉入后的进度和来源。
 */
@Entity
@Table(name = "task_plan_records")
public class TaskPlanRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long planId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private TaskPlanRecordStatus status = TaskPlanRecordStatus.ACTIVE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private TaskPlanRecordSource source = TaskPlanRecordSource.MANUAL;

    @Column(nullable = false)
    private Integer currentStep = 0;

    @Column(nullable = false)
    private Integer totalSteps = 0;

    @Column(nullable = false)
    private Instant assignedAt;

    private Instant completedAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 首次保存计划记录时写入分配时间和创建时间，计划拉入只生成记录，不直接触发资金变动。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        assignedAt = assignedAt == null ? now : assignedAt;
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 计划进度或状态变更时刷新更新时间，方便后台查看最近推进情况。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 获取计划记录主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取用户 ID。
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置用户 ID。
     */
    public void setUserId(Long userId) {
        this.userId = userId;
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
     * 获取计划记录状态。
     */
    public TaskPlanRecordStatus getStatus() {
        return status;
    }

    /**
     * 设置计划记录状态，只有计划内任务全部通过后才进入 COMPLETED。
     */
    public void setStatus(TaskPlanRecordStatus status) {
        this.status = status;
    }

    /**
     * 获取计划拉入来源。
     */
    public TaskPlanRecordSource getSource() {
        return source;
    }

    /**
     * 设置计划拉入来源，区分后台人工分配和系统自动拉入。
     */
    public void setSource(TaskPlanRecordSource source) {
        this.source = source;
    }

    /**
     * 获取当前完成步数。
     */
    public Integer getCurrentStep() {
        return currentStep;
    }

    /**
     * 设置当前完成步数，审核通过计划内任务后推进该值。
     */
    public void setCurrentStep(Integer currentStep) {
        this.currentStep = currentStep;
    }

    /**
     * 获取计划总步数。
     */
    public Integer getTotalSteps() {
        return totalSteps;
    }

    /**
     * 设置计划总步数，来自计划明细数量快照。
     */
    public void setTotalSteps(Integer totalSteps) {
        this.totalSteps = totalSteps;
    }

    /**
     * 获取分配时间。
     */
    public Instant getAssignedAt() {
        return assignedAt;
    }

    /**
     * 设置分配时间，手动补录时可由服务层指定。
     */
    public void setAssignedAt(Instant assignedAt) {
        this.assignedAt = assignedAt;
    }

    /**
     * 获取完成时间。
     */
    public Instant getCompletedAt() {
        return completedAt;
    }

    /**
     * 设置完成时间，计划内任务全部通过时写入。
     */
    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }

    /**
     * 获取创建时间。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * 获取更新时间。
     */
    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
package com.taskmall.task;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 用户任务记录实体，记录领取、提交和收益结算结果。
 */
@Entity
@Table(name = "task_records")
public class TaskRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long taskId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private TaskRecordStatus status = TaskRecordStatus.CLAIMED;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal reward = BigDecimal.ZERO;

    @Column(length = 500)
    private String submitNote;

    private Instant submittedAt;

    private Instant reviewedAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 首次保存时写入记录创建时间和更新时间。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 任务记录状态变化时刷新更新时间。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 获取任务记录主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取领取任务的用户 ID。
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置领取任务的用户 ID。
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 获取任务配置 ID。
     */
    public Long getTaskId() {
        return taskId;
    }

    /**
     * 设置任务配置 ID。
     */
    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    /**
     * 获取任务记录状态。
     */
    public TaskRecordStatus getStatus() {
        return status;
    }

    /**
     * 设置任务记录状态。
     */
    public void setStatus(TaskRecordStatus status) {
        this.status = status;
    }

    /**
     * 获取领取时锁定的奖励金额。
     */
    public BigDecimal getReward() {
        return reward;
    }

    /**
     * 设置领取时锁定的奖励金额。
     */
    public void setReward(BigDecimal reward) {
        this.reward = reward;
    }

    /**
     * 获取用户提交任务时填写的凭证或备注。
     */
    public String getSubmitNote() {
        return submitNote;
    }

    /**
     * 设置用户提交任务时填写的凭证或备注。
     */
    public void setSubmitNote(String submitNote) {
        this.submitNote = submitNote;
    }

    /**
     * 获取用户提交任务的时间。
     */
    public Instant getSubmittedAt() {
        return submittedAt;
    }

    /**
     * 设置用户提交任务的时间。
     */
    public void setSubmittedAt(Instant submittedAt) {
        this.submittedAt = submittedAt;
    }

    /**
     * 获取任务结算时间。
     */
    public Instant getReviewedAt() {
        return reviewedAt;
    }

    /**
     * 设置任务结算时间。
     */
    public void setReviewedAt(Instant reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    /**
     * 获取任务领取时间。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }
}
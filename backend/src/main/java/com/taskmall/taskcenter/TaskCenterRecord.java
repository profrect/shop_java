package com.taskmall.taskcenter;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 任务中心用户记录实体，保存领取、提交、审核和钱包入账业务号。
 */
@Entity
@Table(name = "task_center_records")
public class TaskCenterRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long taskItemId;

    private Long planId;

    private Long planRecordId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private TaskCenterRecordStatus status = TaskCenterRecordStatus.CLAIMED;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal reward = BigDecimal.ZERO;

    @Column(nullable = false, length = 64, unique = true)
    private String bizNo;

    @Column(length = 1000)
    private String proofText;

    @Column(length = 500)
    private String proofImageUrl;

    @Column(length = 500)
    private String submitNote;

    @Column(length = 500)
    private String reviewRemark;

    private Long reviewedBy;

    private Instant submittedAt;

    private Instant reviewedAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 首次保存领取记录时写入时间线，后续审核、发奖和计划进度都基于这条记录追踪。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 任务记录提交或审核状态变化时刷新更新时间，便于后台追踪最近处理。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 获取记录主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取领取用户 ID。
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置领取用户 ID。
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 获取任务配置 ID。
     */
    public Long getTaskItemId() {
        return taskItemId;
    }

    /**
     * 设置任务配置 ID。
     */
    public void setTaskItemId(Long taskItemId) {
        this.taskItemId = taskItemId;
    }

    /**
     * 获取来源计划 ID。
     */
    public Long getPlanId() {
        return planId;
    }

    /**
     * 设置来源计划 ID，手动领取的独立任务可以为空。
     */
    public void setPlanId(Long planId) {
        this.planId = planId;
    }

    /**
     * 获取来源计划记录 ID。
     */
    public Long getPlanRecordId() {
        return planRecordId;
    }

    /**
     * 设置来源计划记录 ID，计划拉入生成的任务记录会写入该字段。
     */
    public void setPlanRecordId(Long planRecordId) {
        this.planRecordId = planRecordId;
    }

    /**
     * 获取任务记录状态。
     */
    public TaskCenterRecordStatus getStatus() {
        return status;
    }

    /**
     * 设置任务记录状态，审核通过时才允许触发钱包入账。
     */
    public void setStatus(TaskCenterRecordStatus status) {
        this.status = status;
    }

    /**
     * 获取领取时快照的奖励金额。
     */
    public BigDecimal getReward() {
        return reward;
    }

    /**
     * 设置领取时快照的奖励金额，后台后续改价不会影响这条记录。
     */
    public void setReward(BigDecimal reward) {
        this.reward = reward;
    }

    /**
     * 获取钱包入账业务号。
     */
    public String getBizNo() {
        return bizNo;
    }

    /**
     * 设置钱包入账业务号，钱包流水用它做幂等兜底。
     */
    public void setBizNo(String bizNo) {
        this.bizNo = bizNo;
    }

    /**
     * 获取文字凭证。
     */
    public String getProofText() {
        return proofText;
    }

    /**
     * 设置文字凭证。
     */
    public void setProofText(String proofText) {
        this.proofText = proofText;
    }

    /**
     * 获取图片凭证地址。
     */
    public String getProofImageUrl() {
        return proofImageUrl;
    }

    /**
     * 设置图片凭证地址，当前只保存 URL，不处理二进制上传。
     */
    public void setProofImageUrl(String proofImageUrl) {
        this.proofImageUrl = proofImageUrl;
    }

    /**
     * 获取提交备注。
     */
    public String getSubmitNote() {
        return submitNote;
    }

    /**
     * 设置提交备注。
     */
    public void setSubmitNote(String submitNote) {
        this.submitNote = submitNote;
    }

    /**
     * 获取审核备注。
     */
    public String getReviewRemark() {
        return reviewRemark;
    }

    /**
     * 设置审核备注。
     */
    public void setReviewRemark(String reviewRemark) {
        this.reviewRemark = reviewRemark;
    }

    /**
     * 获取审核管理员 ID。
     */
    public Long getReviewedBy() {
        return reviewedBy;
    }

    /**
     * 设置审核管理员 ID。
     */
    public void setReviewedBy(Long reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    /**
     * 获取提交时间。
     */
    public Instant getSubmittedAt() {
        return submittedAt;
    }

    /**
     * 设置提交时间。
     */
    public void setSubmittedAt(Instant submittedAt) {
        this.submittedAt = submittedAt;
    }

    /**
     * 获取审核时间。
     */
    public Instant getReviewedAt() {
        return reviewedAt;
    }

    /**
     * 设置审核时间。
     */
    public void setReviewedAt(Instant reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    /**
     * 获取领取时间。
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
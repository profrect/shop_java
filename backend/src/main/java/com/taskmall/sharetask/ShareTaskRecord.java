package com.taskmall.sharetask;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 用户分享任务记录实体，保存领取、提交凭证、审核结果和奖励入账业务号。
 */
@Entity
@Table(name = "share_task_records")
public class ShareTaskRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long shareTaskId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ShareTaskRecordStatus status = ShareTaskRecordStatus.CLAIMED;

    @Column(nullable = false, precision = 24, scale = 8)
    private BigDecimal reward = BigDecimal.ZERO;

    @Column(length = 1000)
    private String proofText;

    @Column(length = 500)
    private String proofImageUrl;

    @Column(nullable = false, length = 64, unique = true)
    private String bizNo;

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
     * 首次保存时写入记录创建和更新时间，分享记录需要完整保留生命周期时间线。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 记录提交或审核状态变化时刷新更新时间，方便后台按最新状态追踪。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 获取分享任务记录主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取领取分享任务的用户 ID。
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置领取分享任务的用户 ID。
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 获取分享任务配置 ID。
     */
    public Long getShareTaskId() {
        return shareTaskId;
    }

    /**
     * 设置分享任务配置 ID。
     */
    public void setShareTaskId(Long shareTaskId) {
        this.shareTaskId = shareTaskId;
    }

    /**
     * 获取分享任务记录状态。
     */
    public ShareTaskRecordStatus getStatus() {
        return status;
    }

    /**
     * 设置分享任务记录状态。
     */
    public void setStatus(ShareTaskRecordStatus status) {
        this.status = status;
    }

    /**
     * 获取领取时快照的奖励金额，后台后续改价不影响已领取记录。
     */
    public BigDecimal getReward() {
        return reward;
    }

    /**
     * 设置领取时快照的奖励金额。
     */
    public void setReward(BigDecimal reward) {
        this.reward = reward;
    }

    /**
     * 获取用户提交的分享说明、链接或文字凭证。
     */
    public String getProofText() {
        return proofText;
    }

    /**
     * 设置用户提交的分享说明、链接或文字凭证。
     */
    public void setProofText(String proofText) {
        this.proofText = proofText;
    }

    /**
     * 获取用户提交的分享截图地址。
     */
    public String getProofImageUrl() {
        return proofImageUrl;
    }

    /**
     * 设置用户提交的分享截图地址。
     */
    public void setProofImageUrl(String proofImageUrl) {
        this.proofImageUrl = proofImageUrl;
    }

    /**
     * 获取奖励入账业务号，钱包流水用它做幂等兜底。
     */
    public String getBizNo() {
        return bizNo;
    }

    /**
     * 设置奖励入账业务号。
     */
    public void setBizNo(String bizNo) {
        this.bizNo = bizNo;
    }

    /**
     * 获取后台审核备注。
     */
    public String getReviewRemark() {
        return reviewRemark;
    }

    /**
     * 设置后台审核备注。
     */
    public void setReviewRemark(String reviewRemark) {
        this.reviewRemark = reviewRemark;
    }

    /**
     * 获取执行审核的管理员 ID。
     */
    public Long getReviewedBy() {
        return reviewedBy;
    }

    /**
     * 设置执行审核的管理员 ID。
     */
    public void setReviewedBy(Long reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    /**
     * 获取用户提交分享凭证的时间。
     */
    public Instant getSubmittedAt() {
        return submittedAt;
    }

    /**
     * 设置用户提交分享凭证的时间。
     */
    public void setSubmittedAt(Instant submittedAt) {
        this.submittedAt = submittedAt;
    }

    /**
     * 获取后台审核完成时间。
     */
    public Instant getReviewedAt() {
        return reviewedAt;
    }

    /**
     * 设置后台审核完成时间。
     */
    public void setReviewedAt(Instant reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    /**
     * 获取分享任务领取时间。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * 获取分享任务记录更新时间。
     */
    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
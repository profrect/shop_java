package com.taskmall.user;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * 实名申请记录，保留用户提交材料和后台审核痕迹，用户状态只作为风控快速判断口径。
 */
@Entity
@Table(name = "kyc_applications")
public class KycApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, length = 64)
    private String realName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private KycDocumentType documentType;

    @Column(nullable = false, length = 96)
    private String documentNo;

    @Column(nullable = false, length = 512)
    private String frontImageUrl;

    @Column(length = 512)
    private String backImageUrl;

    @Column(length = 512)
    private String holdImageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private KycStatus status = KycStatus.PENDING;

    @Column(length = 255)
    private String reviewRemark;

    private Long reviewedBy;

    private Instant reviewedAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 首次保存时写入时间，确保实名申请在后台按提交时间稳定排序。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 审核状态或材料信息变化时刷新更新时间，便于追踪最近审核动作。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 获取实名申请主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取提交实名申请的用户 ID。
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置提交实名申请的用户 ID。
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 获取真实姓名。
     */
    public String getRealName() {
        return realName;
    }

    /**
     * 设置真实姓名。
     */
    public void setRealName(String realName) {
        this.realName = realName;
    }

    /**
     * 获取证件类型。
     */
    public KycDocumentType getDocumentType() {
        return documentType;
    }

    /**
     * 设置证件类型。
     */
    public void setDocumentType(KycDocumentType documentType) {
        this.documentType = documentType;
    }

    /**
     * 获取证件号码。
     */
    public String getDocumentNo() {
        return documentNo;
    }

    /**
     * 设置证件号码。
     */
    public void setDocumentNo(String documentNo) {
        this.documentNo = documentNo;
    }

    /**
     * 获取证件正面图片地址。
     */
    public String getFrontImageUrl() {
        return frontImageUrl;
    }

    /**
     * 设置证件正面图片地址。
     */
    public void setFrontImageUrl(String frontImageUrl) {
        this.frontImageUrl = frontImageUrl;
    }

    /**
     * 获取证件反面图片地址。
     */
    public String getBackImageUrl() {
        return backImageUrl;
    }

    /**
     * 设置证件反面图片地址。
     */
    public void setBackImageUrl(String backImageUrl) {
        this.backImageUrl = backImageUrl;
    }

    /**
     * 获取手持证件图片地址。
     */
    public String getHoldImageUrl() {
        return holdImageUrl;
    }

    /**
     * 设置手持证件图片地址。
     */
    public void setHoldImageUrl(String holdImageUrl) {
        this.holdImageUrl = holdImageUrl;
    }

    /**
     * 获取实名申请审核状态。
     */
    public KycStatus getStatus() {
        return status;
    }

    /**
     * 设置实名申请审核状态。
     */
    public void setStatus(KycStatus status) {
        this.status = status;
    }

    /**
     * 获取审核备注。
     */
    public String getReviewRemark() {
        return reviewRemark;
    }

    /**
     * 设置审核备注，驳回时用于提示用户重新提交材料。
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
     * 设置审核管理员 ID，用于后台审计谁给出实名结论。
     */
    public void setReviewedBy(Long reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    /**
     * 获取审核时间。
     */
    public Instant getReviewedAt() {
        return reviewedAt;
    }

    /**
     * 设置审核时间，用于区分提交时间和审核完成时间。
     */
    public void setReviewedAt(Instant reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    /**
     * 获取实名申请提交时间。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * 获取实名申请最近更新时间。
     */
    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
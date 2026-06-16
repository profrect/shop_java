package com.taskmall.securityaccount;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * 密码找回申请实体。申请阶段只冻结一份待审核的新密码哈希，避免未审核请求直接改登录凭据。
 */
@Entity
@Table(name = "password_reset_requests")
public class PasswordResetRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, length = 64)
    private String account;

    @Column(nullable = false)
    private String newPasswordHash;

    @Column(nullable = false, length = 128)
    private String contact;

    @Column(length = 255)
    private String remark;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private PasswordResetStatus status = PasswordResetStatus.PENDING;

    @Column(length = 255)
    private String reviewRemark;

    private Long reviewedBy;

    private Instant reviewedAt;

    @Column(length = 64)
    private String ipAddress;

    @Column(length = 512)
    private String userAgent;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 创建找回申请时写入时间戳，后续审核排序以提交时间为准。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 审核申请时刷新更新时间，后台可识别最近处理状态。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 返回申请主键，后台审核操作通过它定位单条申请。
     */
    public Long getId() {
        return id;
    }

    /**
     * 返回申请归属用户 ID，审核通过时会锁定该用户并替换登录密码。
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置申请归属用户 ID，找回申请必须绑定已存在账号，避免匿名重置。
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 返回申请账号，后台列表直接展示申请人账号，减少联表成本。
     */
    public String getAccount() {
        return account;
    }

    /**
     * 设置申请账号，和用户 ID 同时落库以保留申请时的账号快照。
     */
    public void setAccount(String account) {
        this.account = account;
    }

    /**
     * 返回待生效的新密码哈希，只有审核通过才会写入 users 表。
     */
    public String getNewPasswordHash() {
        return newPasswordHash;
    }

    /**
     * 设置待生效的新密码哈希，服务层必须先完成 BCrypt 散列后再写入。
     */
    public void setNewPasswordHash(String newPasswordHash) {
        this.newPasswordHash = newPasswordHash;
    }

    /**
     * 返回找回联系方式，后台用它和用户线下核验身份。
     */
    public String getContact() {
        return contact;
    }

    /**
     * 设置找回联系方式，当前不接第三方通道，先保留可替换的人工核验边界。
     */
    public void setContact(String contact) {
        this.contact = contact;
    }

    /**
     * 返回用户补充说明，辅助后台判断找回申请真实性。
     */
    public String getRemark() {
        return remark;
    }

    /**
     * 设置用户补充说明，空白内容由服务层统一转为空值。
     */
    public void setRemark(String remark) {
        this.remark = remark;
    }

    /**
     * 返回申请状态，待审核、通过、驳回三态控制密码是否生效。
     */
    public PasswordResetStatus getStatus() {
        return status;
    }

    /**
     * 设置申请状态，只有待审核申请允许进入最终状态，防止重复改密。
     */
    public void setStatus(PasswordResetStatus status) {
        this.status = status;
    }

    /**
     * 返回审核备注，驳回时用于提示用户重新提交原因。
     */
    public String getReviewRemark() {
        return reviewRemark;
    }

    /**
     * 设置审核备注，通过和驳回都可保留后台处理说明。
     */
    public void setReviewRemark(String reviewRemark) {
        this.reviewRemark = reviewRemark;
    }

    /**
     * 返回审核管理员 ID，用于审计谁处理了密码找回申请。
     */
    public Long getReviewedBy() {
        return reviewedBy;
    }

    /**
     * 设置审核管理员 ID，只有后台审核接口会写入该字段。
     */
    public void setReviewedBy(Long reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    /**
     * 返回审核时间，便于后台区分待处理和历史处理记录。
     */
    public Instant getReviewedAt() {
        return reviewedAt;
    }

    /**
     * 设置审核时间，审核通过或驳回时和状态一起提交。
     */
    public void setReviewedAt(Instant reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    /**
     * 返回申请来源 IP，用于后台识别异常找回请求。
     */
    public String getIpAddress() {
        return ipAddress;
    }

    /**
     * 设置申请来源 IP，服务层会统一解析代理头和远端地址。
     */
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    /**
     * 返回申请浏览器标识，便于后台人工核验设备环境。
     */
    public String getUserAgent() {
        return userAgent;
    }

    /**
     * 设置申请浏览器标识，写入前会裁剪长度保证稳定落库。
     */
    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    /**
     * 返回申请创建时间，后台列表按它展示最新申请。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * 返回申请更新时间，审核完成后用于查看处理时间线。
     */
    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
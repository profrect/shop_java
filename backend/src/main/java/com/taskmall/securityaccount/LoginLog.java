package com.taskmall.securityaccount;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * 登录日志实体。前台和后台登录都会写入，用于后台排查账号安全风险和异常登录来源。
 */
@Entity
@Table(name = "login_logs")
public class LoginLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    @Column(nullable = false, length = 64)
    private String account;

    @Column(length = 32)
    private String role;

    @Column(nullable = false)
    private Boolean success;

    @Column(length = 96)
    private String failureReason;

    @Column(length = 64)
    private String ipAddress;

    @Column(length = 512)
    private String userAgent;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * 创建登录日志时写入时间戳，日志一旦落库不再更新，保留当时登录证据。
     */
    @PrePersist
    void prePersist() {
        createdAt = Instant.now();
    }

    /**
     * 返回日志主键，后台列表按它倒序展示最近登录行为。
     */
    public Long getId() {
        return id;
    }

    /**
     * 返回登录用户 ID。失败且无法识别用户时为空，避免伪造账号污染用户关联。
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置登录用户 ID，成功登录或账号存在的失败尝试都会写入真实用户归属。
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 返回登录账号，后台可按账号追踪成功和失败尝试。
     */
    public String getAccount() {
        return account;
    }

    /**
     * 设置登录账号，调用方会先做规范化和长度裁剪，避免异常输入影响日志写入。
     */
    public void setAccount(String account) {
        this.account = account;
    }

    /**
     * 返回登录身份角色，后台登录风险排查需要区分管理员和普通会员。
     */
    public String getRole() {
        return role;
    }

    /**
     * 设置登录身份角色，失败且无法识别用户时允许为空。
     */
    public void setRole(String role) {
        this.role = role;
    }

    /**
     * 返回登录是否成功，后台可用它筛选失败爆破和异常登录。
     */
    public Boolean getSuccess() {
        return success;
    }

    /**
     * 设置登录结果，认证链路无论成功失败都应写入明确结果。
     */
    public void setSuccess(Boolean success) {
        this.success = success;
    }

    /**
     * 返回失败原因编码，避免日志中记录明文密码或过多认证细节。
     */
    public String getFailureReason() {
        return failureReason;
    }

    /**
     * 设置失败原因编码，成功登录时保持为空。
     */
    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    /**
     * 返回登录来源 IP，用于后台排查异常来源和后续风控扩展。
     */
    public String getIpAddress() {
        return ipAddress;
    }

    /**
     * 设置登录来源 IP，代理环境下由服务层优先读取网关转发地址。
     */
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    /**
     * 返回浏览器标识，用于区分设备和辅助排查异常登录。
     */
    public String getUserAgent() {
        return userAgent;
    }

    /**
     * 设置浏览器标识，服务层会裁剪长度避免超长请求头写库失败。
     */
    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    /**
     * 返回日志创建时间，后台按它展示登录发生时间。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }
}
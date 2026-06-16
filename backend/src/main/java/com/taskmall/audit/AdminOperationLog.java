package com.taskmall.audit;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * 后台操作日志，记录管理员对管理接口的访问元数据，用于风控审计和问题追踪。
 */
@Entity
@Table(name = "admin_operation_logs")
public class AdminOperationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long adminId;

    @Column(nullable = false, length = 64)
    private String adminAccount;

    @Column(nullable = false, length = 16)
    private String method;

    @Column(nullable = false, length = 512)
    private String path;

    @Column(length = 1024)
    private String queryString;

    @Column(nullable = false, length = 128)
    private String action;

    @Column(nullable = false)
    private Integer statusCode;

    @Column(nullable = false)
    private Boolean success;

    @Column(nullable = false)
    private Long durationMs;

    @Column(length = 64)
    private String ipAddress;

    @Column(length = 512)
    private String userAgent;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * 首次保存审计日志时写入创建时间，确保审计列表按真实记录时间排序。
     */
    @PrePersist
    void prePersist() {
        createdAt = Instant.now();
    }

    /**
     * 获取日志主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取管理员用户 ID。
     */
    public Long getAdminId() {
        return adminId;
    }

    /**
     * 设置管理员用户 ID。
     */
    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }

    /**
     * 获取管理员账号。
     */
    public String getAdminAccount() {
        return adminAccount;
    }

    /**
     * 设置管理员账号，便于账号被禁用或改动后仍能查看当时操作人。
     */
    public void setAdminAccount(String adminAccount) {
        this.adminAccount = adminAccount;
    }

    /**
     * 获取请求方法。
     */
    public String getMethod() {
        return method;
    }

    /**
     * 设置请求方法，用于区分查询、创建、更新和审核动作。
     */
    public void setMethod(String method) {
        this.method = method;
    }

    /**
     * 获取请求路径。
     */
    public String getPath() {
        return path;
    }

    /**
     * 设置请求路径，不包含请求体，避免敏感业务材料进入日志。
     */
    public void setPath(String path) {
        this.path = path;
    }

    /**
     * 获取查询参数。
     */
    public String getQueryString() {
        return queryString;
    }

    /**
     * 设置查询参数，保留列表筛选条件但不保存请求体。
     */
    public void setQueryString(String queryString) {
        this.queryString = queryString;
    }

    /**
     * 获取审计动作名。
     */
    public String getAction() {
        return action;
    }

    /**
     * 设置审计动作名，后台页面用它快速识别操作类型。
     */
    public void setAction(String action) {
        this.action = action;
    }

    /**
     * 获取响应状态码。
     */
    public Integer getStatusCode() {
        return statusCode;
    }

    /**
     * 设置响应状态码，便于审计成功和失败的后台操作。
     */
    public void setStatusCode(Integer statusCode) {
        this.statusCode = statusCode;
    }

    /**
     * 获取操作是否成功。
     */
    public Boolean getSuccess() {
        return success;
    }

    /**
     * 设置操作是否成功，按 HTTP 状态码计算后写入审计记录。
     */
    public void setSuccess(Boolean success) {
        this.success = success;
    }

    /**
     * 获取接口耗时毫秒。
     */
    public Long getDurationMs() {
        return durationMs;
    }

    /**
     * 设置接口耗时毫秒，用于定位后台慢操作。
     */
    public void setDurationMs(Long durationMs) {
        this.durationMs = durationMs;
    }

    /**
     * 获取请求 IP。
     */
    public String getIpAddress() {
        return ipAddress;
    }

    /**
     * 设置请求 IP，优先记录代理头中的原始客户端地址。
     */
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    /**
     * 获取浏览器 User-Agent。
     */
    public String getUserAgent() {
        return userAgent;
    }

    /**
     * 设置浏览器 User-Agent，用于区分后台访问环境。
     */
    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    /**
     * 获取日志创建时间。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }
}
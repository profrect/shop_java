package com.taskmall.risk;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * 上传安全策略实体，预留二进制上传接入时的大小、扩展名和 MIME 白名单边界。
 */
@Entity
@Table(name = "upload_security_policies")
public class UploadSecurityPolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String policyCode;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(nullable = false)
    private Integer maxFileSizeMb = 5;

    @Column(nullable = false, length = 500)
    private String allowedExtensions;

    @Column(nullable = false, length = 1000)
    private String allowedMimeTypes;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(length = 500)
    private String remark;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 首次保存上传策略时写入更新时间。
     */
    @PrePersist
    void prePersist() {
        updatedAt = Instant.now();
    }

    /**
     * 策略调整后刷新更新时间。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 返回策略主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 返回策略编码，上传入口可按编码选择校验策略。
     */
    public String getPolicyCode() {
        return policyCode;
    }

    /**
     * 设置策略编码。
     */
    public void setPolicyCode(String policyCode) {
        this.policyCode = policyCode;
    }

    /**
     * 返回策略名称。
     */
    public String getName() {
        return name;
    }

    /**
     * 设置策略名称。
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 返回最大文件大小，单位 MB。
     */
    public Integer getMaxFileSizeMb() {
        return maxFileSizeMb;
    }

    /**
     * 设置最大文件大小，服务层会限制最小为 1 MB。
     */
    public void setMaxFileSizeMb(Integer maxFileSizeMb) {
        this.maxFileSizeMb = maxFileSizeMb;
    }

    /**
     * 返回允许扩展名，逗号分隔。
     */
    public String getAllowedExtensions() {
        return allowedExtensions;
    }

    /**
     * 设置允许扩展名，保存前会被规整为小写。
     */
    public void setAllowedExtensions(String allowedExtensions) {
        this.allowedExtensions = allowedExtensions;
    }

    /**
     * 返回允许 MIME 类型，逗号分隔。
     */
    public String getAllowedMimeTypes() {
        return allowedMimeTypes;
    }

    /**
     * 设置允许 MIME 类型，保存前会被规整为小写。
     */
    public void setAllowedMimeTypes(String allowedMimeTypes) {
        this.allowedMimeTypes = allowedMimeTypes;
    }

    /**
     * 返回启停状态。
     */
    public Boolean getEnabled() {
        return enabled;
    }

    /**
     * 设置启停状态。
     */
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 返回后台备注。
     */
    public String getRemark() {
        return remark;
    }

    /**
     * 设置后台备注。
     */
    public void setRemark(String remark) {
        this.remark = remark;
    }

    /**
     * 返回更新时间。
     */
    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
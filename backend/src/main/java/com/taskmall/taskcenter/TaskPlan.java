package com.taskmall.taskcenter;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * 任务计划配置实体，用于把多个任务中心任务组合成可人工分配或自动拉入的计划。
 */
@Entity
@Table(name = "task_plans")
public class TaskPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Integer requiredVipLevel = 0;

    @Column(nullable = false)
    private Integer maxMembers = 0;

    @Column(nullable = false)
    private Boolean autoAssignEnabled = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private TaskPlanStatus status = TaskPlanStatus.ENABLED;

    @Column(nullable = false)
    private Integer sortOrder = 0;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 首次保存计划时写入创建和更新时间，计划记录会保留独立分配时间线。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 计划配置变更时刷新更新时间，配置只影响后续拉入，不回改已有计划记录。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 获取计划主键。
     */
    public Long getId() {
        return id;
    }

    /**
     * 获取计划名称。
     */
    public String getName() {
        return name;
    }

    /**
     * 设置计划名称。
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 获取计划说明。
     */
    public String getDescription() {
        return description;
    }

    /**
     * 设置计划说明。
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * 获取计划所需最低 VIP 等级。
     */
    public Integer getRequiredVipLevel() {
        return requiredVipLevel;
    }

    /**
     * 设置计划所需最低 VIP 等级，自动拉入和人工分配都会校验该门槛。
     */
    public void setRequiredVipLevel(Integer requiredVipLevel) {
        this.requiredVipLevel = requiredVipLevel;
    }

    /**
     * 获取计划最多可拉入会员数，0 表示不限量。
     */
    public Integer getMaxMembers() {
        return maxMembers;
    }

    /**
     * 设置计划最多可拉入会员数，配合计划行锁防止并发超额。
     */
    public void setMaxMembers(Integer maxMembers) {
        this.maxMembers = maxMembers;
    }

    /**
     * 获取是否开启自动拉入。
     */
    public Boolean getAutoAssignEnabled() {
        return autoAssignEnabled;
    }

    /**
     * 设置是否开启自动拉入，关闭后只允许后台人工分配。
     */
    public void setAutoAssignEnabled(Boolean autoAssignEnabled) {
        this.autoAssignEnabled = autoAssignEnabled;
    }

    /**
     * 获取计划启停状态。
     */
    public TaskPlanStatus getStatus() {
        return status;
    }

    /**
     * 设置计划启停状态，停用后不再拉入新用户。
     */
    public void setStatus(TaskPlanStatus status) {
        this.status = status;
    }

    /**
     * 获取排序值。
     */
    public Integer getSortOrder() {
        return sortOrder;
    }

    /**
     * 设置排序值，数值越小越靠前。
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

    /**
     * 获取更新时间。
     */
    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
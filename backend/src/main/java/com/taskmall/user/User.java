package com.taskmall.user;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String account;

    @Column(nullable = false)
    private String passwordHash;

    @Column(length = 255)
    private String fundPasswordHash;

    private Instant passwordUpdatedAt;

    private Instant fundPasswordUpdatedAt;

    @Column(length = 128)
    private String googleAuthSecret;

    @Column(nullable = false)
    private Boolean googleAuthEnabled = false;

    @Column(length = 64)
    private String telegramUsername;

    @Column(length = 64)
    private String telegramChatId;

    @Column(nullable = false, unique = true, length = 32)
    private String inviteCode;

    /**
     * 上级用户 ID。注册时写入后不再自动变更，保证团队关系和后续返佣统计口径稳定。
     */
    private Long parentId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private UserStatus status = UserStatus.ACTIVE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private UserRole role = UserRole.MEMBER;

    @Column(nullable = false)
    private Integer vipLevel = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private KycStatus kycStatus = KycStatus.UNVERIFIED;

    @Column(nullable = false, length = 64)
    private String memberGroup = "默认";

    @Column(nullable = false, length = 16)
    private String languageCode = "zh-CN";

    @Column(nullable = false)
    private Boolean withdrawEnabled = true;

    @Column(nullable = false)
    private Boolean taskEnabled = true;

    @Column(nullable = false)
    private Boolean upgradeRebateEnabled = true;

    @Column(nullable = false)
    private Boolean inviteEnabled = true;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 创建用户时写入创建和更新时间，避免不同入口遗漏时间字段。
     */
    @PrePersist
    void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    /**
     * 用户资料、VIP 等级或状态变化时刷新更新时间，方便后台排查最近变更。
     */
    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * 返回用户主键，外部模块以它作为钱包、任务和邀请关系的归属标识。
     */
    public Long getId() {
        return id;
    }

    /**
     * 返回登录账号，用于资料展示和认证响应。
     */
    public String getAccount() {
        return account;
    }

    /**
     * 设置规范化后的账号，账号唯一性由数据库和注册校验共同保证。
     */
    public void setAccount(String account) {
        this.account = account;
    }

    /**
     * 返回密码哈希，登录校验只比较哈希值，避免明文密码落库。
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * 设置密码哈希，调用方必须先完成安全散列。
     */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /**
     * 返回资金密码哈希。提现等敏感资金动作只校验哈希，不读取或保存明文资金密码。
     */
    public String getFundPasswordHash() {
        return fundPasswordHash;
    }

    /**
     * 设置资金密码哈希，首次设置和后续修改都必须由服务层完成 BCrypt 散列。
     */
    public void setFundPasswordHash(String fundPasswordHash) {
        this.fundPasswordHash = fundPasswordHash;
    }

    /**
     * 返回登录密码最近更新时间，账号安全页用它提醒用户密码维护状态。
     */
    public Instant getPasswordUpdatedAt() {
        return passwordUpdatedAt;
    }

    /**
     * 设置登录密码更新时间，注册、主动改密和找回审核通过都会刷新该时间。
     */
    public void setPasswordUpdatedAt(Instant passwordUpdatedAt) {
        this.passwordUpdatedAt = passwordUpdatedAt;
    }

    /**
     * 返回资金密码最近更新时间，后台可据此判断资金密码是否已维护。
     */
    public Instant getFundPasswordUpdatedAt() {
        return fundPasswordUpdatedAt;
    }

    /**
     * 设置资金密码更新时间，资金密码变更后用于前后台展示安全状态。
     */
    public void setFundPasswordUpdatedAt(Instant fundPasswordUpdatedAt) {
        this.fundPasswordUpdatedAt = fundPasswordUpdatedAt;
    }

    /**
     * 返回 Google Auth 密钥。该字段只用于后续可替换校验边界，不对前端明文返回。
     */
    public String getGoogleAuthSecret() {
        return googleAuthSecret;
    }

    /**
     * 设置 Google Auth 密钥，绑定时保存，解绑时清空，避免旧密钥继续被视为有效。
     */
    public void setGoogleAuthSecret(String googleAuthSecret) {
        this.googleAuthSecret = googleAuthSecret;
    }

    /**
     * 返回 Google Auth 是否启用，敏感操作二次校验可据此决定是否要求验证码。
     */
    public Boolean getGoogleAuthEnabled() {
        return googleAuthEnabled;
    }

    /**
     * 设置 Google Auth 启停状态，当前先维护数据边界，真实校验策略后续可替换接入。
     */
    public void setGoogleAuthEnabled(Boolean googleAuthEnabled) {
        this.googleAuthEnabled = googleAuthEnabled;
    }

    /**
     * 返回 Telegram 用户名，用于账号安全页和后台会员安全状态展示。
     */
    public String getTelegramUsername() {
        return telegramUsername;
    }

    /**
     * 设置 Telegram 用户名，当前不调用外部 Bot，仅保存可替换绑定边界。
     */
    public void setTelegramUsername(String telegramUsername) {
        this.telegramUsername = telegramUsername;
    }

    /**
     * 返回 Telegram Chat ID，后续 Bot 推送接入时可作为消息通道标识。
     */
    public String getTelegramChatId() {
        return telegramChatId;
    }

    /**
     * 设置 Telegram Chat ID，空值表示未完成 Telegram 绑定。
     */
    public void setTelegramChatId(String telegramChatId) {
        this.telegramChatId = telegramChatId;
    }

    /**
     * 返回个人邀请码，前台用于生成邀请入口，注册链路用于绑定上级。
     */
    public String getInviteCode() {
        return inviteCode;
    }

    /**
     * 设置个人邀请码，注册时生成后应保持稳定。
     */
    public void setInviteCode(String inviteCode) {
        this.inviteCode = inviteCode;
    }

    /**
     * 返回上级用户 ID，团队列表和返佣扩展以此建立层级关系。
     */
    public Long getParentId() {
        return parentId;
    }

    /**
     * 设置上级用户 ID，当前只允许注册时绑定，避免后续篡改团队归属。
     */
    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    /**
     * 返回账号状态，登录和业务操作可据此判断用户是否可用。
     */
    public UserStatus getStatus() {
        return status;
    }

    /**
     * 设置账号状态，后台风控和封禁场景会使用该字段。
     */
    public void setStatus(UserStatus status) {
        this.status = status;
    }

    /**
     * 返回用户角色。后台管理接口只允许 ADMIN 角色访问，普通会员即使持有 token 也不能进入管理面。
     */
    public UserRole getRole() {
        return role;
    }

    /**
     * 设置用户角色。当前由启动初始化或后续后台权限体系维护，注册用户默认保持 MEMBER。
     */
    public void setRole(UserRole role) {
        this.role = role;
    }

    /**
     * 返回当前 VIP 等级，任务额度、任务门槛和购买状态都依赖它。
     */
    public Integer getVipLevel() {
        return vipLevel;
    }

    /**
     * 设置 VIP 等级，购买升级链路会在用户行锁内变更它。
     */
    public void setVipLevel(Integer vipLevel) {
        this.vipLevel = vipLevel;
    }

    /**
     * 返回实名状态，后续提现风控和安全限制会依赖该状态。
     */
    public KycStatus getKycStatus() {
        return kycStatus;
    }

    /**
     * 设置实名状态，后续审核链路会通过它控制敏感业务权限。
     */
    public void setKycStatus(KycStatus kycStatus) {
        this.kycStatus = kycStatus;
    }

    /**
     * 返回后台会员分组，分组只作为运营筛选和批量管理口径，不影响资金账变。
     */
    public String getMemberGroup() {
        return memberGroup;
    }

    /**
     * 设置后台会员分组，空白值应由服务层归一为默认分组。
     */
    public void setMemberGroup(String memberGroup) {
        this.memberGroup = memberGroup;
    }

    /**
     * 返回会员语言偏好，后台会员管理和内容展示可用它做运营筛选。
     */
    public String getLanguageCode() {
        return languageCode;
    }

    /**
     * 设置会员语言偏好，服务层负责限制长度和默认值。
     */
    public void setLanguageCode(String languageCode) {
        this.languageCode = languageCode;
    }

    /**
     * 返回是否允许提现，后台关闭后会员提现申请会被后端拒绝。
     */
    public Boolean getWithdrawEnabled() {
        return withdrawEnabled;
    }

    /**
     * 设置提现开关，只控制后续提现申请，不改动既有订单和余额。
     */
    public void setWithdrawEnabled(Boolean withdrawEnabled) {
        this.withdrawEnabled = withdrawEnabled;
    }

    /**
     * 返回是否允许领取任务，后台关闭后普通任务和任务中心领取都会被拒绝。
     */
    public Boolean getTaskEnabled() {
        return taskEnabled;
    }

    /**
     * 设置任务开关，只控制后续领取，不改动已领取记录。
     */
    public void setTaskEnabled(Boolean taskEnabled) {
        this.taskEnabled = taskEnabled;
    }

    /**
     * 返回是否允许返佣收益，关闭后该会员作为上级时不再获得新返佣。
     */
    public Boolean getUpgradeRebateEnabled() {
        return upgradeRebateEnabled;
    }

    /**
     * 设置返佣收益开关，只影响后续返佣结算。
     */
    public void setUpgradeRebateEnabled(Boolean upgradeRebateEnabled) {
        this.upgradeRebateEnabled = upgradeRebateEnabled;
    }

    /**
     * 返回邀请码是否启用，关闭后新注册用户不能再绑定该会员的邀请码。
     */
    public Boolean getInviteEnabled() {
        return inviteEnabled;
    }

    /**
     * 设置邀请开关，只影响后续注册绑定，不改变历史团队关系。
     */
    public void setInviteEnabled(Boolean inviteEnabled) {
        this.inviteEnabled = inviteEnabled;
    }

    /**
     * 返回用户创建时间，团队列表会用它展示下级加入时间。
     */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * 返回用户最近更新时间，后台排查资料或等级变化时可辅助定位。
     */
    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
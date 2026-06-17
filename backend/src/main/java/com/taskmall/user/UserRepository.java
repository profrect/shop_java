package com.taskmall.user;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * 注册时判断账号是否已存在，保证账号唯一性在业务层先给出明确提示。
     */
    boolean existsByAccount(String account);

    /**
     * 生成邀请码时检查冲突，避免随机码重复绑定到多个用户。
     */
    boolean existsByInviteCode(String inviteCode);

    /**
     * 登录时按规范化账号读取用户资料。
     */
    Optional<User> findByAccount(String account);

    /**
     * 注册绑定邀请关系时读取上级用户。
     */
    Optional<User> findByInviteCode(String inviteCode);

    /**
     * 后台按会员分组查询，会员管理页用它生成分组筛选标签。
     */
    @Query("select distinct appUser.memberGroup from User appUser order by appUser.memberGroup asc")
    List<String> findDistinctMemberGroups();

    /**
     * 统计指定 VIP 等级会员数量，会员管理页用它生成 VIP 分组标签。
     */
    long countByVipLevel(Integer vipLevel);

    /**
     * 统计指定分组会员数量，会员管理页用它展示分组规模。
     */
    long countByMemberGroup(String memberGroup);

    /**
     * 统计最高 VIP 等级，用于后台生成 VIP 分组范围。
     */
    @Query("select coalesce(max(appUser.vipLevel), 0) from User appUser")
    Integer maxVipLevel();

    /**
     * 统计直属下级数量，用于账户页展示团队规模。
     */
    long countByParentId(Long parentId);

    /**
     * 查询直属下级列表，当前团队基础版只展示一层邀请关系。
     */
    List<User> findByParentIdOrderByIdDesc(Long parentId);

    /**
     * 查询指定上级集合的直属下级，后台团队报表用它计算二级团队人数。
     */
    List<User> findByParentIdIn(List<Long> parentIds);

    /**
     * 按账号状态统计会员数量，后台报表用它拆分正常和禁用账号规模。
     */
    long countByStatus(UserStatus status);

    /**
     * 按实名状态统计会员数量，会员运营概览用它拆分实名进度。
     */
    long countByKycStatus(KycStatus kycStatus);

    /**
     * 后台会员管理按最新注册用户倒序展示。
     */
    List<User> findAllByOrderByIdDesc();

    /**
     * 查询后台管理员账号，权限管理页只允许给 ADMIN 用户分配内部角色。
     */
    List<User> findByRoleOrderByIdDesc(UserRole role);

    /**
     * 以写锁读取用户。VIP 升级、提现准入和后台审核等涉及用户状态的链路都用它串行化。
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select appUser from User appUser where appUser.id = :id")
    Optional<User> findLockedById(Long id);
}
package com.taskmall.user;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * 实名申请仓储，负责用户最新申请、后台审核列表和审核行锁读取。
 */
public interface KycApplicationRepository extends JpaRepository<KycApplication, Long> {

    /**
     * 查询用户最新实名申请，前台用它展示最近一次提交和审核结论。
     */
    Optional<KycApplication> findFirstByUserIdOrderByIdDesc(Long userId);

    /**
     * 判断用户是否存在待审核申请，避免重复提交导致后台审核队列混乱。
     */
    boolean existsByUserIdAndStatus(Long userId, KycStatus status);

    /**
     * 查询全部实名申请，后台按最新提交倒序审核。
     */
    List<KycApplication> findAllByOrderByIdDesc();

    /**
     * 以写锁读取实名申请，审核时锁定申请行，避免多个管理员同时给出不同结论。
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select application from KycApplication application where application.id = :id")
    Optional<KycApplication> findLockedById(Long id);
}
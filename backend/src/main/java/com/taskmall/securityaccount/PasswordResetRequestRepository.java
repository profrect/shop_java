package com.taskmall.securityaccount;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * 密码找回申请仓储，审核场景需要行锁保证同一申请只能处理一次。
 */
public interface PasswordResetRequestRepository extends JpaRepository<PasswordResetRequest, Long> {

    /**
     * 判断用户是否已有待审核申请，避免同一账号堆积多份待生效密码造成审核混乱。
     */
    boolean existsByUserIdAndStatus(Long userId, PasswordResetStatus status);

    /**
     * 查询用户自己的密码找回申请，前台用于展示提交和审核状态。
     */
    List<PasswordResetRequest> findTop20ByUserIdOrderByIdDesc(Long userId);

    /**
     * 查询后台密码找回申请列表，按最新提交和处理记录倒序展示。
     */
    List<PasswordResetRequest> findAllByOrderByIdDesc();

    /**
     * 以写锁读取找回申请，审核通过或驳回都必须串行化，避免重复改密。
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select request from PasswordResetRequest request where request.id = :id")
    Optional<PasswordResetRequest> findLockedById(Long id);
}
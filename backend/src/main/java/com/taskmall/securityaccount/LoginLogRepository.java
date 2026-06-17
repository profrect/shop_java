package com.taskmall.securityaccount;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 登录日志仓储，前台个人安全页和后台安全审计页共用同一登录证据来源。
 */
public interface LoginLogRepository extends JpaRepository<LoginLog, Long> {

    /**
     * 查询用户最近登录日志，前台账号安全页用于展示自己的登录轨迹。
     */
    List<LoginLog> findTop20ByUserIdOrderByIdDesc(Long userId);

    /**
     * 查询用户最近一次登录日志，会员运营列表用于展示最近来源。
     */
    List<LoginLog> findTop1ByUserIdOrderByIdDesc(Long userId);

    /**
     * 查询全站最近登录日志，后台用于排查异常登录和管理员登录行为。
     */
    List<LoginLog> findTop200ByOrderByIdDesc();
}
package com.taskmall.risk;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 风控事件仓储，后台用于查看最近风控命中和降级记录。
 */
public interface RiskEventRepository extends JpaRepository<RiskEvent, Long> {

    /**
     * 查询最近 200 条风控事件，避免后台一次性拉取过多审计数据。
     */
    List<RiskEvent> findTop200ByOrderByIdDesc();
}
package com.taskmall.risk;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * IP 风控规则仓储，提供过滤器读取启用规则和后台全量维护能力。
 */
public interface RiskIpRuleRepository extends JpaRepository<RiskIpRule, Long> {

    /**
     * 读取全部启用 IP 规则，过滤器按作用域和类型执行准入判断。
     */
    List<RiskIpRule> findByEnabledTrueOrderByIdDesc();

    /**
     * 后台按最新规则倒序展示，便于查看最近新增的封禁或放行规则。
     */
    List<RiskIpRule> findAllByOrderByIdDesc();
}
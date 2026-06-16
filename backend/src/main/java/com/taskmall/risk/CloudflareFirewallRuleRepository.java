package com.taskmall.risk;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Cloudflare 防火墙规则仓储，当前用于本地配置和后续外部同步边界。
 */
public interface CloudflareFirewallRuleRepository extends JpaRepository<CloudflareFirewallRule, Long> {

    /**
     * 后台按最新规则倒序展示 Cloudflare 黑白名单配置。
     */
    List<CloudflareFirewallRule> findAllByOrderByIdDesc();
}
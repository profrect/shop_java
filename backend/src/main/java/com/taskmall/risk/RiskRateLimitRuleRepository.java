package com.taskmall.risk;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * 限流规则仓储，提供过滤器按排序读取启用规则和后台编码唯一性校验。
 */
public interface RiskRateLimitRuleRepository extends JpaRepository<RiskRateLimitRule, Long> {

    /**
     * 过滤器读取启用限流规则，排序越小越早命中。
     */
    List<RiskRateLimitRule> findByEnabledTrueOrderBySortOrderAscIdAsc();

    /**
     * 后台读取全部限流规则，包含停用规则。
     */
    List<RiskRateLimitRule> findAllByOrderBySortOrderAscIdAsc();

    /**
     * 按规则编码查询，用于新增和更新时判断唯一性。
     */
    Optional<RiskRateLimitRule> findByRuleCode(String ruleCode);

    /**
     * 判断规则编码是否已存在，避免后台创建重复限流规则。
     */
    boolean existsByRuleCode(String ruleCode);
}
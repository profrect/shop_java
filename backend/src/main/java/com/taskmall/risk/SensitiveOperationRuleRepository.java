package com.taskmall.risk;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * 敏感操作策略仓储，提供业务链路查询和后台维护能力。
 */
public interface SensitiveOperationRuleRepository extends JpaRepository<SensitiveOperationRule, Long> {

    /**
     * 按操作编码读取策略，业务服务用它决定是否需要附加二次校验。
     */
    Optional<SensitiveOperationRule> findByOperationCode(String operationCode);

    /**
     * 后台按主键顺序展示全部敏感操作策略。
     */
    List<SensitiveOperationRule> findAllByOrderByIdAsc();
}
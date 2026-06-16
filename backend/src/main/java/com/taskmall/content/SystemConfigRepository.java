package com.taskmall.content;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * 系统配置仓储，负责按固定配置键读取和保存全局站点配置。
 */
public interface SystemConfigRepository extends JpaRepository<SystemConfig, Long> {

    /**
     * 按配置键查询单项配置，后台保存时用它实现按键幂等更新。
     */
    Optional<SystemConfig> findByConfigKey(String configKey);

    /**
     * 批量查询指定配置键，前台读取站点配置时用它减少数据库访问次数。
     */
    List<SystemConfig> findByConfigKeyIn(Collection<String> configKeys);
}
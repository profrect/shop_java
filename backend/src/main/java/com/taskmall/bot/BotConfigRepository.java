package com.taskmall.bot;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 机器人配置仓储，后台按创建时间倒序维护机器人列表。
 */
public interface BotConfigRepository extends JpaRepository<BotConfig, Long> {

    List<BotConfig> findAllByOrderByIdDesc();
}
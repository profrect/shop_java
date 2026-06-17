package com.taskmall.bot;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 机器人自动回复仓储，支持按机器人删除规则和后台排序展示。
 */
public interface BotAutoReplyRepository extends JpaRepository<BotAutoReply, Long> {

    List<BotAutoReply> findAllByOrderBySortOrderAscIdDesc();

    void deleteByBotId(Long botId);
}
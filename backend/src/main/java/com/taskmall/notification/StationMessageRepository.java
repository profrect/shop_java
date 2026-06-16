package com.taskmall.notification;

import com.taskmall.user.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * 站内信仓储，负责用户收件箱、后台消息列表和未读统计查询。
 */
public interface StationMessageRepository extends JpaRepository<StationMessage, Long> {

    /**
     * 后台查询全部站内信，按最新发送时间倒序展示。
     */
    List<StationMessage> findAllByOrderByIdDesc();

    /**
     * 查询指定用户可见的站内信，包含广播、定向用户、VIP 等级和角色消息。
     */
    @Query("""
            select message from StationMessage message
            where message.targetType = com.taskmall.notification.StationMessageTargetType.ALL
               or (message.targetType = com.taskmall.notification.StationMessageTargetType.USER and message.recipientUserId = :userId)
               or (message.targetType = com.taskmall.notification.StationMessageTargetType.VIP and message.targetVipLevel <= :vipLevel)
               or (message.targetType = com.taskmall.notification.StationMessageTargetType.ROLE and message.targetRole = :role)
            order by message.id desc
            """)
    List<StationMessage> findVisibleMessages(Long userId, Integer vipLevel, UserRole role);

    /**
     * 统计用户未读站内信，未读口径只依赖已读表，不创建重复提醒数据。
     */
    @Query("""
            select count(message) from StationMessage message
            where (
                message.targetType = com.taskmall.notification.StationMessageTargetType.ALL
                or (message.targetType = com.taskmall.notification.StationMessageTargetType.USER and message.recipientUserId = :userId)
                or (message.targetType = com.taskmall.notification.StationMessageTargetType.VIP and message.targetVipLevel <= :vipLevel)
                or (message.targetType = com.taskmall.notification.StationMessageTargetType.ROLE and message.targetRole = :role)
              )
              and not exists (
                  select readRecord.id from StationMessageRead readRecord
                  where readRecord.messageId = message.id and readRecord.userId = :userId
              )
            """)
    long countUnreadMessages(Long userId, Integer vipLevel, UserRole role);
}
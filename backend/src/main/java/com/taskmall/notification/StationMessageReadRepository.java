package com.taskmall.notification;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * 站内信已读仓储，负责幂等标记已读和批量读取已读消息 ID。
 */
public interface StationMessageReadRepository extends JpaRepository<StationMessageRead, Long> {

    /**
     * 判断用户是否已读某条消息，用于标记已读时保证幂等。
     */
    boolean existsByMessageIdAndUserId(Long messageId, Long userId);

    /**
     * 查询用户某条消息的已读记录，重复标记时直接返回原记录。
     */
    Optional<StationMessageRead> findByMessageIdAndUserId(Long messageId, Long userId);

    /**
     * 批量查询用户已读消息，收件箱列表用它合并每条消息的已读状态。
     */
    List<StationMessageRead> findByUserIdAndMessageIdIn(Long userId, List<Long> messageIds);
}
package com.taskmall.notification;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;

/**
 * 公告弹窗仓储，负责后台维护和前台读取当前有效弹窗。
 */
public interface NotificationPopupRepository extends JpaRepository<NotificationPopup, Long> {

    /**
     * 后台查询全部弹窗配置，包含停用和过期记录，便于运营追踪历史配置。
     */
    List<NotificationPopup> findAllByOrderBySortOrderAscIdDesc();

    /**
     * 前台查询当前有效弹窗，启停和时间窗口都在数据库口径内过滤。
     */
    @Query("""
            select popup from NotificationPopup popup
            where popup.enabled = true
              and (popup.startAt is null or popup.startAt <= :now)
              and (popup.endAt is null or popup.endAt >= :now)
            order by popup.sortOrder asc, popup.id desc
            """)
    List<NotificationPopup> findActivePopups(Instant now);
}
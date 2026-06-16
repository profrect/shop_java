package com.taskmall.content;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 平台公告仓储，负责公告配置的全量管理和前台启用公告读取。
 */
public interface ContentAnnouncementRepository extends JpaRepository<ContentAnnouncement, Long> {

    /**
     * 查询全部公告配置，后台用它维护公告内容、排序和启停状态。
     */
    List<ContentAnnouncement> findAllByOrderBySortOrderAscIdDesc();

    /**
     * 按语言查询全部公告配置，后台筛选某个语言版本时使用该口径。
     */
    List<ContentAnnouncement> findByLanguageCodeOrderBySortOrderAscIdDesc(String languageCode);

    /**
     * 查询启用公告，前台首页滚动通知只读取已开放内容。
     */
    List<ContentAnnouncement> findByEnabledTrueOrderBySortOrderAscIdDesc();

    /**
     * 按语言查询启用公告，当前语言缺公告时由服务层回落默认语言。
     */
    List<ContentAnnouncement> findByLanguageCodeAndEnabledTrueOrderBySortOrderAscIdDesc(String languageCode);
}
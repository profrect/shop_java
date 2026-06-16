package com.taskmall.content;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 首页轮播仓储，负责前台启用轮播和后台全量轮播配置的数据读取。
 */
public interface ContentBannerRepository extends JpaRepository<ContentBanner, Long> {

    /**
     * 查询全部轮播配置，后台用它维护启停、排序和跳转入口。
     */
    List<ContentBanner> findAllByOrderBySortOrderAscIdDesc();

    /**
     * 按语言查询全部轮播配置，后台筛选某个语言版本时使用该口径。
     */
    List<ContentBanner> findByLanguageCodeOrderBySortOrderAscIdDesc(String languageCode);

    /**
     * 查询启用轮播，前台首页只展示运营确认开放的内容入口。
     */
    List<ContentBanner> findByEnabledTrueOrderBySortOrderAscIdDesc();

    /**
     * 按语言查询启用轮播，当前语言缺内容时由服务层回落默认语言。
     */
    List<ContentBanner> findByLanguageCodeAndEnabledTrueOrderBySortOrderAscIdDesc(String languageCode);
}
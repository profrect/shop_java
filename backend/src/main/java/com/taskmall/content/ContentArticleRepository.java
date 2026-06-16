package com.taskmall.content;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 内容文章仓储，负责帮助、协议、隐私和公司简介等运营文章的数据读取。
 */
public interface ContentArticleRepository extends JpaRepository<ContentArticle, Long> {

    /**
     * 查询全部文章配置，后台用它统一维护不同分类的内容。
     */
    List<ContentArticle> findAllByOrderBySortOrderAscIdDesc();

    /**
     * 按语言查询全部文章配置，后台筛选某个语言版本时使用该口径。
     */
    List<ContentArticle> findByLanguageCodeOrderBySortOrderAscIdDesc(String languageCode);

    /**
     * 查询启用文章，前台内容入口只展示运营确认开放的文章。
     */
    List<ContentArticle> findByEnabledTrueOrderBySortOrderAscIdDesc();

    /**
     * 按分类查询启用文章，帮助中心、协议和公司介绍页按该口径分组展示。
     */
    List<ContentArticle> findByCategoryAndEnabledTrueOrderBySortOrderAscIdDesc(ContentArticleCategory category);

    /**
     * 按语言查询启用文章，前台首页内容入口按当前语言读取文章版本。
     */
    List<ContentArticle> findByLanguageCodeAndEnabledTrueOrderBySortOrderAscIdDesc(String languageCode);

    /**
     * 按语言和分类查询启用文章，协议、隐私和简介入口可分别回落默认语言。
     */
    List<ContentArticle> findByLanguageCodeAndCategoryAndEnabledTrueOrderBySortOrderAscIdDesc(String languageCode, ContentArticleCategory category);
}
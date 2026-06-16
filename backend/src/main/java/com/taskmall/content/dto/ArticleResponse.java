package com.taskmall.content.dto;

import com.taskmall.content.ContentArticleCategory;

import java.time.Instant;

/**
 * 内容文章响应模型，前台内容列表和后台文章配置共用同一数据结构。
 */
public record ArticleResponse(
        Long id,
        String languageCode,
        String title,
        String summary,
        String content,
        ContentArticleCategory category,
        Integer sortOrder,
        Boolean enabled,
        Instant createdAt
) {
}
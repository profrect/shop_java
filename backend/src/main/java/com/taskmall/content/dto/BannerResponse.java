package com.taskmall.content.dto;

import java.time.Instant;

/**
 * 首页轮播响应模型，前台展示和后台配置列表共用同一数据结构。
 */
public record BannerResponse(
        Long id,
        String languageCode,
        String title,
        String subtitle,
        String imageUrl,
        String linkUrl,
        Integer sortOrder,
        Boolean enabled,
        Instant createdAt
) {
}
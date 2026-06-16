package com.taskmall.content.dto;

import java.time.Instant;

/**
 * 监管机构响应模型，前台展示启用数据，后台展示全部配置。
 */
public record RegulatoryAgencyResponse(
        Long id,
        String name,
        String description,
        String logoUrl,
        String websiteUrl,
        Integer sortOrder,
        Boolean enabled,
        Instant createdAt
) {
}
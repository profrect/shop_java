package com.taskmall.content.dto;

import java.util.List;

/**
 * 首页内容响应模型，前台首页一次性读取轮播、公告和内容入口，减少多次请求带来的状态不一致。
 */
public record HomeContentResponse(
        List<BannerResponse> banners,
        List<AnnouncementResponse> announcements,
        List<ArticleResponse> articles,
        SiteConfigResponse siteConfig,
        List<RegulatoryAgencyResponse> regulatoryAgencies
) {
}
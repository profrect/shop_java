package com.taskmall.content.dto;

/**
 * 前台站点配置响应模型，只返回可安全展示的全局运营配置。
 */
public record SiteConfigResponse(
        String siteName,
        String siteLogoUrl,
        String customerServiceUrl,
        String companyName,
        String companyAddress,
        String companyEmail,
        String companyIntro,
        String copyrightText,
        Long agreementArticleId,
        Long privacyArticleId,
        Long aboutArticleId
) {
}
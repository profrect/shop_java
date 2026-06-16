package com.taskmall.content;

import com.taskmall.common.ApiResponse;
import com.taskmall.content.dto.*;
import com.taskmall.security.SecurityContext;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 内容接口入口，提供前台内容读取和后台内容配置能力。
 */
@RestController
@RequestMapping("/content")
public class ContentController {

    private final ContentService contentService;

    /**
     * 注入内容服务，控制器只负责公开入口和后台入口的路径编排。
     */
    public ContentController(ContentService contentService) {
        this.contentService = contentService;
    }

    /**
     * 前台首页一次性读取轮播、公告和文章入口，保证首页内容来自同一时刻的启用配置。
     */
    @GetMapping("/home")
    public ApiResponse<HomeContentResponse> homeContent(@RequestParam(required = false) String language) {
        return ApiResponse.ok(contentService.homeContent(language));
    }

    /**
     * 前台读取启用轮播，用户只看到后台确认开放的运营入口。
     */
    @GetMapping("/banners")
    public ApiResponse<List<BannerResponse>> banners(@RequestParam(required = false) String language) {
        return ApiResponse.ok(contentService.enabledBanners(language));
    }

    /**
     * 前台读取启用公告，用于首页通知栏和公告列表展示。
     */
    @GetMapping("/announcements")
    public ApiResponse<List<AnnouncementResponse>> announcements(@RequestParam(required = false) String language) {
        return ApiResponse.ok(contentService.enabledAnnouncements(language));
    }

    /**
     * 前台读取启用文章，可按分类筛选帮助、协议、隐私或公司介绍内容。
     */
    @GetMapping("/articles")
    public ApiResponse<List<ArticleResponse>> articles(
            @RequestParam(required = false) ContentArticleCategory category,
            @RequestParam(required = false) String language
    ) {
        return ApiResponse.ok(contentService.enabledArticles(category, language));
    }

    /**
     * 前台读取站点配置，用于首页标题、客服入口、公司信息和协议入口展示。
     */
    @GetMapping("/site-config")
    public ApiResponse<SiteConfigResponse> siteConfig() {
        return ApiResponse.ok(contentService.siteConfig());
    }

    /**
     * 前台读取启用监管机构，用于展示合规、监管和资金安全说明。
     */
    @GetMapping("/regulatory-agencies")
    public ApiResponse<List<RegulatoryAgencyResponse>> regulatoryAgencies() {
        return ApiResponse.ok(contentService.enabledRegulatoryAgencies());
    }

    /**
     * 后台查询全部轮播配置，包含停用资源，方便运营恢复和调整首页入口。
     */
    @GetMapping("/admin/banners")
    public ApiResponse<List<BannerResponse>> adminBanners(@RequestParam(required = false) String language) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(contentService.adminBanners(language));
    }

    /**
     * 后台新增轮播配置，新资源是否前台曝光由 enabled 字段控制。
     */
    @PostMapping("/admin/banners")
    public ApiResponse<BannerResponse> createBanner(@Valid @RequestBody SaveBannerRequest request) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(contentService.saveBanner(null, request));
    }

    /**
     * 后台更新轮播配置，排序和启停变更会影响后续首页展示。
     */
    @PutMapping("/admin/banners/{bannerId}")
    public ApiResponse<BannerResponse> updateBanner(
            @PathVariable Long bannerId,
            @Valid @RequestBody SaveBannerRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(contentService.saveBanner(bannerId, request));
    }

    /**
     * 后台查询全部公告配置，包含停用公告，方便运营维护历史通知。
     */
    @GetMapping("/admin/announcements")
    public ApiResponse<List<AnnouncementResponse>> adminAnnouncements(@RequestParam(required = false) String language) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(contentService.adminAnnouncements(language));
    }

    /**
     * 后台新增公告，公告是否进入首页通知栏由 enabled 字段控制。
     */
    @PostMapping("/admin/announcements")
    public ApiResponse<AnnouncementResponse> createAnnouncement(@Valid @RequestBody SaveAnnouncementRequest request) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(contentService.saveAnnouncement(null, request));
    }

    /**
     * 后台更新公告，正文、排序和启停会直接影响前台通知展示。
     */
    @PutMapping("/admin/announcements/{announcementId}")
    public ApiResponse<AnnouncementResponse> updateAnnouncement(
            @PathVariable Long announcementId,
            @Valid @RequestBody SaveAnnouncementRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(contentService.saveAnnouncement(announcementId, request));
    }

    /**
     * 后台查询全部文章配置，包含停用文章，方便统一维护协议和帮助中心内容。
     */
    @GetMapping("/admin/articles")
    public ApiResponse<List<ArticleResponse>> adminArticles(@RequestParam(required = false) String language) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(contentService.adminArticles(language));
    }

    /**
     * 后台新增文章，分类决定前台内容入口位置，启停决定是否开放给用户。
     */
    @PostMapping("/admin/articles")
    public ApiResponse<ArticleResponse> createArticle(@Valid @RequestBody SaveArticleRequest request) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(contentService.saveArticle(null, request));
    }

    /**
     * 后台更新文章，帮助、协议和介绍内容的版本变化从这里统一落库。
     */
    @PutMapping("/admin/articles/{articleId}")
    public ApiResponse<ArticleResponse> updateArticle(
            @PathVariable Long articleId,
            @Valid @RequestBody SaveArticleRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(contentService.saveArticle(articleId, request));
    }

    /**
     * 后台查询系统配置，站点名称、客服入口、公司信息和协议入口在这里统一维护。
     */
    @GetMapping("/admin/system-configs")
    public ApiResponse<List<SystemConfigResponse>> adminSystemConfigs() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(contentService.adminSystemConfigs());
    }

    /**
     * 后台保存系统配置。配置键由后端白名单限制，避免写入无法识别的配置项。
     */
    @PutMapping("/admin/system-configs")
    public ApiResponse<SystemConfigResponse> saveSystemConfig(@Valid @RequestBody SaveSystemConfigRequest request) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(contentService.saveSystemConfig(request));
    }

    /**
     * 后台查询全部监管机构配置，包含停用记录，便于运营维护合规展示内容。
     */
    @GetMapping("/admin/regulatory-agencies")
    public ApiResponse<List<RegulatoryAgencyResponse>> adminRegulatoryAgencies() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(contentService.adminRegulatoryAgencies());
    }

    /**
     * 后台新增监管机构配置，是否展示给前台由 enabled 字段控制。
     */
    @PostMapping("/admin/regulatory-agencies")
    public ApiResponse<RegulatoryAgencyResponse> createRegulatoryAgency(@Valid @RequestBody SaveRegulatoryAgencyRequest request) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(contentService.saveRegulatoryAgency(null, request));
    }

    /**
     * 后台更新监管机构配置，排序、链接和启停会影响前台合规信息展示。
     */
    @PutMapping("/admin/regulatory-agencies/{agencyId}")
    public ApiResponse<RegulatoryAgencyResponse> updateRegulatoryAgency(
            @PathVariable Long agencyId,
            @Valid @RequestBody SaveRegulatoryAgencyRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(contentService.saveRegulatoryAgency(agencyId, request));
    }
}
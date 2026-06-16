package com.taskmall.content;

import com.taskmall.common.BusinessException;
import com.taskmall.content.dto.*;
import com.taskmall.i18n.I18nService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 内容管理业务服务，负责首页轮播、公告和文章内容的前台读取与后台维护。
 */
@Service
public class ContentService {

    private static final String SITE_NAME_KEY = "site_name";
    private static final String SITE_LOGO_URL_KEY = "site_logo_url";
    private static final String CUSTOMER_SERVICE_URL_KEY = "customer_service_url";
    private static final String COMPANY_NAME_KEY = "company_name";
    private static final String COMPANY_ADDRESS_KEY = "company_address";
    private static final String COMPANY_EMAIL_KEY = "company_email";
    private static final String COMPANY_INTRO_KEY = "company_intro";
    private static final String COPYRIGHT_TEXT_KEY = "copyright_text";
    private static final String AGREEMENT_ARTICLE_ID_KEY = "agreement_article_id";
    private static final String PRIVACY_ARTICLE_ID_KEY = "privacy_article_id";
    private static final String ABOUT_ARTICLE_ID_KEY = "about_article_id";
    private static final Map<String, String> CONFIG_DESCRIPTIONS = orderedMap(
            SITE_NAME_KEY, "前台站点名称",
            SITE_LOGO_URL_KEY, "前台站点 Logo 地址",
            CUSTOMER_SERVICE_URL_KEY, "在线客服或社群入口",
            COMPANY_NAME_KEY, "公司或平台主体名称",
            COMPANY_ADDRESS_KEY, "公司地址或运营主体说明",
            COMPANY_EMAIL_KEY, "联系邮箱",
            COMPANY_INTRO_KEY, "公司简介摘要",
            COPYRIGHT_TEXT_KEY, "页脚版权信息",
            AGREEMENT_ARTICLE_ID_KEY, "用户协议文章 ID",
            PRIVACY_ARTICLE_ID_KEY, "隐私协议文章 ID",
            ABOUT_ARTICLE_ID_KEY, "公司简介文章 ID"
    );
    private static final Map<String, String> CONFIG_DEFAULTS = orderedMap(
            SITE_NAME_KEY, "任务商城",
            SITE_LOGO_URL_KEY, null,
            CUSTOMER_SERVICE_URL_KEY, null,
            COMPANY_NAME_KEY, "Task Mall",
            COMPANY_ADDRESS_KEY, null,
            COMPANY_EMAIL_KEY, null,
            COMPANY_INTRO_KEY, "平台围绕任务、会员、钱包和团队返佣构建完整运营闭环。",
            COPYRIGHT_TEXT_KEY, "© Task Mall",
            AGREEMENT_ARTICLE_ID_KEY, null,
            PRIVACY_ARTICLE_ID_KEY, null,
            ABOUT_ARTICLE_ID_KEY, null
    );

    private final ContentBannerRepository bannerRepository;
    private final ContentAnnouncementRepository announcementRepository;
    private final ContentArticleRepository articleRepository;
    private final SystemConfigRepository systemConfigRepository;
    private final RegulatoryAgencyRepository regulatoryAgencyRepository;
    private final I18nService i18nService;

    /**
     * 注入内容仓储，服务层统一处理内容启停、排序、系统配置白名单和响应结构转换。
     */
    public ContentService(
            ContentBannerRepository bannerRepository,
            ContentAnnouncementRepository announcementRepository,
            ContentArticleRepository articleRepository,
            SystemConfigRepository systemConfigRepository,
            RegulatoryAgencyRepository regulatoryAgencyRepository,
            I18nService i18nService
    ) {
        this.bannerRepository = bannerRepository;
        this.announcementRepository = announcementRepository;
        this.articleRepository = articleRepository;
        this.systemConfigRepository = systemConfigRepository;
        this.regulatoryAgencyRepository = regulatoryAgencyRepository;
        this.i18nService = i18nService;
    }

    /**
     * 查询前台首页内容。只返回启用资源和可安全展示的系统配置，避免后台草稿或停用内容被用户看到。
     */
    @Transactional(readOnly = true)
    public HomeContentResponse homeContent() {
        return homeContent(null);
    }

    /**
     * 按语言查询前台首页内容。当前语言没有配置时回落默认语言，避免多语言切换后首页空白。
     */
    @Transactional(readOnly = true)
    public HomeContentResponse homeContent(String languageCode) {
        var resolvedLanguage = resolveContentLanguage(languageCode);
        return new HomeContentResponse(
                enabledBanners(resolvedLanguage),
                enabledAnnouncements(resolvedLanguage),
                enabledArticles(null, resolvedLanguage),
                siteConfig(),
                enabledRegulatoryAgencies()
        );
    }

    /**
     * 查询前台站点配置。只输出固定白名单字段，避免后台内部配置被误暴露给用户。
     */
    @Transactional(readOnly = true)
    public SiteConfigResponse siteConfig() {
        var configs = configMap();
        return new SiteConfigResponse(
                configs.get(SITE_NAME_KEY),
                configs.get(SITE_LOGO_URL_KEY),
                configs.get(CUSTOMER_SERVICE_URL_KEY),
                configs.get(COMPANY_NAME_KEY),
                configs.get(COMPANY_ADDRESS_KEY),
                configs.get(COMPANY_EMAIL_KEY),
                configs.get(COMPANY_INTRO_KEY),
                configs.get(COPYRIGHT_TEXT_KEY),
                parseLongConfig(configs.get(AGREEMENT_ARTICLE_ID_KEY)),
                parseLongConfig(configs.get(PRIVACY_ARTICLE_ID_KEY)),
                parseLongConfig(configs.get(ABOUT_ARTICLE_ID_KEY))
        );
    }

    /**
     * 查询前台启用轮播，首页轮播位按后台排序值稳定展示。
     */
    @Transactional(readOnly = true)
    public List<BannerResponse> enabledBanners() {
        return enabledBanners(resolveContentLanguage(null));
    }

    /**
     * 按语言查询前台启用轮播。目标语言没有轮播时回落默认语言，保证首页主视觉始终可展示。
     */
    @Transactional(readOnly = true)
    public List<BannerResponse> enabledBanners(String languageCode) {
        var resolvedLanguage = resolveContentLanguage(languageCode);
        var banners = bannerRepository.findByLanguageCodeAndEnabledTrueOrderBySortOrderAscIdDesc(resolvedLanguage);
        if (banners.isEmpty() && !resolvedLanguage.equals(i18nService.defaultLanguageCode())) {
            banners = bannerRepository.findByLanguageCodeAndEnabledTrueOrderBySortOrderAscIdDesc(i18nService.defaultLanguageCode());
        }
        return banners.stream()
                .map(this::toBannerResponse)
                .toList();
    }

    /**
     * 查询前台启用公告，首页通知栏按后台排序值滚动展示。
     */
    @Transactional(readOnly = true)
    public List<AnnouncementResponse> enabledAnnouncements() {
        return enabledAnnouncements(resolveContentLanguage(null));
    }

    /**
     * 按语言查询前台启用公告。目标语言没有公告时回落默认语言，避免通知栏无内容。
     */
    @Transactional(readOnly = true)
    public List<AnnouncementResponse> enabledAnnouncements(String languageCode) {
        var resolvedLanguage = resolveContentLanguage(languageCode);
        var announcements = announcementRepository.findByLanguageCodeAndEnabledTrueOrderBySortOrderAscIdDesc(resolvedLanguage);
        if (announcements.isEmpty() && !resolvedLanguage.equals(i18nService.defaultLanguageCode())) {
            announcements = announcementRepository.findByLanguageCodeAndEnabledTrueOrderBySortOrderAscIdDesc(i18nService.defaultLanguageCode());
        }
        return announcements.stream()
                .map(this::toAnnouncementResponse)
                .toList();
    }

    /**
     * 查询前台启用文章。传入分类时只返回该分类，用于帮助、协议和公司介绍入口分组。
     */
    @Transactional(readOnly = true)
    public List<ArticleResponse> enabledArticles(ContentArticleCategory category) {
        return enabledArticles(category, resolveContentLanguage(null));
    }

    /**
     * 按语言查询前台启用文章。目标语言缺文章时回落默认语言，保证协议和帮助入口不中断。
     */
    @Transactional(readOnly = true)
    public List<ArticleResponse> enabledArticles(ContentArticleCategory category, String languageCode) {
        var resolvedLanguage = resolveContentLanguage(languageCode);
        var articles = findEnabledArticlesByLanguage(category, resolvedLanguage);
        if (articles.isEmpty() && !resolvedLanguage.equals(i18nService.defaultLanguageCode())) {
            articles = findEnabledArticlesByLanguage(category, i18nService.defaultLanguageCode());
        }
        return articles.stream()
                .map(this::toArticleResponse)
                .toList();
    }

    /**
     * 查询后台全部轮播配置，包含停用资源，方便运营恢复或调整排序。
     */
    @Transactional(readOnly = true)
    public List<BannerResponse> adminBanners() {
        return adminBanners(null);
    }

    /**
     * 按语言查询后台轮播配置，语言筛选用于运营维护不同语言版本的首页入口。
     */
    @Transactional(readOnly = true)
    public List<BannerResponse> adminBanners(String languageCode) {
        var resolvedLanguage = i18nService.normalizeOptionalLanguageCode(languageCode);
        var banners = resolvedLanguage == null
                ? bannerRepository.findAllByOrderBySortOrderAscIdDesc()
                : bannerRepository.findByLanguageCodeOrderBySortOrderAscIdDesc(resolvedLanguage);
        return banners.stream()
                .map(this::toBannerResponse)
                .toList();
    }

    /**
     * 后台保存轮播。新增和编辑共用一套清洗逻辑，保证前台展示字段格式稳定。
     */
    @Transactional
    public BannerResponse saveBanner(Long id, SaveBannerRequest request) {
        var banner = id == null
                ? new ContentBanner()
                : bannerRepository.findById(id).orElseThrow(() -> new BusinessException("BANNER_NOT_FOUND", "轮播不存在"));
        fillBanner(banner, request);
        return toBannerResponse(bannerRepository.save(banner));
    }

    /**
     * 查询后台全部公告配置，包含停用公告，方便运营恢复历史通知。
     */
    @Transactional(readOnly = true)
    public List<AnnouncementResponse> adminAnnouncements() {
        return adminAnnouncements(null);
    }

    /**
     * 按语言查询后台公告配置，便于运营维护当前语言下的通知内容。
     */
    @Transactional(readOnly = true)
    public List<AnnouncementResponse> adminAnnouncements(String languageCode) {
        var resolvedLanguage = i18nService.normalizeOptionalLanguageCode(languageCode);
        var announcements = resolvedLanguage == null
                ? announcementRepository.findAllByOrderBySortOrderAscIdDesc()
                : announcementRepository.findByLanguageCodeOrderBySortOrderAscIdDesc(resolvedLanguage);
        return announcements.stream()
                .map(this::toAnnouncementResponse)
                .toList();
    }

    /**
     * 后台保存公告。公告启停由后端落库控制，前台只读取启用公告。
     */
    @Transactional
    public AnnouncementResponse saveAnnouncement(Long id, SaveAnnouncementRequest request) {
        var announcement = id == null
                ? new ContentAnnouncement()
                : announcementRepository.findById(id).orElseThrow(() -> new BusinessException("ANNOUNCEMENT_NOT_FOUND", "公告不存在"));
        fillAnnouncement(announcement, request);
        return toAnnouncementResponse(announcementRepository.save(announcement));
    }

    /**
     * 查询后台全部文章配置，包含停用文章，方便运营维护协议和帮助中心版本。
     */
    @Transactional(readOnly = true)
    public List<ArticleResponse> adminArticles() {
        return adminArticles(null);
    }

    /**
     * 按语言查询后台文章配置，协议、隐私和简介可按语言分别维护。
     */
    @Transactional(readOnly = true)
    public List<ArticleResponse> adminArticles(String languageCode) {
        var resolvedLanguage = i18nService.normalizeOptionalLanguageCode(languageCode);
        var articles = resolvedLanguage == null
                ? articleRepository.findAllByOrderBySortOrderAscIdDesc()
                : articleRepository.findByLanguageCodeOrderBySortOrderAscIdDesc(resolvedLanguage);
        return articles.stream()
                .map(this::toArticleResponse)
                .toList();
    }

    /**
     * 后台保存文章。文章分类和启停状态会影响前台内容入口展示范围。
     */
    @Transactional
    public ArticleResponse saveArticle(Long id, SaveArticleRequest request) {
        var article = id == null
                ? new ContentArticle()
                : articleRepository.findById(id).orElseThrow(() -> new BusinessException("ARTICLE_NOT_FOUND", "文章不存在"));
        fillArticle(article, request);
        return toArticleResponse(articleRepository.save(article));
    }

    /**
     * 查询后台全部系统配置。缺失配置会按默认白名单补齐，避免老库升级后后台表单缺项。
     */
    @Transactional
    public List<SystemConfigResponse> adminSystemConfigs() {
        ensureDefaultConfigs();
        return systemConfigRepository.findByConfigKeyIn(CONFIG_DESCRIPTIONS.keySet()).stream()
                .sorted((left, right) -> Integer.compare(configOrder(left.getConfigKey()), configOrder(right.getConfigKey())))
                .map(this::toSystemConfigResponse)
                .toList();
    }

    /**
     * 后台保存系统配置。只允许固定配置键写入，避免任意配置污染前台站点口径。
     */
    @Transactional
    public SystemConfigResponse saveSystemConfig(SaveSystemConfigRequest request) {
        var key = request.configKey().trim();
        if (!CONFIG_DESCRIPTIONS.containsKey(key)) {
            throw new BusinessException("SYSTEM_CONFIG_KEY_NOT_ALLOWED", "系统配置项不允许修改");
        }
        validateConfigValue(key, request.configValue());
        var config = systemConfigRepository.findByConfigKey(key).orElseGet(() -> createDefaultConfig(key));
        config.setConfigValue(cleanOptional(request.configValue()));
        config.setDescription(CONFIG_DESCRIPTIONS.get(key));
        return toSystemConfigResponse(systemConfigRepository.save(config));
    }

    /**
     * 查询前台启用监管机构，只返回后台确认开放的信息用于合规展示。
     */
    @Transactional(readOnly = true)
    public List<RegulatoryAgencyResponse> enabledRegulatoryAgencies() {
        return regulatoryAgencyRepository.findByEnabledTrueOrderBySortOrderAscIdDesc().stream()
                .map(this::toRegulatoryAgencyResponse)
                .toList();
    }

    /**
     * 查询后台全部监管机构配置，包含停用记录，方便运营恢复和调整展示顺序。
     */
    @Transactional(readOnly = true)
    public List<RegulatoryAgencyResponse> adminRegulatoryAgencies() {
        return regulatoryAgencyRepository.findAllByOrderBySortOrderAscIdDesc().stream()
                .map(this::toRegulatoryAgencyResponse)
                .toList();
    }

    /**
     * 后台保存监管机构配置。启停字段决定前台是否展示，停用不会删除历史配置。
     */
    @Transactional
    public RegulatoryAgencyResponse saveRegulatoryAgency(Long id, SaveRegulatoryAgencyRequest request) {
        var agency = id == null
                ? new RegulatoryAgency()
                : regulatoryAgencyRepository.findById(id)
                .orElseThrow(() -> new BusinessException("REGULATORY_AGENCY_NOT_FOUND", "监管机构不存在"));
        fillRegulatoryAgency(agency, request);
        return toRegulatoryAgencyResponse(regulatoryAgencyRepository.save(agency));
    }

    /**
     * 将后台轮播请求写入实体，统一清理空白和默认排序，避免脏内容直接曝光到首页。
     */
    private void fillBanner(ContentBanner banner, SaveBannerRequest request) {
        var languageCode = i18nService.normalizeLanguageCode(request.languageCode());
        i18nService.ensureLanguageExists(languageCode);
        banner.setLanguageCode(languageCode);
        banner.setTitle(request.title().trim());
        banner.setSubtitle(cleanOptional(request.subtitle()));
        banner.setImageUrl(cleanOptional(request.imageUrl()));
        banner.setLinkUrl(cleanOptional(request.linkUrl()));
        banner.setSortOrder(request.sortOrder());
        banner.setEnabled(request.enabled());
    }

    /**
     * 将后台公告请求写入实体，公告正文不能为空，保证前台通知栏点击后有有效内容。
     */
    private void fillAnnouncement(ContentAnnouncement announcement, SaveAnnouncementRequest request) {
        var languageCode = i18nService.normalizeLanguageCode(request.languageCode());
        i18nService.ensureLanguageExists(languageCode);
        announcement.setLanguageCode(languageCode);
        announcement.setTitle(request.title().trim());
        announcement.setContent(request.content().trim());
        announcement.setSortOrder(request.sortOrder());
        announcement.setEnabled(request.enabled());
    }

    /**
     * 将后台文章请求写入实体，分类决定前台入口位置，启停决定是否对用户开放。
     */
    private void fillArticle(ContentArticle article, SaveArticleRequest request) {
        var languageCode = i18nService.normalizeLanguageCode(request.languageCode());
        i18nService.ensureLanguageExists(languageCode);
        article.setLanguageCode(languageCode);
        article.setTitle(request.title().trim());
        article.setSummary(cleanOptional(request.summary()));
        article.setContent(request.content().trim());
        article.setCategory(request.category());
        article.setSortOrder(request.sortOrder());
        article.setEnabled(request.enabled());
    }

    /**
     * 将后台监管机构请求写入实体，统一清理链接和说明，避免空白内容进入前台合规区域。
     */
    private void fillRegulatoryAgency(RegulatoryAgency agency, SaveRegulatoryAgencyRequest request) {
        agency.setName(request.name().trim());
        agency.setDescription(cleanOptional(request.description()));
        agency.setLogoUrl(cleanOptional(request.logoUrl()));
        agency.setWebsiteUrl(cleanOptional(request.websiteUrl()));
        agency.setSortOrder(request.sortOrder());
        agency.setEnabled(request.enabled());
    }

    /**
     * 解析内容语言。用户请求语言必须是启用语言，否则回落默认语言，避免内容接口暴露停用语言。
     */
    private String resolveContentLanguage(String languageCode) {
        return i18nService.resolveEnabledLanguage(languageCode, i18nService.defaultLanguageCode());
    }

    /**
     * 按语言和分类查询启用文章，统一承载首页和文章列表的语言过滤口径。
     */
    private List<ContentArticle> findEnabledArticlesByLanguage(ContentArticleCategory category, String languageCode) {
        return category == null
                ? articleRepository.findByLanguageCodeAndEnabledTrueOrderBySortOrderAscIdDesc(languageCode)
                : articleRepository.findByLanguageCodeAndCategoryAndEnabledTrueOrderBySortOrderAscIdDesc(languageCode, category);
    }

    /**
     * 确保系统配置白名单在数据库中存在。老库升级后缺少的配置会按默认值补齐。
     */
    private void ensureDefaultConfigs() {
        var existingKeys = systemConfigRepository.findByConfigKeyIn(CONFIG_DESCRIPTIONS.keySet()).stream()
                .map(SystemConfig::getConfigKey)
                .collect(java.util.stream.Collectors.toSet());
        CONFIG_DESCRIPTIONS.keySet().stream()
                .filter(key -> !existingKeys.contains(key))
                .map(this::createDefaultConfig)
                .forEach(systemConfigRepository::save);
    }

    /**
     * 创建默认系统配置，默认值用于保证前台在后台未配置时仍有稳定展示内容。
     */
    private SystemConfig createDefaultConfig(String key) {
        var config = new SystemConfig();
        config.setConfigKey(key);
        config.setConfigValue(CONFIG_DEFAULTS.get(key));
        config.setDescription(CONFIG_DESCRIPTIONS.get(key));
        return config;
    }

    /**
     * 按配置键组装前台配置映射，缺失配置回落默认值，避免前台拿到空结构。
     */
    private Map<String, String> configMap() {
        var configs = new LinkedHashMap<>(CONFIG_DEFAULTS);
        systemConfigRepository.findByConfigKeyIn(CONFIG_DESCRIPTIONS.keySet()).forEach(config ->
                configs.put(config.getConfigKey(), config.getConfigValue())
        );
        return configs;
    }

    /**
     * 校验系统配置值。文章入口配置必须是数字 ID，避免前台根据错误入口打开无效内容。
     */
    private void validateConfigValue(String key, String value) {
        if (Set.of(AGREEMENT_ARTICLE_ID_KEY, PRIVACY_ARTICLE_ID_KEY, ABOUT_ARTICLE_ID_KEY).contains(key)
                && value != null && !value.isBlank()) {
            parseLongConfig(value);
        }
    }

    /**
     * 将文章 ID 配置转换为数字。空值代表不指定固定入口，前台可继续展示文章列表。
     */
    private Long parseLongConfig(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException exception) {
            throw new BusinessException("SYSTEM_CONFIG_VALUE_INVALID", "协议入口文章 ID 必须是数字");
        }
    }

    /**
     * 获取配置键排序位置，后台列表按固定白名单顺序展示，便于运营识别配置层级。
     */
    private int configOrder(String key) {
        var index = 0;
        for (var configKey : CONFIG_DESCRIPTIONS.keySet()) {
            if (configKey.equals(key)) {
                return index;
            }
            index++;
        }
        return Integer.MAX_VALUE;
    }

    /**
     * 清理可选文本字段，空字符串统一存为空值，避免前台展示无意义空白内容。
     */
    private String cleanOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    /**
     * 将轮播实体转换为响应模型，保持前台和后台字段口径一致。
     */
    private BannerResponse toBannerResponse(ContentBanner banner) {
        return new BannerResponse(
                banner.getId(),
                banner.getLanguageCode(),
                banner.getTitle(),
                banner.getSubtitle(),
                banner.getImageUrl(),
                banner.getLinkUrl(),
                banner.getSortOrder(),
                banner.getEnabled(),
                banner.getCreatedAt()
        );
    }

    /**
     * 将公告实体转换为响应模型，保持前台通知栏和后台列表读取同一份内容。
     */
    private AnnouncementResponse toAnnouncementResponse(ContentAnnouncement announcement) {
        return new AnnouncementResponse(
                announcement.getId(),
                announcement.getLanguageCode(),
                announcement.getTitle(),
                announcement.getContent(),
                announcement.getSortOrder(),
                announcement.getEnabled(),
                announcement.getCreatedAt()
        );
    }

    /**
     * 将文章实体转换为响应模型，保持帮助、协议和公司内容展示口径一致。
     */
    private ArticleResponse toArticleResponse(ContentArticle article) {
        return new ArticleResponse(
                article.getId(),
                article.getLanguageCode(),
                article.getTitle(),
                article.getSummary(),
                article.getContent(),
                article.getCategory(),
                article.getSortOrder(),
                article.getEnabled(),
                article.getCreatedAt()
        );
    }

    /**
     * 将系统配置实体转换为后台响应模型，保持配置键、配置值和说明同步展示。
     */
    private SystemConfigResponse toSystemConfigResponse(SystemConfig config) {
        return new SystemConfigResponse(
                config.getConfigKey(),
                config.getConfigValue(),
                config.getDescription()
        );
    }

    /**
     * 将监管机构实体转换为响应模型，保持前台和后台读取字段一致。
     */
    private RegulatoryAgencyResponse toRegulatoryAgencyResponse(RegulatoryAgency agency) {
        return new RegulatoryAgencyResponse(
                agency.getId(),
                agency.getName(),
                agency.getDescription(),
                agency.getLogoUrl(),
                agency.getWebsiteUrl(),
                agency.getSortOrder(),
                agency.getEnabled(),
                agency.getCreatedAt()
        );
    }

    /**
     * 构造有序映射，固定配置列表依赖插入顺序保证后台展示顺序稳定。
     */
    private static Map<String, String> orderedMap(String... values) {
        var map = new LinkedHashMap<String, String>();
        for (var index = 0; index < values.length; index += 2) {
            map.put(values[index], values[index + 1]);
        }
        return Collections.unmodifiableMap(map);
    }
}
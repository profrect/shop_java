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
    private static final String SYSTEM_PLAY_MODE_KEY = "system_play_mode";
    private static final String CURRENCY_UNIT_KEY = "currency_unit";
    private static final String CURRENCY_SYMBOL_KEY = "currency_symbol";
    private static final String CURRENCY_DECIMAL_PLACES_KEY = "currency_decimal_places";
    private static final String HOME_LOGIN_REQUIRED_KEY = "home_login_required";
    private static final String HOME_PROXY_BUTTON_ENABLED_KEY = "home_proxy_button_enabled";
    private static final String HOME_INVITE_BUTTON_ENABLED_KEY = "home_invite_button_enabled";
    private static final String HOME_FORCE_NOTICE_ENABLED_KEY = "home_force_notice_enabled";
    private static final String HOME_VIDEO_ENABLED_KEY = "home_video_enabled";
    private static final String HOME_VIDEO_URL_KEY = "home_video_url";
    private static final String WHITEPAPER_URL_KEY = "whitepaper_url";
    private static final String DOWNLOAD_PAGE_ENABLED_KEY = "download_page_enabled";
    private static final String ANNOUNCEMENT_FREQUENCY_KEY = "announcement_frequency";
    private static final String WITHDRAW_ENABLED_KEY = "withdraw_enabled";
    private static final String WITHDRAW_MIN_AMOUNT_KEY = "withdraw_min_amount";
    private static final String WITHDRAW_MAX_AMOUNT_KEY = "withdraw_max_amount";
    private static final String WITHDRAW_FEE_PERCENT_KEY = "withdraw_fee_percent";
    private static final String WITHDRAW_FEE_FIXED_KEY = "withdraw_fee_fixed";
    private static final String WITHDRAW_DAILY_COUNT_KEY = "withdraw_daily_count";
    private static final String AUTO_WITHDRAW_ENABLED_KEY = "auto_withdraw_enabled";
    private static final String WITHDRAW_ACCOUNT_TYPE_KEY = "withdraw_account_type";
    private static final String WITHDRAW_ACCOUNT_ADDRESS_KEY = "withdraw_account_address";
    private static final String RECHARGE_BONUS_ENABLED_KEY = "recharge_bonus_enabled";
    private static final String FIRST_RECHARGE_BONUS_PERCENT_KEY = "first_recharge_bonus_percent";
    private static final String AGAIN_RECHARGE_BONUS_PERCENT_KEY = "again_recharge_bonus_percent";
    private static final String TEAM_RECHARGE_BONUS_PERCENT_KEY = "team_recharge_bonus_percent";
    private static final String INVESTMENT_YIELD_DISPLAY_TYPE_KEY = "investment_yield_display_type";
    private static final String INVESTMENT_DIVIDEND_DISPLAY_TYPE_KEY = "investment_dividend_display_type";
    private static final String SALESMARTLY_SRC_URL_KEY = "salesmartly_src_url";
    private static final String FLOATING_SERVICE_ICON_URL_KEY = "floating_service_icon_url";
    private static final String REGISTER_MESSAGE_ENABLED_KEY = "register_message_enabled";
    private static final String DOMAIN_COMPLAINT_GUIDE_URL_KEY = "domain_complaint_guide_url";
    private static final String SYSTEM_PLAY_MODE_VIP_TASK = "VIP_TASK";
    private static final String SYSTEM_PLAY_MODE_INVESTMENT_PROJECT = "INVESTMENT_PROJECT";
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
            ABOUT_ARTICLE_ID_KEY, "公司简介文章 ID",
            SYSTEM_PLAY_MODE_KEY, "系统玩法",
            CURRENCY_UNIT_KEY, "系统货币单位",
            CURRENCY_SYMBOL_KEY, "系统货币符号",
            CURRENCY_DECIMAL_PLACES_KEY, "货币小数显示位数",
            HOME_LOGIN_REQUIRED_KEY, "首页是否需要登录",
            HOME_PROXY_BUTTON_ENABLED_KEY, "首页代理合作按钮",
            HOME_INVITE_BUTTON_ENABLED_KEY, "首页邀请朋友按钮",
            HOME_FORCE_NOTICE_ENABLED_KEY, "首页强制弹窗公告",
            HOME_VIDEO_ENABLED_KEY, "首页是否展示视频",
            HOME_VIDEO_URL_KEY, "首页视频地址",
            WHITEPAPER_URL_KEY, "白皮书地址",
            DOWNLOAD_PAGE_ENABLED_KEY, "是否显示下载页",
            ANNOUNCEMENT_FREQUENCY_KEY, "系统公告频率",
            WITHDRAW_ENABLED_KEY, "提现开关",
            WITHDRAW_MIN_AMOUNT_KEY, "最小提现金额",
            WITHDRAW_MAX_AMOUNT_KEY, "最大提现金额，0 表示不限",
            WITHDRAW_FEE_PERCENT_KEY, "提现手续费百分比",
            WITHDRAW_FEE_FIXED_KEY, "提现固定手续费",
            WITHDRAW_DAILY_COUNT_KEY, "每日提现次数限制，0 表示不限",
            AUTO_WITHDRAW_ENABLED_KEY, "自动出款开关",
            WITHDRAW_ACCOUNT_TYPE_KEY, "出款账户类型",
            WITHDRAW_ACCOUNT_ADDRESS_KEY, "出款账户地址",
            RECHARGE_BONUS_ENABLED_KEY, "充值赠送开关",
            FIRST_RECHARGE_BONUS_PERCENT_KEY, "首充赠送百分比",
            AGAIN_RECHARGE_BONUS_PERCENT_KEY, "复充赠送百分比",
            TEAM_RECHARGE_BONUS_PERCENT_KEY, "团队充值奖励百分比",
            INVESTMENT_YIELD_DISPLAY_TYPE_KEY, "投资收益率显示类型",
            INVESTMENT_DIVIDEND_DISPLAY_TYPE_KEY, "投资派息显示类型",
            SALESMARTLY_SRC_URL_KEY, "Salesmartly 聊天插件地址",
            FLOATING_SERVICE_ICON_URL_KEY, "悬浮客服图标地址",
            REGISTER_MESSAGE_ENABLED_KEY, "注册站内信开关",
            DOMAIN_COMPLAINT_GUIDE_URL_KEY, "域名申诉教程地址"
    );
    private static final Map<String, String> CONFIG_DEFAULTS = orderedMap(
            SITE_NAME_KEY, "任务商城",
            SITE_LOGO_URL_KEY, "",
            CUSTOMER_SERVICE_URL_KEY, "",
            COMPANY_NAME_KEY, "Task Mall",
            COMPANY_ADDRESS_KEY, "",
            COMPANY_EMAIL_KEY, "",
            COMPANY_INTRO_KEY, "平台围绕任务、会员、钱包和团队返佣构建完整运营闭环。",
            COPYRIGHT_TEXT_KEY, "© Task Mall",
            AGREEMENT_ARTICLE_ID_KEY, "",
            PRIVACY_ARTICLE_ID_KEY, "",
            ABOUT_ARTICLE_ID_KEY, "",
            SYSTEM_PLAY_MODE_KEY, SYSTEM_PLAY_MODE_VIP_TASK,
            CURRENCY_UNIT_KEY, "USDT",
            CURRENCY_SYMBOL_KEY, "$",
            CURRENCY_DECIMAL_PLACES_KEY, "8",
            HOME_LOGIN_REQUIRED_KEY, "false",
            HOME_PROXY_BUTTON_ENABLED_KEY, "true",
            HOME_INVITE_BUTTON_ENABLED_KEY, "true",
            HOME_FORCE_NOTICE_ENABLED_KEY, "false",
            HOME_VIDEO_ENABLED_KEY, "false",
            HOME_VIDEO_URL_KEY, "",
            WHITEPAPER_URL_KEY, "",
            DOWNLOAD_PAGE_ENABLED_KEY, "false",
            ANNOUNCEMENT_FREQUENCY_KEY, "once_per_day",
            WITHDRAW_ENABLED_KEY, "true",
            WITHDRAW_MIN_AMOUNT_KEY, "0",
            WITHDRAW_MAX_AMOUNT_KEY, "0",
            WITHDRAW_FEE_PERCENT_KEY, "0",
            WITHDRAW_FEE_FIXED_KEY, "0",
            WITHDRAW_DAILY_COUNT_KEY, "0",
            AUTO_WITHDRAW_ENABLED_KEY, "false",
            WITHDRAW_ACCOUNT_TYPE_KEY, "USDT",
            WITHDRAW_ACCOUNT_ADDRESS_KEY, "",
            RECHARGE_BONUS_ENABLED_KEY, "false",
            FIRST_RECHARGE_BONUS_PERCENT_KEY, "0",
            AGAIN_RECHARGE_BONUS_PERCENT_KEY, "0",
            TEAM_RECHARGE_BONUS_PERCENT_KEY, "0",
            INVESTMENT_YIELD_DISPLAY_TYPE_KEY, "DAILY_RATE",
            INVESTMENT_DIVIDEND_DISPLAY_TYPE_KEY, "AFTER_REVIEW",
            SALESMARTLY_SRC_URL_KEY, "",
            FLOATING_SERVICE_ICON_URL_KEY, "",
            REGISTER_MESSAGE_ENABLED_KEY, "false",
            DOMAIN_COMPLAINT_GUIDE_URL_KEY, ""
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
                parseLongConfig(configs.get(ABOUT_ARTICLE_ID_KEY)),
                normalizeSystemPlayMode(configs.get(SYSTEM_PLAY_MODE_KEY)),
                configs.get(CURRENCY_UNIT_KEY),
                configs.get(CURRENCY_SYMBOL_KEY),
                parseIntegerConfig(configs.get(CURRENCY_DECIMAL_PLACES_KEY), 8),
                parseBooleanConfig(configs.get(HOME_LOGIN_REQUIRED_KEY)),
                parseBooleanConfig(configs.get(HOME_PROXY_BUTTON_ENABLED_KEY)),
                parseBooleanConfig(configs.get(HOME_INVITE_BUTTON_ENABLED_KEY)),
                parseBooleanConfig(configs.get(HOME_FORCE_NOTICE_ENABLED_KEY)),
                parseBooleanConfig(configs.get(HOME_VIDEO_ENABLED_KEY)),
                configs.get(HOME_VIDEO_URL_KEY),
                configs.get(WHITEPAPER_URL_KEY),
                parseBooleanConfig(configs.get(DOWNLOAD_PAGE_ENABLED_KEY)),
                configs.get(ANNOUNCEMENT_FREQUENCY_KEY),
                parseBooleanConfig(configs.get(WITHDRAW_ENABLED_KEY)),
                configs.get(WITHDRAW_MIN_AMOUNT_KEY),
                configs.get(WITHDRAW_MAX_AMOUNT_KEY),
                configs.get(WITHDRAW_FEE_PERCENT_KEY),
                configs.get(WITHDRAW_FEE_FIXED_KEY),
                parseIntegerConfig(configs.get(WITHDRAW_DAILY_COUNT_KEY), 0),
                parseBooleanConfig(configs.get(AUTO_WITHDRAW_ENABLED_KEY)),
                configs.get(WITHDRAW_ACCOUNT_TYPE_KEY),
                parseBooleanConfig(configs.get(RECHARGE_BONUS_ENABLED_KEY)),
                configs.get(FIRST_RECHARGE_BONUS_PERCENT_KEY),
                configs.get(AGAIN_RECHARGE_BONUS_PERCENT_KEY),
                configs.get(TEAM_RECHARGE_BONUS_PERCENT_KEY),
                configs.get(INVESTMENT_YIELD_DISPLAY_TYPE_KEY),
                configs.get(INVESTMENT_DIVIDEND_DISPLAY_TYPE_KEY),
                configs.get(SALESMARTLY_SRC_URL_KEY),
                configs.get(FLOATING_SERVICE_ICON_URL_KEY),
                parseBooleanConfig(configs.get(REGISTER_MESSAGE_ENABLED_KEY)),
                configs.get(DOMAIN_COMPLAINT_GUIDE_URL_KEY)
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
        config.setConfigValue(normalizeConfigValue(request.configValue()));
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
     * 校验系统配置值。文章入口配置必须是数字 ID，开关和金额类配置必须保持可解析。
     */
    private void validateConfigValue(String key, String value) {
        if (Set.of(AGREEMENT_ARTICLE_ID_KEY, PRIVACY_ARTICLE_ID_KEY, ABOUT_ARTICLE_ID_KEY).contains(key)
                && value != null && !value.isBlank()) {
            parseLongConfig(value);
        }
        if (SYSTEM_PLAY_MODE_KEY.equals(key)) {
            normalizeSystemPlayMode(value);
        }
        if (booleanConfigKeys().contains(key)) {
            parseBooleanConfig(value);
        }
        if (Set.of(CURRENCY_DECIMAL_PLACES_KEY, WITHDRAW_DAILY_COUNT_KEY).contains(key)) {
            parseIntegerConfig(value, 0);
        }
        if (Set.of(WITHDRAW_MIN_AMOUNT_KEY, WITHDRAW_MAX_AMOUNT_KEY, WITHDRAW_FEE_PERCENT_KEY, WITHDRAW_FEE_FIXED_KEY,
                FIRST_RECHARGE_BONUS_PERCENT_KEY, AGAIN_RECHARGE_BONUS_PERCENT_KEY, TEAM_RECHARGE_BONUS_PERCENT_KEY).contains(key)) {
            parseDecimalConfig(value);
        }
        if (INVESTMENT_YIELD_DISPLAY_TYPE_KEY.equals(key)) {
            normalizeChoice(value, Set.of("DAILY_RATE", "TOTAL_RATE", "FIXED"), "投资收益率显示类型无效");
        }
        if (INVESTMENT_DIVIDEND_DISPLAY_TYPE_KEY.equals(key)) {
            normalizeChoice(value, Set.of("AFTER_REVIEW", "DAILY", "MATURITY"), "投资派息显示类型无效");
        }
    }

    /**
     * 规范化系统玩法配置，避免后台写入未知模式导致前台展示口径分裂。
     */
    private String normalizeSystemPlayMode(String value) {
        var mode = value == null || value.isBlank() ? SYSTEM_PLAY_MODE_VIP_TASK : value.trim();
        if (!Set.of(SYSTEM_PLAY_MODE_VIP_TASK, SYSTEM_PLAY_MODE_INVESTMENT_PROJECT).contains(mode)) {
            throw new BusinessException("SYSTEM_PLAY_MODE_INVALID", "系统玩法只能选择升级 VIP 做任务或投资项目");
        }
        return mode;
    }

    /**
     * 将配置值按布尔开关解析，后台只能保存 true 或 false，避免前台出现模糊状态。
     */
    private Boolean parseBooleanConfig(String value) {
        var normalized = value == null || value.isBlank() ? "false" : value.trim().toLowerCase(java.util.Locale.ROOT);
        if (!Set.of("true", "false").contains(normalized)) {
            throw new BusinessException("SYSTEM_CONFIG_BOOLEAN_INVALID", "开关配置只能填写 true 或 false");
        }
        return Boolean.parseBoolean(normalized);
    }

    /**
     * 将配置值按整数解析，空值回落默认值，避免前台展示空数字。
     */
    private Integer parseIntegerConfig(String value, int fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException exception) {
            throw new BusinessException("SYSTEM_CONFIG_INTEGER_INVALID", "数字配置必须是整数");
        }
    }

    /**
     * 校验金额和比例类配置能被解析为非负数。
     */
    private void parseDecimalConfig(String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        try {
            if (new java.math.BigDecimal(value.trim()).compareTo(java.math.BigDecimal.ZERO) < 0) {
                throw new BusinessException("SYSTEM_CONFIG_DECIMAL_INVALID", "金额或比例配置不能小于 0");
            }
        } catch (NumberFormatException exception) {
            throw new BusinessException("SYSTEM_CONFIG_DECIMAL_INVALID", "金额或比例配置必须是数字");
        }
    }

    /**
     * 校验配置枚举值，空值保留给默认值回落，不写入未知枚举。
     */
    private String normalizeChoice(String value, Set<String> candidates, String message) {
        if (value == null || value.isBlank()) {
            return null;
        }
        var normalized = value.trim();
        if (!candidates.contains(normalized)) {
            throw new BusinessException("SYSTEM_CONFIG_CHOICE_INVALID", message);
        }
        return normalized;
    }

    /**
     * 返回布尔开关键集合，后台保存和前台读取共用同一解析口径。
     */
    private Set<String> booleanConfigKeys() {
        return Set.of(
                HOME_LOGIN_REQUIRED_KEY,
                HOME_PROXY_BUTTON_ENABLED_KEY,
                HOME_INVITE_BUTTON_ENABLED_KEY,
                HOME_FORCE_NOTICE_ENABLED_KEY,
                HOME_VIDEO_ENABLED_KEY,
                DOWNLOAD_PAGE_ENABLED_KEY,
                WITHDRAW_ENABLED_KEY,
                AUTO_WITHDRAW_ENABLED_KEY,
                RECHARGE_BONUS_ENABLED_KEY,
                REGISTER_MESSAGE_ENABLED_KEY
        );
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
     * 清理系统配置值，数据库配置值不允许 NULL，空白配置统一存为空字符串。
     */
    private String normalizeConfigValue(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return value.trim();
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
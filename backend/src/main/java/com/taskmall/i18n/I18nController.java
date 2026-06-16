package com.taskmall.i18n;

import com.taskmall.common.ApiResponse;
import com.taskmall.security.SecurityContext;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 多语言接口入口，提供前台语言资源读取和后台语言、文案维护能力。
 */
@RestController
@RequestMapping("/i18n")
public class I18nController {

    private final I18nService i18nService;

    /**
     * 注入多语言服务，控制器只负责前台公开入口和后台管理入口的路径编排。
     */
    public I18nController(I18nService i18nService) {
        this.i18nService = i18nService;
    }

    /**
     * 前台查询启用语言列表，语言切换器只展示后台确认开放的语言。
     */
    @GetMapping("/languages")
    public ApiResponse<List<I18nLanguageResponse>> languages() {
        return ApiResponse.ok(i18nService.enabledLanguages());
    }

    /**
     * 前台读取指定语言资源，缺失语言或缺失文案会回落默认语言，避免页面固定入口空白。
     */
    @GetMapping("/bundle")
    public ApiResponse<I18nBundleResponse> bundle(@RequestParam(required = false) String language) {
        return ApiResponse.ok(i18nService.bundle(language));
    }

    /**
     * 后台查询全部语言配置，包含停用语言，方便运营恢复和调整顺序。
     */
    @GetMapping("/admin/languages")
    public ApiResponse<List<I18nLanguageResponse>> adminLanguages() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(i18nService.adminLanguages());
    }

    /**
     * 后台新增语言配置，新增后是否前台可切换由 enabled 字段控制。
     */
    @PostMapping("/admin/languages")
    public ApiResponse<I18nLanguageResponse> createLanguage(@Valid @RequestBody SaveI18nLanguageRequest request) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(i18nService.saveLanguage(null, request));
    }

    /**
     * 后台更新语言配置，默认语言切换会影响内容和文案回落口径。
     */
    @PutMapping("/admin/languages/{languageId}")
    public ApiResponse<I18nLanguageResponse> updateLanguage(
            @PathVariable Long languageId,
            @Valid @RequestBody SaveI18nLanguageRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(i18nService.saveLanguage(languageId, request));
    }

    /**
     * 后台查询全部多语言文案，固定入口和提示语在这里集中维护。
     */
    @GetMapping("/admin/messages")
    public ApiResponse<List<I18nMessageResponse>> adminMessages() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(i18nService.adminMessages());
    }

    /**
     * 后台新增或覆盖文案，语言编码和文案键共同决定唯一业务位置。
     */
    @PostMapping("/admin/messages")
    public ApiResponse<I18nMessageResponse> createMessage(@Valid @RequestBody SaveI18nMessageRequest request) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(i18nService.saveMessage(null, request));
    }

    /**
     * 后台更新文案，更新后前台下次加载资源时生效。
     */
    @PutMapping("/admin/messages/{messageId}")
    public ApiResponse<I18nMessageResponse> updateMessage(
            @PathVariable Long messageId,
            @Valid @RequestBody SaveI18nMessageRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(i18nService.saveMessage(messageId, request));
    }
}
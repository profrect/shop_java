package com.taskmall.i18n;

import java.util.Map;

/**
 * 前台多语言资源响应模型，包含当前语言、默认语言、可切换语言和扁平文案资源。
 */
public record I18nBundleResponse(
        String languageCode,
        String defaultLanguageCode,
        Map<String, String> messages,
        java.util.List<I18nLanguageResponse> languages
) {
}
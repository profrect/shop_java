package com.taskmall.i18n;

import java.time.Instant;

/**
 * 语言配置响应模型，前台切换器和后台语言列表共用同一结构。
 */
public record I18nLanguageResponse(
        Long id,
        String code,
        String name,
        String nativeName,
        Boolean enabled,
        Boolean defaultLanguage,
        Integer sortOrder,
        Instant createdAt,
        Instant updatedAt
) {
}
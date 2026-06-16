package com.taskmall.i18n;

import java.time.Instant;

/**
 * 多语言文案响应模型，后台维护列表使用它展示每个语言下的文案键和值。
 */
public record I18nMessageResponse(
        Long id,
        String languageCode,
        String messageKey,
        String messageValue,
        String description,
        Instant createdAt,
        Instant updatedAt
) {
}
package com.taskmall.i18n;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 后台保存多语言文案的请求体，文案键稳定、文案值按语言分别维护。
 */
public record SaveI18nMessageRequest(
        @NotBlank @Size(max = 16) String languageCode,
        @NotBlank @Size(max = 128) String messageKey,
        @NotBlank @Size(max = 10000) String messageValue,
        @Size(max = 255) String description
) {
}
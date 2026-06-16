package com.taskmall.i18n;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 后台保存语言配置的请求体，运营通过它控制前台可切换语言范围。
 */
public record SaveI18nLanguageRequest(
        @NotBlank @Size(max = 16) @Pattern(regexp = "^[a-z]{2}(-[A-Z]{2})?$") String code,
        @NotBlank @Size(max = 64) String name,
        @NotBlank @Size(max = 64) String nativeName,
        @NotNull Boolean enabled,
        @NotNull Boolean defaultLanguage,
        @NotNull @Min(0) Integer sortOrder
) {
}
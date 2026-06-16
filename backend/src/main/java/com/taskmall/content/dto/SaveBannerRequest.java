package com.taskmall.content.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 后台保存首页轮播的请求体，运营通过它维护首页主推入口。
 */
public record SaveBannerRequest(
        @NotBlank @Size(max = 16) String languageCode,
        @NotBlank @Size(max = 128) String title,
        @Size(max = 255) String subtitle,
        @Size(max = 512) String imageUrl,
        @Size(max = 512) String linkUrl,
        @NotNull @Min(0) Integer sortOrder,
        @NotNull Boolean enabled
) {
}
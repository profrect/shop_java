package com.taskmall.content.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 后台保存监管机构的请求体，运营通过它维护前台合规展示内容。
 */
public record SaveRegulatoryAgencyRequest(
        @NotBlank @Size(max = 128) String name,
        @Size(max = 500) String description,
        @Size(max = 512) String logoUrl,
        @Size(max = 512) String websiteUrl,
        @NotNull @Min(0) Integer sortOrder,
        @NotNull Boolean enabled
) {
}
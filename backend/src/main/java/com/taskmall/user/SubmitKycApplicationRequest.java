package com.taskmall.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 用户提交实名材料的请求体，材料地址由前端或后续上传模块产生后提交保存。
 */
public record SubmitKycApplicationRequest(
        @NotBlank @Size(max = 64) String realName,
        @NotNull KycDocumentType documentType,
        @NotBlank @Size(max = 96) String documentNo,
        @NotBlank @Size(max = 512) String frontImageUrl,
        @Size(max = 512) String backImageUrl,
        @Size(max = 512) String holdImageUrl
) {
}
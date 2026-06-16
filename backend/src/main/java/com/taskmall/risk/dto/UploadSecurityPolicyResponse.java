package com.taskmall.risk.dto;

import com.taskmall.risk.UploadSecurityPolicy;

import java.time.Instant;

/**
 * 上传安全策略响应，后台用于展示大小、扩展名和 MIME 白名单边界。
 */
public record UploadSecurityPolicyResponse(
        Long id,
        String policyCode,
        String name,
        Integer maxFileSizeMb,
        String allowedExtensions,
        String allowedMimeTypes,
        Boolean enabled,
        String remark,
        Instant updatedAt
) {
    /**
     * 从实体转换为响应，上传入口后续只按编码读取启用策略。
     */
    public static UploadSecurityPolicyResponse from(UploadSecurityPolicy policy) {
        return new UploadSecurityPolicyResponse(
                policy.getId(),
                policy.getPolicyCode(),
                policy.getName(),
                policy.getMaxFileSizeMb(),
                policy.getAllowedExtensions(),
                policy.getAllowedMimeTypes(),
                policy.getEnabled(),
                policy.getRemark(),
                policy.getUpdatedAt()
        );
    }
}
package com.taskmall.user;

import jakarta.validation.constraints.NotNull;

public record UpdateKycStatusRequest(
        @NotNull KycStatus status
) {
    /**
     * 后台实名审核请求必须明确给出目标状态，避免审核动作被空值或非法状态绕过。
     */
    public UpdateKycStatusRequest {
    }
}
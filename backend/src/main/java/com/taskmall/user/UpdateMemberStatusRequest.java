package com.taskmall.user;

import jakarta.validation.constraints.NotNull;

public record UpdateMemberStatusRequest(
        @NotNull UserStatus status
) {
    /**
     * 后台会员状态更新请求只允许传入明确状态，避免空值导致账号状态被误写。
     */
    public UpdateMemberStatusRequest {
    }
}
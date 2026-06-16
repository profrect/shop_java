package com.taskmall.security;

import com.taskmall.user.UserRole;

/**
 * 已认证用户在请求线程和 JWT 中携带的最小身份信息，后台权限判断依赖 role 而不是前端入口。
 */
public record AuthUser(
        Long id,
        String account,
        UserRole role
) {
}
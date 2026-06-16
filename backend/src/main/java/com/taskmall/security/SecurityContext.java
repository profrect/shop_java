package com.taskmall.security;

import com.taskmall.user.UserRole;

import java.util.Optional;

public final class SecurityContext {

    /**
     * 当前请求线程内的登录用户。过滤器会在请求结束时清理，避免线程复用导致串号。
     */
    private static final ThreadLocal<AuthUser> CURRENT = new ThreadLocal<>();

    /**
     * 工具类不允许实例化，所有访问都必须通过静态入口完成。
     */
    private SecurityContext() {
    }

    /**
     * 写入当前请求的认证用户，后续业务接口不用重复解析 JWT。
     */
    public static void set(AuthUser user) {
        CURRENT.set(user);
    }

    /**
     * 读取当前登录用户。公开接口可用它兼容游客态，敏感接口应使用 requireUser。
     */
    public static Optional<AuthUser> current() {
        return Optional.ofNullable(CURRENT.get());
    }

    /**
     * 强制要求登录用户。资金、任务领取和会员升级等敏感操作都应走这个入口。
     */
    public static AuthUser requireUser() {
        return current().orElseThrow(() -> new UnauthorizedException("请先登录"));
    }

    /**
     * 强制要求管理员身份。后台审核、资金订单、会员状态和运营配置都必须走这个入口收口权限边界。
     */
    public static AuthUser requireAdmin() {
        var user = requireUser();
        if (user.role() != UserRole.ADMIN) {
            throw new ForbiddenException("需要管理员权限");
        }
        return user;
    }

    /**
     * 清理请求线程上的登录态，防止容器线程复用时把上一位用户带到下一次请求。
     */
    public static void clear() {
        CURRENT.remove();
    }
}
package com.taskmall.securityaccount;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

/**
 * 请求来源解析器。账号安全和登录日志共用它，保证 IP、浏览器标识的裁剪口径一致。
 */
@Component
public class RequestFingerprintResolver {

    /**
     * 构造登录日志上下文，认证服务只关心来源数据，不直接依赖 Servlet API 细节。
     */
    public LoginAuditContext loginContext(HttpServletRequest request) {
        return new LoginAuditContext(resolveIpAddress(request), trim(request.getHeader("User-Agent"), 512));
    }

    /**
     * 解析客户端 IP。优先使用代理传递的原始地址，方便后续风控基于真实来源判断。
     */
    public String resolveIpAddress(HttpServletRequest request) {
        var forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return trim(forwardedFor.split(",")[0].trim(), 64);
        }
        var realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return trim(realIp.trim(), 64);
        }
        return trim(request.getRemoteAddr(), 64);
    }

    /**
     * 解析浏览器标识，裁剪长度避免异常请求头导致安全日志写入失败。
     */
    public String resolveUserAgent(HttpServletRequest request) {
        return trim(request.getHeader("User-Agent"), 512);
    }

    /**
     * 裁剪可选字段，空白字符串统一转为空值，避免安全日志和申请记录中混入无意义空白。
     */
    private String trim(String value, int maxLength) {
        if (value == null || value.isBlank()) {
            return null;
        }
        var trimmed = value.trim();
        return trimmed.length() <= maxLength ? trimmed : trimmed.substring(0, maxLength);
    }
}
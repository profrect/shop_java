package com.taskmall.risk;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskmall.common.ApiResponse;
import com.taskmall.security.SecurityContext;
import com.taskmall.securityaccount.RequestFingerprintResolver;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 请求级风控过滤器，在 JWT 解析后、后台 RBAC 前执行 IP 黑白名单和限流策略。
 */
@Component
public class RiskControlFilter extends OncePerRequestFilter {

    private final RiskControlService riskControlService;
    private final RequestFingerprintResolver fingerprintResolver;
    private final ObjectMapper objectMapper;

    /**
     * 注入风控服务、来源解析器和 JSON 序列化器，拦截结果统一返回 API 响应结构。
     */
    public RiskControlFilter(
            RiskControlService riskControlService,
            RequestFingerprintResolver fingerprintResolver,
            ObjectMapper objectMapper
    ) {
        this.riskControlService = riskControlService;
        this.fingerprintResolver = fingerprintResolver;
        this.objectMapper = objectMapper;
    }

    /**
     * 每个请求只执行一次风控判断。OPTIONS 和健康检查放行，避免跨域预检和运维探活被业务限流误伤。
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        if (shouldSkip(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        var result = riskControlService.checkRequest(buildContext(request));
        if (result.blocked()) {
            writeBlocked(response, result);
            return;
        }
        filterChain.doFilter(request, response);
    }

    /**
     * 构造风控上下文。登录用户来自 JWT 线程上下文，游客请求只按 IP 维度限流。
     */
    private RiskRequestContext buildContext(HttpServletRequest request) {
        var currentUser = SecurityContext.current().orElse(null);
        var path = request.getServletPath();
        return new RiskRequestContext(
                fingerprintResolver.resolveIpAddress(request),
                currentUser == null ? null : currentUser.id(),
                currentUser == null ? null : currentUser.account(),
                request.getMethod(),
                path,
                resolveScope(path)
        );
    }

    /**
     * 判断请求作用域，后台管理接口独立标记，避免后台风控规则和前台规则互相污染。
     */
    private RiskScope resolveScope(String path) {
        if (path != null && (path.endsWith("/admin") || path.contains("/admin/"))) {
            return RiskScope.ADMIN;
        }
        return RiskScope.FRONTEND;
    }

    /**
     * 跳过不应进入风控的基础请求，健康检查和预检请求不属于业务访问。
     */
    private boolean shouldSkip(HttpServletRequest request) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        var path = request.getServletPath();
        return path != null && (path.startsWith("/actuator/health") || "/system/health".equals(path));
    }

    /**
     * 写出风控拦截响应，统一使用 429 状态和业务 code，便于前端展示明确反馈。
     */
    private void writeBlocked(HttpServletResponse response, RiskCheckResult result) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.fail(result.code(), result.message())));
    }
}
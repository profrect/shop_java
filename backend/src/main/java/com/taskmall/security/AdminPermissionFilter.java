package com.taskmall.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskmall.audit.AdminOperationLogService;
import com.taskmall.common.ApiResponse;
import com.taskmall.rbac.RbacService;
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
 * 后台权限统一入口。凡是路径中包含后台管理段的接口，都必须先通过管理员身份校验。
 */
@Component
public class AdminPermissionFilter extends OncePerRequestFilter {

    private final ObjectMapper objectMapper;
    private final AdminOperationLogService logService;
    private final RbacService rbacService;

    /**
     * 注入 JSON 序列化器、审计服务和 RBAC 服务，权限失败直接返回统一结构，权限通过后记录后台操作。
     */
    public AdminPermissionFilter(ObjectMapper objectMapper, AdminOperationLogService logService, RbacService rbacService) {
        this.objectMapper = objectMapper;
        this.logService = logService;
        this.rbacService = rbacService;
    }

    /**
     * 在请求进入控制器前拦截后台管理接口，避免普通会员绕过后台前端直接调用管理 API。
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        if (!isAdminManagementRequest(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        var startedAt = System.nanoTime();
        try {
            var admin = SecurityContext.requireAdmin();
            if (!rbacService.canAccess(admin.id(), request.getMethod(), request.getServletPath())) {
                throw new ForbiddenException("当前管理员没有该操作权限");
            }
            try {
                filterChain.doFilter(request, response);
            } finally {
                var durationMs = (System.nanoTime() - startedAt) / 1_000_000;
                recordSafely(admin, request, response.getStatus(), durationMs);
            }
        } catch (UnauthorizedException exception) {
            writeFailure(response, HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", exception.getMessage());
        } catch (ForbiddenException exception) {
            writeFailure(response, HttpStatus.FORBIDDEN, "FORBIDDEN", exception.getMessage());
        }
    }

    /**
     * 判断是否为后台管理路径。后台登录入口虽然包含 admin 字段，但必须放行到认证接口完成身份校验。
     */
    private boolean isAdminManagementRequest(HttpServletRequest request) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return false;
        }

        var path = request.getServletPath();
        if ("/auth/admin/login".equals(path)) {
            return false;
        }
        return path.endsWith("/admin") || path.contains("/admin/");
    }

    /**
     * 安全写入审计日志。审计失败不能影响已经完成的后台业务响应，避免日志链路成为业务阻断点。
     */
    private void recordSafely(AuthUser admin, HttpServletRequest request, int statusCode, long durationMs) {
        try {
            logService.record(admin, request, statusCode, durationMs);
        } catch (RuntimeException ignored) {
            // 审计记录属于旁路能力，失败时不应覆盖原业务接口的成功或失败响应。
        }
    }

    /**
     * 以统一 API 响应写出权限错误，保证前端能直接读取 code 和 message 展示明确反馈。
     */
    private void writeFailure(HttpServletResponse response, HttpStatus status, String code, String message) throws IOException {
        response.setStatus(status.value());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.fail(code, message)));
    }
}
package com.taskmall.audit;

import com.taskmall.security.AuthUser;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 后台操作审计服务，负责记录管理员管理接口访问并提供审计列表。
 */
@Service
public class AdminOperationLogService {

    private final AdminOperationLogRepository logRepository;

    /**
     * 注入审计仓储，服务层统一处理动作归类、敏感信息裁剪和独立事务写入。
     */
    public AdminOperationLogService(AdminOperationLogRepository logRepository) {
        this.logRepository = logRepository;
    }

    /**
     * 查询最近后台操作日志，后台审计页使用固定最近 200 条作为 MVP 查询范围。
     */
    @Transactional(readOnly = true)
    public List<AdminOperationLogResponse> recentLogs() {
        return logRepository.findTop200ByOrderByIdDesc().stream()
                .map(AdminOperationLogResponse::from)
                .toList();
    }

    /**
     * 记录后台管理操作。使用独立事务，确保业务接口失败或回滚时仍保留审计痕迹。
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(AuthUser admin, HttpServletRequest request, int statusCode, long durationMs) {
        var log = new AdminOperationLog();
        log.setAdminId(admin.id());
        log.setAdminAccount(admin.account());
        log.setMethod(trim(request.getMethod(), 16));
        log.setPath(trim(request.getServletPath(), 512));
        log.setQueryString(trim(request.getQueryString(), 1024));
        log.setAction(resolveAction(request));
        log.setStatusCode(statusCode);
        log.setSuccess(statusCode >= 200 && statusCode < 400);
        log.setDurationMs(durationMs);
        log.setIpAddress(trim(resolveIpAddress(request), 64));
        log.setUserAgent(trim(request.getHeader("User-Agent"), 512));
        logRepository.save(log);
    }

    /**
     * 根据请求路径和方法归类后台动作，减少审计页直接阅读 URL 的成本。
     */
    private String resolveAction(HttpServletRequest request) {
        var method = request.getMethod();
        var path = request.getServletPath();
        if (path.contains("/wallet/admin/recharge-orders")) {
            return method + "_RECHARGE_REVIEW";
        }
        if (path.contains("/wallet/admin/withdraw-orders")) {
            return method + "_WITHDRAW_REVIEW";
        }
        if (path.contains("/member/admin/kyc-applications")) {
            return method + "_KYC_REVIEW";
        }
        if (path.contains("/member/admin/members")) {
            return method + "_MEMBER_MANAGE";
        }
        if (path.contains("/tasks/admin")) {
            return method + "_TASK_CONFIG";
        }
        if (path.contains("/vip/admin")) {
            return method + "_VIP_CONFIG";
        }
        if (path.contains("/content/admin")) {
            return method + "_CONTENT_CONFIG";
        }
        if (path.contains("/bots/admin")) {
            return method + "_BOT_CONFIG";
        }
        if (path.contains("/reports/admin")) {
            return method + "_REPORT_VIEW";
        }
        if (path.contains("/audit/admin")) {
            return method + "_AUDIT_VIEW";
        }
        return method + "_ADMIN_OPERATION";
    }

    /**
     * 解析客户端 IP，优先使用代理传递的原始地址，便于部署在网关后仍能追踪来源。
     */
    private String resolveIpAddress(HttpServletRequest request) {
        var forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        var realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }
        return request.getRemoteAddr();
    }

    /**
     * 裁剪审计字段长度，避免异常长的路径、参数或浏览器标识写入失败影响主请求。
     */
    private String trim(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
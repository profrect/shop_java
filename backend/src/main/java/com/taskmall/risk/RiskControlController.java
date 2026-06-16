package com.taskmall.risk;

import com.taskmall.common.ApiResponse;
import com.taskmall.risk.dto.CloudflareFirewallRuleResponse;
import com.taskmall.risk.dto.RiskEventResponse;
import com.taskmall.risk.dto.RiskIpRuleResponse;
import com.taskmall.risk.dto.RiskOverviewResponse;
import com.taskmall.risk.dto.RiskRateLimitRuleResponse;
import com.taskmall.risk.dto.SaveCloudflareFirewallRuleRequest;
import com.taskmall.risk.dto.SaveRiskIpRuleRequest;
import com.taskmall.risk.dto.SaveRiskRateLimitRuleRequest;
import com.taskmall.risk.dto.SaveSensitiveOperationRuleRequest;
import com.taskmall.risk.dto.SaveUploadSecurityPolicyRequest;
import com.taskmall.risk.dto.SensitiveOperationRuleResponse;
import com.taskmall.risk.dto.UploadSecurityPolicyResponse;
import com.taskmall.security.SecurityContext;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 风控后台接口，集中维护 IP 规则、限流策略、敏感操作、Cloudflare 边界和上传策略。
 */
@RestController
@RequestMapping("/risk/admin")
public class RiskControlController {

    private final RiskControlService riskControlService;

    /**
     * 注入风控服务，控制器只负责管理员边界、路径编排和统一响应包装。
     */
    public RiskControlController(RiskControlService riskControlService) {
        this.riskControlService = riskControlService;
    }

    /**
     * 查询风控概览，帮助后台快速确认规则数量和近期事件规模。
     */
    @GetMapping("/overview")
    public ApiResponse<RiskOverviewResponse> overview() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(riskControlService.overview());
    }

    /**
     * 查询 IP 黑白名单规则，包含已停用规则。
     */
    @GetMapping("/ip-rules")
    public ApiResponse<List<RiskIpRuleResponse>> ipRules() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(riskControlService.ipRules());
    }

    /**
     * 新增 IP 黑白名单规则，规则创建人记录为当前管理员。
     */
    @PostMapping("/ip-rules")
    public ApiResponse<RiskIpRuleResponse> createIpRule(@Valid @RequestBody SaveRiskIpRuleRequest request) {
        var admin = SecurityContext.requireAdmin();
        return ApiResponse.ok(riskControlService.createIpRule(admin.id(), request));
    }

    /**
     * 更新 IP 黑白名单规则，更新后只影响后续请求。
     */
    @PutMapping("/ip-rules/{ruleId}")
    public ApiResponse<RiskIpRuleResponse> updateIpRule(
            @PathVariable Long ruleId,
            @Valid @RequestBody SaveRiskIpRuleRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(riskControlService.updateIpRule(ruleId, request));
    }

    /**
     * 删除 IP 黑白名单规则，历史风控事件不删除。
     */
    @DeleteMapping("/ip-rules/{ruleId}")
    public ApiResponse<Void> deleteIpRule(@PathVariable Long ruleId) {
        SecurityContext.requireAdmin();
        riskControlService.deleteIpRule(ruleId);
        return ApiResponse.ok(null);
    }

    /**
     * 查询限流规则，后台按排序值展示命中优先级。
     */
    @GetMapping("/rate-limit-rules")
    public ApiResponse<List<RiskRateLimitRuleResponse>> rateLimitRules() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(riskControlService.rateLimitRules());
    }

    /**
     * 新增限流规则，规则编码用于限流键和事件关联。
     */
    @PostMapping("/rate-limit-rules")
    public ApiResponse<RiskRateLimitRuleResponse> createRateLimitRule(@Valid @RequestBody SaveRiskRateLimitRuleRequest request) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(riskControlService.createRateLimitRule(request));
    }

    /**
     * 更新限流规则，阈值变更从新的限流窗口开始生效。
     */
    @PutMapping("/rate-limit-rules/{ruleId}")
    public ApiResponse<RiskRateLimitRuleResponse> updateRateLimitRule(
            @PathVariable Long ruleId,
            @Valid @RequestBody SaveRiskRateLimitRuleRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(riskControlService.updateRateLimitRule(ruleId, request));
    }

    /**
     * 删除限流规则，Redis 旧计数按窗口自然过期。
     */
    @DeleteMapping("/rate-limit-rules/{ruleId}")
    public ApiResponse<Void> deleteRateLimitRule(@PathVariable Long ruleId) {
        SecurityContext.requireAdmin();
        riskControlService.deleteRateLimitRule(ruleId);
        return ApiResponse.ok(null);
    }

    /**
     * 查询敏感操作规则，展示资金密码和 Google Auth 二次校验要求。
     */
    @GetMapping("/sensitive-operation-rules")
    public ApiResponse<List<SensitiveOperationRuleResponse>> sensitiveOperationRules() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(riskControlService.sensitiveOperationRules());
    }

    /**
     * 新增敏感操作规则，用于后续模块扩展二次校验策略。
     */
    @PostMapping("/sensitive-operation-rules")
    public ApiResponse<SensitiveOperationRuleResponse> createSensitiveOperationRule(
            @Valid @RequestBody SaveSensitiveOperationRuleRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(riskControlService.createSensitiveOperationRule(request));
    }

    /**
     * 更新敏感操作规则，策略调整只影响后续敏感操作。
     */
    @PutMapping("/sensitive-operation-rules/{ruleId}")
    public ApiResponse<SensitiveOperationRuleResponse> updateSensitiveOperationRule(
            @PathVariable Long ruleId,
            @Valid @RequestBody SaveSensitiveOperationRuleRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(riskControlService.updateSensitiveOperationRule(ruleId, request));
    }

    /**
     * 删除敏感操作规则，业务会回到现有硬编码安全校验兜底。
     */
    @DeleteMapping("/sensitive-operation-rules/{ruleId}")
    public ApiResponse<Void> deleteSensitiveOperationRule(@PathVariable Long ruleId) {
        SecurityContext.requireAdmin();
        riskControlService.deleteSensitiveOperationRule(ruleId);
        return ApiResponse.ok(null);
    }

    /**
     * 查询 Cloudflare 防火墙本地规则，不包含任何外部密钥。
     */
    @GetMapping("/cloudflare-rules")
    public ApiResponse<List<CloudflareFirewallRuleResponse>> cloudflareRules() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(riskControlService.cloudflareRules());
    }

    /**
     * 新增 Cloudflare 防火墙规则，只保存本地配置和可替换同步边界。
     */
    @PostMapping("/cloudflare-rules")
    public ApiResponse<CloudflareFirewallRuleResponse> createCloudflareRule(
            @Valid @RequestBody SaveCloudflareFirewallRuleRequest request
    ) {
        var admin = SecurityContext.requireAdmin();
        return ApiResponse.ok(riskControlService.createCloudflareRule(admin.id(), request));
    }

    /**
     * 更新 Cloudflare 防火墙规则，不触发真实第三方 API 调用。
     */
    @PutMapping("/cloudflare-rules/{ruleId}")
    public ApiResponse<CloudflareFirewallRuleResponse> updateCloudflareRule(
            @PathVariable Long ruleId,
            @Valid @RequestBody SaveCloudflareFirewallRuleRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(riskControlService.updateCloudflareRule(ruleId, request));
    }

    /**
     * 删除 Cloudflare 防火墙本地规则，不影响外部服务。
     */
    @DeleteMapping("/cloudflare-rules/{ruleId}")
    public ApiResponse<Void> deleteCloudflareRule(@PathVariable Long ruleId) {
        SecurityContext.requireAdmin();
        riskControlService.deleteCloudflareRule(ruleId);
        return ApiResponse.ok(null);
    }

    /**
     * 查询上传安全策略，用于后续上传入口选择大小和类型校验边界。
     */
    @GetMapping("/upload-policies")
    public ApiResponse<List<UploadSecurityPolicyResponse>> uploadPolicies() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(riskControlService.uploadPolicies());
    }

    /**
     * 新增上传安全策略，编码唯一避免上传入口误用。
     */
    @PostMapping("/upload-policies")
    public ApiResponse<UploadSecurityPolicyResponse> createUploadPolicy(@Valid @RequestBody SaveUploadSecurityPolicyRequest request) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(riskControlService.createUploadPolicy(request));
    }

    /**
     * 更新上传安全策略，变更只影响后续上传校验。
     */
    @PutMapping("/upload-policies/{policyId}")
    public ApiResponse<UploadSecurityPolicyResponse> updateUploadPolicy(
            @PathVariable Long policyId,
            @Valid @RequestBody SaveUploadSecurityPolicyRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(riskControlService.updateUploadPolicy(policyId, request));
    }

    /**
     * 删除上传安全策略，删除前应确认没有上传入口继续引用。
     */
    @DeleteMapping("/upload-policies/{policyId}")
    public ApiResponse<Void> deleteUploadPolicy(@PathVariable Long policyId) {
        SecurityContext.requireAdmin();
        riskControlService.deleteUploadPolicy(policyId);
        return ApiResponse.ok(null);
    }

    /**
     * 查询最近风控事件，用于排查 IP 拦截、限流、降级和敏感操作策略命中。
     */
    @GetMapping("/events")
    public ApiResponse<List<RiskEventResponse>> recentEvents() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(riskControlService.recentEvents());
    }
}
package com.taskmall.risk;

import com.taskmall.common.BusinessException;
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
import com.taskmall.user.UserRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * 风控服务，集中承载 IP 黑白名单、接口限流、敏感操作策略和后台配置维护。
 */
@Service
public class RiskControlService {

    private final RiskIpRuleRepository ipRuleRepository;
    private final RiskRateLimitRuleRepository rateLimitRuleRepository;
    private final SensitiveOperationRuleRepository sensitiveOperationRuleRepository;
    private final CloudflareFirewallRuleRepository cloudflareFirewallRuleRepository;
    private final UploadSecurityPolicyRepository uploadSecurityPolicyRepository;
    private final RiskEventRepository riskEventRepository;
    private final UserRepository userRepository;
    private final StringRedisTemplate redisTemplate;

    /**
     * 注入风控仓储、用户仓储和 Redis 客户端。Redis 只用于限流计数，异常时降级为记录事件并放行业务。
     */
    public RiskControlService(
            RiskIpRuleRepository ipRuleRepository,
            RiskRateLimitRuleRepository rateLimitRuleRepository,
            SensitiveOperationRuleRepository sensitiveOperationRuleRepository,
            CloudflareFirewallRuleRepository cloudflareFirewallRuleRepository,
            UploadSecurityPolicyRepository uploadSecurityPolicyRepository,
            RiskEventRepository riskEventRepository,
            UserRepository userRepository,
            ObjectProvider<StringRedisTemplate> redisTemplateProvider
    ) {
        this.ipRuleRepository = ipRuleRepository;
        this.rateLimitRuleRepository = rateLimitRuleRepository;
        this.sensitiveOperationRuleRepository = sensitiveOperationRuleRepository;
        this.cloudflareFirewallRuleRepository = cloudflareFirewallRuleRepository;
        this.uploadSecurityPolicyRepository = uploadSecurityPolicyRepository;
        this.riskEventRepository = riskEventRepository;
        this.userRepository = userRepository;
        this.redisTemplate = redisTemplateProvider.getIfAvailable();
    }

    /**
     * 执行请求级风控。先判断 IP 黑白名单，再判断限流，保证封禁来源不会消耗限流计数。
     */
    public RiskCheckResult checkRequest(RiskRequestContext context) {
        if (context == null || context.path() == null || "OPTIONS".equalsIgnoreCase(context.method())) {
            return RiskCheckResult.allow();
        }

        var ipDecision = checkIpRules(context);
        if (ipDecision.blocked()) {
            recordEvent(
                    RiskEventType.IP_RULE,
                    RiskDecision.BLOCK,
                    context,
                    ipDecision.ruleId(),
                    ipDecision.ruleCode(),
                    ipDecision.message()
            );
            return ipDecision;
        }

        return checkRateLimitRules(context);
    }

    /**
     * 校验敏感操作策略。资金密码仍由原资金链路验证，本方法只处理策略启停和 Google Auth 可替换边界。
     */
    public void ensureSensitiveOperationAllowed(Long actorUserId, String operationCode, boolean fundPasswordVerified) {
        var normalizedCode = normalizeCode(operationCode);
        var rule = sensitiveOperationRuleRepository.findByOperationCode(normalizedCode)
                .filter(existing -> Boolean.TRUE.equals(existing.getEnabled()))
                .orElse(null);
        if (rule == null) {
            return;
        }
        if (Boolean.TRUE.equals(rule.getFundPasswordRequired()) && !fundPasswordVerified) {
            recordSensitiveOperation(actorUserId, normalizedCode, RiskDecision.BLOCK, "敏感操作缺少资金密码校验结果");
            throw new BusinessException("FUND_PASSWORD_REQUIRED", "该操作需要先完成资金密码校验");
        }
        if (Boolean.TRUE.equals(rule.getGoogleAuthRequired())) {
            ensureGoogleAuthBoundary(actorUserId, normalizedCode);
        }
    }

    /**
     * 校验上传安全策略。当前项目多数入口只保存 URL，后续接入二进制上传时复用该统一边界。
     */
    @Transactional(readOnly = true)
    public void validateUploadPolicy(String policyCode, String filename, String contentType, long sizeBytes) {
        var normalizedCode = normalizeCode(policyCode);
        var policy = uploadSecurityPolicyRepository.findByPolicyCode(normalizedCode)
                .filter(existing -> Boolean.TRUE.equals(existing.getEnabled()))
                .orElseThrow(() -> new BusinessException("UPLOAD_POLICY_NOT_FOUND", "上传安全策略不存在或未启用"));
        if (sizeBytes > policy.getMaxFileSizeMb() * 1024L * 1024L) {
            throw new BusinessException("UPLOAD_FILE_TOO_LARGE", "上传文件超过大小限制");
        }
        var extension = extractExtension(filename);
        if (!containsCsvValue(policy.getAllowedExtensions(), extension)) {
            throw new BusinessException("UPLOAD_EXTENSION_NOT_ALLOWED", "上传文件后缀不允许");
        }
        if (!containsCsvValue(policy.getAllowedMimeTypes(), normalizeLower(contentType))) {
            throw new BusinessException("UPLOAD_MIME_NOT_ALLOWED", "上传文件类型不允许");
        }
    }

    /**
     * 查询风控概览，后台用于快速确认各类规则和事件规模。
     */
    @Transactional(readOnly = true)
    public RiskOverviewResponse overview() {
        return new RiskOverviewResponse(
                ipRuleRepository.count(),
                rateLimitRuleRepository.count(),
                sensitiveOperationRuleRepository.count(),
                cloudflareFirewallRuleRepository.count(),
                uploadSecurityPolicyRepository.count(),
                riskEventRepository.count()
        );
    }

    /**
     * 查询全部 IP 黑白名单规则，包含停用规则，便于后台恢复历史规则。
     */
    @Transactional(readOnly = true)
    public List<RiskIpRuleResponse> ipRules() {
        return ipRuleRepository.findAllByOrderByIdDesc().stream()
                .map(RiskIpRuleResponse::from)
                .toList();
    }

    /**
     * 新增 IP 黑白名单规则，创建人写入当前管理员 ID 便于审计来源。
     */
    @Transactional
    public RiskIpRuleResponse createIpRule(Long adminId, SaveRiskIpRuleRequest request) {
        var rule = new RiskIpRule();
        rule.setCreatedBy(adminId);
        applyIpRule(rule, request);
        return RiskIpRuleResponse.from(ipRuleRepository.save(rule));
    }

    /**
     * 更新 IP 黑白名单规则。更新只影响后续请求，已产生的风控事件保持原始命中记录。
     */
    @Transactional
    public RiskIpRuleResponse updateIpRule(Long ruleId, SaveRiskIpRuleRequest request) {
        var rule = ipRuleRepository.findById(ruleId)
                .orElseThrow(() -> new BusinessException("RISK_IP_RULE_NOT_FOUND", "IP 风控规则不存在"));
        applyIpRule(rule, request);
        return RiskIpRuleResponse.from(ipRuleRepository.save(rule));
    }

    /**
     * 删除 IP 黑白名单规则。删除只移除配置，不删除历史风控事件。
     */
    @Transactional
    public void deleteIpRule(Long ruleId) {
        if (!ipRuleRepository.existsById(ruleId)) {
            throw new BusinessException("RISK_IP_RULE_NOT_FOUND", "IP 风控规则不存在");
        }
        ipRuleRepository.deleteById(ruleId);
    }

    /**
     * 查询全部限流规则，包含停用规则，后台按排序值展示命中优先级。
     */
    @Transactional(readOnly = true)
    public List<RiskRateLimitRuleResponse> rateLimitRules() {
        return rateLimitRuleRepository.findAllByOrderBySortOrderAscIdAsc().stream()
                .map(RiskRateLimitRuleResponse::from)
                .toList();
    }

    /**
     * 新增限流规则。规则编码全局唯一，用于限流键和风控事件关联。
     */
    @Transactional
    public RiskRateLimitRuleResponse createRateLimitRule(SaveRiskRateLimitRuleRequest request) {
        var ruleCode = normalizeCode(request.ruleCode());
        if (rateLimitRuleRepository.existsByRuleCode(ruleCode)) {
            throw new BusinessException("RISK_RATE_LIMIT_RULE_EXISTS", "限流规则编码已存在");
        }
        var rule = new RiskRateLimitRule();
        applyRateLimitRule(rule, request, ruleCode);
        return RiskRateLimitRuleResponse.from(rateLimitRuleRepository.save(rule));
    }

    /**
     * 更新限流规则。阈值变更只影响新的限流窗口，历史计数会自然过期。
     */
    @Transactional
    public RiskRateLimitRuleResponse updateRateLimitRule(Long ruleId, SaveRiskRateLimitRuleRequest request) {
        var rule = rateLimitRuleRepository.findById(ruleId)
                .orElseThrow(() -> new BusinessException("RISK_RATE_LIMIT_RULE_NOT_FOUND", "限流规则不存在"));
        var ruleCode = normalizeCode(request.ruleCode());
        rateLimitRuleRepository.findByRuleCode(ruleCode)
                .filter(existing -> !existing.getId().equals(ruleId))
                .ifPresent(existing -> {
                    throw new BusinessException("RISK_RATE_LIMIT_RULE_EXISTS", "限流规则编码已存在");
                });
        applyRateLimitRule(rule, request, ruleCode);
        return RiskRateLimitRuleResponse.from(rateLimitRuleRepository.save(rule));
    }

    /**
     * 删除限流规则。删除后不会清理 Redis 旧计数，旧计数会按窗口自动过期。
     */
    @Transactional
    public void deleteRateLimitRule(Long ruleId) {
        if (!rateLimitRuleRepository.existsById(ruleId)) {
            throw new BusinessException("RISK_RATE_LIMIT_RULE_NOT_FOUND", "限流规则不存在");
        }
        rateLimitRuleRepository.deleteById(ruleId);
    }

    /**
     * 查询敏感操作策略，后台可查看每类操作是否要求资金密码或 Google Auth。
     */
    @Transactional(readOnly = true)
    public List<SensitiveOperationRuleResponse> sensitiveOperationRules() {
        return sensitiveOperationRuleRepository.findAllByOrderByIdAsc().stream()
                .map(SensitiveOperationRuleResponse::from)
                .toList();
    }

    /**
     * 新增敏感操作策略，主要用于后续模块扩展新的二次校验动作。
     */
    @Transactional
    public SensitiveOperationRuleResponse createSensitiveOperationRule(SaveSensitiveOperationRuleRequest request) {
        var operationCode = normalizeCode(request.operationCode());
        sensitiveOperationRuleRepository.findByOperationCode(operationCode)
                .ifPresent(existing -> {
                    throw new BusinessException("SENSITIVE_OPERATION_RULE_EXISTS", "敏感操作编码已存在");
                });
        var rule = new SensitiveOperationRule();
        applySensitiveOperationRule(rule, request, operationCode);
        return SensitiveOperationRuleResponse.from(sensitiveOperationRuleRepository.save(rule));
    }

    /**
     * 更新敏感操作策略。开启 Google Auth 后，如果真实验证码适配层未接入，会保守阻断对应操作。
     */
    @Transactional
    public SensitiveOperationRuleResponse updateSensitiveOperationRule(Long ruleId, SaveSensitiveOperationRuleRequest request) {
        var rule = sensitiveOperationRuleRepository.findById(ruleId)
                .orElseThrow(() -> new BusinessException("SENSITIVE_OPERATION_RULE_NOT_FOUND", "敏感操作规则不存在"));
        var operationCode = normalizeCode(request.operationCode());
        sensitiveOperationRuleRepository.findByOperationCode(operationCode)
                .filter(existing -> !existing.getId().equals(ruleId))
                .ifPresent(existing -> {
                    throw new BusinessException("SENSITIVE_OPERATION_RULE_EXISTS", "敏感操作编码已存在");
                });
        applySensitiveOperationRule(rule, request, operationCode);
        return SensitiveOperationRuleResponse.from(sensitiveOperationRuleRepository.save(rule));
    }

    /**
     * 删除敏感操作策略。删除后业务回到现有硬编码安全校验兜底，不会绕过资金密码链路。
     */
    @Transactional
    public void deleteSensitiveOperationRule(Long ruleId) {
        if (!sensitiveOperationRuleRepository.existsById(ruleId)) {
            throw new BusinessException("SENSITIVE_OPERATION_RULE_NOT_FOUND", "敏感操作规则不存在");
        }
        sensitiveOperationRuleRepository.deleteById(ruleId);
    }

    /**
     * 查询 Cloudflare 防火墙本地配置。当前不调用真实 Cloudflare API，也不保存外部密钥。
     */
    @Transactional(readOnly = true)
    public List<CloudflareFirewallRuleResponse> cloudflareRules() {
        return cloudflareFirewallRuleRepository.findAllByOrderByIdDesc().stream()
                .map(CloudflareFirewallRuleResponse::from)
                .toList();
    }

    /**
     * 新增 Cloudflare 防火墙规则。同步状态只作为后续适配层边界，不触发外部请求。
     */
    @Transactional
    public CloudflareFirewallRuleResponse createCloudflareRule(Long adminId, SaveCloudflareFirewallRuleRequest request) {
        var rule = new CloudflareFirewallRule();
        rule.setCreatedBy(adminId);
        applyCloudflareRule(rule, request);
        return CloudflareFirewallRuleResponse.from(cloudflareFirewallRuleRepository.save(rule));
    }

    /**
     * 更新 Cloudflare 防火墙规则。外部规则 ID 只作为审计字段保存，不执行第三方同步。
     */
    @Transactional
    public CloudflareFirewallRuleResponse updateCloudflareRule(Long ruleId, SaveCloudflareFirewallRuleRequest request) {
        var rule = cloudflareFirewallRuleRepository.findById(ruleId)
                .orElseThrow(() -> new BusinessException("CLOUDFLARE_RULE_NOT_FOUND", "Cloudflare 规则不存在"));
        applyCloudflareRule(rule, request);
        return CloudflareFirewallRuleResponse.from(cloudflareFirewallRuleRepository.save(rule));
    }

    /**
     * 删除 Cloudflare 防火墙本地规则。删除不会触发外部 API，避免无凭据环境误调用第三方服务。
     */
    @Transactional
    public void deleteCloudflareRule(Long ruleId) {
        if (!cloudflareFirewallRuleRepository.existsById(ruleId)) {
            throw new BusinessException("CLOUDFLARE_RULE_NOT_FOUND", "Cloudflare 规则不存在");
        }
        cloudflareFirewallRuleRepository.deleteById(ruleId);
    }

    /**
     * 查询上传安全策略。当前用于后台配置，后续上传入口按策略编码复用。
     */
    @Transactional(readOnly = true)
    public List<UploadSecurityPolicyResponse> uploadPolicies() {
        return uploadSecurityPolicyRepository.findAllByOrderByIdAsc().stream()
                .map(UploadSecurityPolicyResponse::from)
                .toList();
    }

    /**
     * 新增上传安全策略。编码唯一，避免不同入口误用同名策略。
     */
    @Transactional
    public UploadSecurityPolicyResponse createUploadPolicy(SaveUploadSecurityPolicyRequest request) {
        var policyCode = normalizeCode(request.policyCode());
        uploadSecurityPolicyRepository.findByPolicyCode(policyCode)
                .ifPresent(existing -> {
                    throw new BusinessException("UPLOAD_POLICY_EXISTS", "上传安全策略编码已存在");
                });
        var policy = new UploadSecurityPolicy();
        applyUploadPolicy(policy, request, policyCode);
        return UploadSecurityPolicyResponse.from(uploadSecurityPolicyRepository.save(policy));
    }

    /**
     * 更新上传安全策略。更新只影响后续上传校验，不改变已经保存的 URL 或资料记录。
     */
    @Transactional
    public UploadSecurityPolicyResponse updateUploadPolicy(Long policyId, SaveUploadSecurityPolicyRequest request) {
        var policy = uploadSecurityPolicyRepository.findById(policyId)
                .orElseThrow(() -> new BusinessException("UPLOAD_POLICY_NOT_FOUND", "上传安全策略不存在"));
        var policyCode = normalizeCode(request.policyCode());
        uploadSecurityPolicyRepository.findByPolicyCode(policyCode)
                .filter(existing -> !existing.getId().equals(policyId))
                .ifPresent(existing -> {
                    throw new BusinessException("UPLOAD_POLICY_EXISTS", "上传安全策略编码已存在");
                });
        applyUploadPolicy(policy, request, policyCode);
        return UploadSecurityPolicyResponse.from(uploadSecurityPolicyRepository.save(policy));
    }

    /**
     * 删除上传安全策略。删除策略前应确认没有上传入口继续引用该编码。
     */
    @Transactional
    public void deleteUploadPolicy(Long policyId) {
        if (!uploadSecurityPolicyRepository.existsById(policyId)) {
            throw new BusinessException("UPLOAD_POLICY_NOT_FOUND", "上传安全策略不存在");
        }
        uploadSecurityPolicyRepository.deleteById(policyId);
    }

    /**
     * 查询最近风控事件，后台用于排查 IP 封禁、限流命中和降级行为。
     */
    @Transactional(readOnly = true)
    public List<RiskEventResponse> recentEvents() {
        return riskEventRepository.findTop200ByOrderByIdDesc().stream()
                .map(RiskEventResponse::from)
                .toList();
    }

    /**
     * 安全记录风控事件。事件写入失败不应影响主业务判断，因此所有异常都在本方法内吞掉。
     */
    public void recordEvent(
            RiskEventType eventType,
            RiskDecision decision,
            RiskRequestContext context,
            Long ruleId,
            String ruleCode,
            String message
    ) {
        try {
            var event = new RiskEvent();
            event.setEventType(eventType);
            event.setDecision(decision);
            event.setIpAddress(trim(context.ipAddress(), 64));
            event.setUserId(context.userId());
            event.setAccount(trim(context.account(), 64));
            event.setMethod(trim(context.method(), 16));
            event.setPath(trim(context.path(), 512));
            event.setRuleId(ruleId);
            event.setRuleCode(trim(ruleCode, 64));
            event.setMessage(trim(message, 500));
            riskEventRepository.save(event);
        } catch (RuntimeException ignored) {
            // 风控事件属于审计证据，记录失败不能覆盖主链路的放行或拦截结论。
        }
    }

    /**
     * 按 IP 黑白名单规则判断请求来源。白名单优先，命中白名单后跳过黑名单判断。
     */
    private RiskCheckResult checkIpRules(RiskRequestContext context) {
        var rules = ipRuleRepository.findByEnabledTrueOrderByIdDesc().stream()
                .filter(rule -> scopeMatches(rule.getScope(), context.scope()))
                .filter(rule -> ipMatches(rule.getIpPattern(), context.ipAddress()))
                .toList();
        var allowed = rules.stream().anyMatch(rule -> rule.getRuleType() == RiskIpRuleType.ALLOW);
        if (allowed) {
            return RiskCheckResult.allow();
        }
        return rules.stream()
                .filter(rule -> rule.getRuleType() == RiskIpRuleType.BLOCK)
                .findFirst()
                .map(rule -> RiskCheckResult.block("RISK_IP_BLOCKED", "当前访问来源受限", rule.getId(), null))
                .orElseGet(RiskCheckResult::allow);
    }

    /**
     * 按第一条匹配限流规则执行计数。Redis 不可用时只记录降级事件并放行，避免本地依赖阻断主链路。
     */
    private RiskCheckResult checkRateLimitRules(RiskRequestContext context) {
        var rule = rateLimitRuleRepository.findByEnabledTrueOrderBySortOrderAscIdAsc().stream()
                .filter(candidate -> methodMatches(candidate.getMethods(), context.method()))
                .filter(candidate -> pathMatches(candidate.getPathPattern(), context.path()))
                .findFirst()
                .orElse(null);
        if (rule == null) {
            return RiskCheckResult.allow();
        }
        if (redisTemplate == null) {
            recordEvent(RiskEventType.RATE_LIMIT_DEGRADED, RiskDecision.ALLOW, context, rule.getId(), rule.getRuleCode(), "Redis 未配置，限流降级放行");
            return RiskCheckResult.allow();
        }
        try {
            var key = rateLimitKey(rule, context);
            var current = redisTemplate.opsForValue().increment(key);
            if (current != null && current == 1L) {
                redisTemplate.expire(key, Duration.ofSeconds(Math.max(1, rule.getWindowSeconds()) + 5L));
            }
            if (current != null && current > rule.getMaxRequests()) {
                var result = RiskCheckResult.block("RISK_RATE_LIMITED", "请求过于频繁，请稍后再试", rule.getId(), rule.getRuleCode());
                recordEvent(RiskEventType.RATE_LIMIT, RiskDecision.BLOCK, context, rule.getId(), rule.getRuleCode(), "请求超过限流阈值");
                return result;
            }
            return RiskCheckResult.allow();
        } catch (RuntimeException exception) {
            recordEvent(RiskEventType.RATE_LIMIT_DEGRADED, RiskDecision.ALLOW, context, rule.getId(), rule.getRuleCode(), "Redis 限流异常，已降级放行");
            return RiskCheckResult.allow();
        }
    }

    /**
     * 检查 Google Auth 策略边界。真实验证码适配层未接入时，开启强制校验会保守阻断敏感操作。
     */
    private void ensureGoogleAuthBoundary(Long actorUserId, String operationCode) {
        var user = userRepository.findById(actorUserId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        if (!Boolean.TRUE.equals(user.getGoogleAuthEnabled())) {
            recordSensitiveOperation(actorUserId, operationCode, RiskDecision.BLOCK, "用户未绑定 Google Auth");
            throw new BusinessException("GOOGLE_AUTH_REQUIRED", "请先绑定 Google Auth");
        }
        recordSensitiveOperation(actorUserId, operationCode, RiskDecision.BLOCK, "Google Auth 真实验证码适配层未接入");
        throw new BusinessException("GOOGLE_AUTH_ADAPTER_REQUIRED", "Google Auth 校验适配层尚未接入");
    }

    /**
     * 记录敏感操作事件。敏感操作无请求上下文时仍写入用户和操作编码，便于后台审计策略命中。
     */
    private void recordSensitiveOperation(Long actorUserId, String operationCode, RiskDecision decision, String message) {
        try {
            var event = new RiskEvent();
            event.setEventType(RiskEventType.SENSITIVE_OPERATION);
            event.setDecision(decision);
            event.setUserId(actorUserId);
            event.setRuleCode(trim(operationCode, 64));
            event.setMessage(trim(message, 500));
            riskEventRepository.save(event);
        } catch (RuntimeException ignored) {
            // 敏感操作事件是审计旁路，失败时不能覆盖原业务校验结果。
        }
    }

    /**
     * 将 IP 规则请求写入实体，统一清理表达式和备注。
     */
    private void applyIpRule(RiskIpRule rule, SaveRiskIpRuleRequest request) {
        rule.setRuleType(request.ruleType());
        rule.setScope(request.scope());
        rule.setIpPattern(request.ipPattern().trim());
        rule.setEnabled(request.enabled());
        rule.setRemark(blankToNull(request.remark()));
    }

    /**
     * 将限流规则请求写入实体，统一规整编码、方法、窗口和阈值。
     */
    private void applyRateLimitRule(RiskRateLimitRule rule, SaveRiskRateLimitRuleRequest request, String ruleCode) {
        rule.setRuleCode(ruleCode);
        rule.setName(request.name().trim());
        rule.setPathPattern(request.pathPattern().trim());
        rule.setMethods(normalizeMethods(request.methods()));
        rule.setWindowSeconds(Math.max(1, request.windowSeconds()));
        rule.setMaxRequests(Math.max(1, request.maxRequests()));
        rule.setEnabled(request.enabled());
        rule.setSortOrder(Math.max(0, request.sortOrder()));
        rule.setRemark(blankToNull(request.remark()));
    }

    /**
     * 将敏感操作请求写入实体，规则只影响后续业务动作。
     */
    private void applySensitiveOperationRule(SensitiveOperationRule rule, SaveSensitiveOperationRuleRequest request, String operationCode) {
        rule.setOperationCode(operationCode);
        rule.setName(request.name().trim());
        rule.setFundPasswordRequired(request.fundPasswordRequired());
        rule.setGoogleAuthRequired(request.googleAuthRequired());
        rule.setEnabled(request.enabled());
        rule.setRemark(blankToNull(request.remark()));
    }

    /**
     * 将 Cloudflare 规则请求写入实体，当前仅保存本地配置和同步边界字段。
     */
    private void applyCloudflareRule(CloudflareFirewallRule rule, SaveCloudflareFirewallRuleRequest request) {
        rule.setRuleType(request.ruleType());
        rule.setTargetType(request.targetType());
        rule.setTargetValue(request.targetValue().trim());
        rule.setEnabled(request.enabled());
        rule.setCloudflareSyncEnabled(request.cloudflareSyncEnabled());
        rule.setExternalRuleId(blankToNull(request.externalRuleId()));
        rule.setSyncStatus(blankToNull(request.syncStatus()) == null ? "LOCAL_ONLY" : normalizeCode(request.syncStatus()));
        rule.setRemark(blankToNull(request.remark()));
    }

    /**
     * 将上传策略请求写入实体，扩展名和 MIME 统一小写保存。
     */
    private void applyUploadPolicy(UploadSecurityPolicy policy, SaveUploadSecurityPolicyRequest request, String policyCode) {
        policy.setPolicyCode(policyCode);
        policy.setName(request.name().trim());
        policy.setMaxFileSizeMb(Math.max(1, request.maxFileSizeMb()));
        policy.setAllowedExtensions(normalizeCsvLower(request.allowedExtensions()));
        policy.setAllowedMimeTypes(normalizeCsvLower(request.allowedMimeTypes()));
        policy.setEnabled(request.enabled());
        policy.setRemark(blankToNull(request.remark()));
    }

    /**
     * 判断规则作用域是否覆盖当前请求作用域。
     */
    private boolean scopeMatches(RiskScope ruleScope, RiskScope requestScope) {
        return ruleScope == RiskScope.ALL || ruleScope == requestScope;
    }

    /**
     * 判断 HTTP 方法是否命中规则配置，星号表示所有方法。
     */
    private boolean methodMatches(String configuredMethods, String method) {
        if (configuredMethods == null || configuredMethods.isBlank() || "*".equals(configuredMethods.trim())) {
            return true;
        }
        var normalizedMethod = normalizeCode(method);
        for (var configuredMethod : configuredMethods.split(",")) {
            if (normalizedMethod.equals(normalizeCode(configuredMethod))) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断请求路径是否命中规则表达式，支持星号通配以适配后台任意模块路径。
     */
    private boolean pathMatches(String pattern, String path) {
        if (pattern == null || pattern.isBlank() || path == null) {
            return false;
        }
        var regex = Pattern.quote(pattern.trim())
                .replace("**", "\\E.*\\Q")
                .replace("*", "\\E.*\\Q");
        return Pattern.matches(regex, path);
    }

    /**
     * 判断 IP 是否命中规则表达式，支持精确 IP、通配符和 IPv4 CIDR。
     */
    private boolean ipMatches(String pattern, String ipAddress) {
        if (pattern == null || pattern.isBlank() || ipAddress == null || ipAddress.isBlank()) {
            return false;
        }
        var normalizedPattern = pattern.trim();
        if (normalizedPattern.contains("/")) {
            return cidrMatches(normalizedPattern, ipAddress.trim());
        }
        if (normalizedPattern.contains("*")) {
            var regex = Pattern.quote(normalizedPattern).replace("*", "\\E.*\\Q");
            return Pattern.matches(regex, ipAddress.trim());
        }
        return normalizedPattern.equals(ipAddress.trim());
    }

    /**
     * 判断 IPv4 地址是否落在 CIDR 网段内，解析失败时视为不命中，避免错误配置扩大阻断范围。
     */
    private boolean cidrMatches(String cidr, String ipAddress) {
        try {
            var parts = cidr.split("/");
            if (parts.length != 2) {
                return false;
            }
            var maskBits = Integer.parseInt(parts[1]);
            if (maskBits < 0 || maskBits > 32) {
                return false;
            }
            var network = ipv4ToLong(parts[0]);
            var ip = ipv4ToLong(ipAddress);
            var mask = maskBits == 0 ? 0 : 0xffffffffL << (32 - maskBits) & 0xffffffffL;
            return (network & mask) == (ip & mask);
        } catch (RuntimeException exception) {
            return false;
        }
    }

    /**
     * 将 IPv4 地址转为整数，CIDR 判断使用整数位运算避免字符串前缀误判。
     */
    private long ipv4ToLong(String value) {
        try {
            var address = InetAddress.getByName(value.trim());
            var bytes = address.getAddress();
            if (bytes.length != 4) {
                throw new IllegalArgumentException("仅支持 IPv4 CIDR");
            }
            return ((long) bytes[0] & 0xff) << 24
                    | ((long) bytes[1] & 0xff) << 16
                    | ((long) bytes[2] & 0xff) << 8
                    | ((long) bytes[3] & 0xff);
        } catch (UnknownHostException exception) {
            throw new IllegalArgumentException("无效 IPv4 地址", exception);
        }
    }

    /**
     * 构造限流键，登录用户优先使用用户 ID，游客态使用 IP，避免同网段用户互相污染。
     */
    private String rateLimitKey(RiskRateLimitRule rule, RiskRequestContext context) {
        var identity = context.userId() == null ? "ip:" + blankFallback(context.ipAddress(), "unknown") : "user:" + context.userId();
        var bucket = Instant.now().getEpochSecond() / Math.max(1, rule.getWindowSeconds());
        return "risk:rate:" + rule.getRuleCode() + ":" + bucket + ":" + identity;
    }

    /**
     * 从文件名提取小写扩展名，缺失扩展名时返回空字符串便于白名单判断失败。
     */
    private String extractExtension(String filename) {
        if (filename == null || filename.isBlank() || !filename.contains(".")) {
            return "";
        }
        return normalizeLower(filename.substring(filename.lastIndexOf('.') + 1));
    }

    /**
     * 判断逗号分隔配置是否包含指定值，所有比较都使用小写清洗后的值。
     */
    private boolean containsCsvValue(String csv, String expected) {
        if (csv == null || expected == null || expected.isBlank()) {
            return false;
        }
        for (var value : csv.split(",")) {
            if (normalizeLower(value).equals(expected)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 规整 HTTP 方法配置，星号保持原样，其余方法转为大写逗号分隔。
     */
    private String normalizeMethods(String methods) {
        if (methods == null || methods.isBlank() || "*".equals(methods.trim())) {
            return "*";
        }
        return String.join(",", List.of(methods.split(",")).stream()
                .map(this::normalizeCode)
                .filter(value -> !value.isBlank())
                .toList());
    }

    /**
     * 规整逗号分隔的小写配置，上传扩展名和 MIME 类型共用该口径。
     */
    private String normalizeCsvLower(String csv) {
        return String.join(",", List.of(csv.split(",")).stream()
                .map(this::normalizeLower)
                .filter(value -> !value.isBlank())
                .toList());
    }

    /**
     * 规整编码字段，风控规则编码和同步状态统一使用大写存储。
     */
    private String normalizeCode(String value) {
        if (value == null || value.isBlank()) {
            throw new BusinessException("INVALID_CODE", "编码不能为空");
        }
        return value.trim().toUpperCase(Locale.ROOT);
    }

    /**
     * 规整小写文本字段，用于扩展名、MIME 和大小写不敏感的配置比较。
     */
    private String normalizeLower(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return value.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * 清理可选文本，空白字符串统一转为空值，避免后台配置混入无意义空白。
     */
    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    /**
     * 空白值兜底为默认值，避免限流键中出现不可读的空身份段。
     */
    private String blankFallback(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    /**
     * 裁剪事件字段长度，避免异常请求头或路径导致事件落库失败。
     */
    private String trim(String value, int maxLength) {
        if (value == null || value.isBlank()) {
            return null;
        }
        var trimmed = value.trim();
        return trimmed.length() <= maxLength ? trimmed : trimmed.substring(0, maxLength);
    }
}
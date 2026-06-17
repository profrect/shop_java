package com.taskmall.auth;

import com.taskmall.auth.dto.AuthResponse;
import com.taskmall.auth.dto.LoginRequest;
import com.taskmall.auth.dto.RegisterRequest;
import com.taskmall.common.BusinessException;
import com.taskmall.securityaccount.LoginAuditContext;
import com.taskmall.securityaccount.LoginAuditService;
import com.taskmall.security.AuthUser;
import com.taskmall.security.JwtService;
import com.taskmall.user.User;
import com.taskmall.user.UserRepository;
import com.taskmall.user.UserRole;
import com.taskmall.user.UserStatus;
import com.taskmall.wallet.UserWallet;
import com.taskmall.wallet.UserWalletRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;

@Service
public class AuthService {

    /**
     * 邀请码去掉容易混淆的字符，减少用户手输邀请码时的识别错误。
     */
    private static final String INVITE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private final UserRepository userRepository;
    private final UserWalletRepository walletRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final LoginAuditService loginAuditService;
    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * 注入认证、用户和钱包依赖，注册链路需要同时创建用户身份和资金账户。
     */
    public AuthService(
            UserRepository userRepository,
            UserWalletRepository walletRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            LoginAuditService loginAuditService
    ) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.loginAuditService = loginAuditService;
    }

    /**
     * 注册新用户并初始化钱包。邀请码一旦有效就写入上级关系，保证后续团队统计和返佣扩展有稳定归属。
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        var account = normalizeAccount(request.account());
        if (userRepository.existsByAccount(account)) {
            throw new BusinessException("ACCOUNT_EXISTS", "账号已存在");
        }

        var user = new User();
        user.setAccount(account);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setPasswordUpdatedAt(Instant.now());
        user.setInviteCode(nextInviteCode());
        bindParentIfPresent(user, request.inviteCode());

        var savedUser = userRepository.save(user);

        var wallet = new UserWallet();
        wallet.setUserId(savedUser.getId());
        walletRepository.save(wallet);

        return authResponse(savedUser);
    }

    /**
     * 校验账号密码并签发访问令牌。禁用账号即使密码正确也不能进入系统。
     */
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        return authResponse(verifyCredentials(request));
    }

    /**
     * 带审计上下文的前台登录。无论认证成功还是失败都写登录日志，方便后台排查异常尝试。
     */
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request, LoginAuditContext context) {
        return loginWithAudit(request, false, context);
    }

    /**
     * 后台登录只允许管理员角色。这样普通会员即使知道后台地址，也无法拿用户 token 调用管理接口。
     */
    @Transactional(readOnly = true)
    public AuthResponse adminLogin(LoginRequest request) {
        var user = verifyCredentials(request);
        if (user.getRole() != UserRole.ADMIN) {
            throw new BusinessException("ADMIN_PERMISSION_REQUIRED", "当前账号不是管理员");
        }
        return authResponse(user);
    }

    /**
     * 带审计上下文的后台登录。普通会员尝试后台登录会被记录，便于识别后台撞库和越权尝试。
     */
    @Transactional(readOnly = true)
    public AuthResponse adminLogin(LoginRequest request, LoginAuditContext context) {
        return loginWithAudit(request, true, context);
    }

    /**
     * 统一处理前台和后台登录审计。业务异常继续向外抛出，日志使用独立事务避免被只读事务影响。
     */
    private AuthResponse loginWithAudit(LoginRequest request, boolean adminOnly, LoginAuditContext context) {
        var account = normalizeAccount(request.account());
        User matchedUser = null;
        try {
            var user = verifyCredentials(request);
            matchedUser = user;
            if (adminOnly && user.getRole() != UserRole.ADMIN) {
                throw new BusinessException("ADMIN_PERMISSION_REQUIRED", "当前账号不是管理员");
            }
            loginAuditService.record(user, account, true, null, context);
            return authResponse(user);
        } catch (BusinessException exception) {
            if (matchedUser == null) {
                matchedUser = userRepository.findByAccount(account).orElse(null);
            }
            loginAuditService.record(matchedUser, account, false, exception.getCode(), context);
            throw exception;
        }
    }

    /**
     * 统一校验账号、密码和账号状态，前台登录与后台登录共享这条认证链路，避免两端口径分裂。
     */
    private User verifyCredentials(LoginRequest request) {
        var account = normalizeAccount(request.account());
        var user = userRepository.findByAccount(account)
                .orElseThrow(() -> new BusinessException("INVALID_CREDENTIALS", "账号或密码错误"));

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BusinessException("ACCOUNT_DISABLED", "账号已被禁用");
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BusinessException("INVALID_CREDENTIALS", "账号或密码错误");
        }

        return user;
    }

    /**
     * 构造统一认证响应，前端保存 token，同时可根据 role 判断当前登录身份。
     */
    private AuthResponse authResponse(User user) {
        var token = jwtService.createAccessToken(new AuthUser(user.getId(), user.getAccount(), user.getRole()));
        return new AuthResponse(user.getId(), user.getAccount(), user.getRole().name(), token, "Bearer", jwtService.accessTokenTtlSeconds());
    }

    /**
     * 规范化账号大小写，避免同一账号因大小写差异被注册成多个用户。
     */
    private String normalizeAccount(String account) {
        return account.trim().toLowerCase();
    }

    /**
     * 绑定注册邀请关系。传入邀请码但找不到上级时直接拒绝，避免用户以为已绑定但后台没有团队归属。
     */
    private void bindParentIfPresent(User user, String inviteCode) {
        if (inviteCode == null || inviteCode.isBlank()) {
            return;
        }
        var normalizedInviteCode = inviteCode.trim().toUpperCase();
        var parent = userRepository.findByInviteCode(normalizedInviteCode)
                .orElseThrow(() -> new BusinessException("INVALID_INVITE_CODE", "邀请码无效"));
        if (!Boolean.TRUE.equals(parent.getInviteEnabled())) {
            throw new BusinessException("INVITE_CODE_DISABLED", "邀请码已停用");
        }
        user.setParentId(parent.getId());
    }

    /**
     * 生成唯一邀请码。最多重试 10 次，持续冲突说明随机空间或数据状态异常，需要中断注册。
     */
    private String nextInviteCode() {
        for (var attempts = 0; attempts < 10; attempts++) {
            var code = randomInviteCode();
            if (!userRepository.existsByInviteCode(code)) {
                return code;
            }
        }
        throw new BusinessException("INVITE_CODE_GENERATE_FAILED", "邀请码生成失败");
    }

    /**
     * 生成 8 位随机邀请码，使用安全随机数降低可预测性。
     */
    private String randomInviteCode() {
        var builder = new StringBuilder(8);
        for (var index = 0; index < 8; index++) {
            builder.append(INVITE_ALPHABET.charAt(secureRandom.nextInt(INVITE_ALPHABET.length())));
        }
        return builder.toString();
    }
}
package com.taskmall.auth;

import com.taskmall.config.AdminBootstrapProperties;
import com.taskmall.rbac.RbacService;
import com.taskmall.user.User;
import com.taskmall.user.UserRepository;
import com.taskmall.user.UserRole;
import com.taskmall.wallet.UserWallet;
import com.taskmall.wallet.UserWalletRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;

/**
 * 启动期管理员初始化器。它只补齐沙箱和本地开发需要的后台入口，不在数据库迁移里写死密码。
 */
@Component
public class AdminBootstrapRunner implements ApplicationRunner {

    /**
     * 管理员邀请码仅用于满足用户表唯一约束，不作为对外邀请入口展示。
     */
    private static final String ADMIN_INVITE_PREFIX = "ADM";
    private static final String INVITE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final AdminBootstrapProperties properties;
    private final UserRepository userRepository;
    private final UserWalletRepository walletRepository;
    private final PasswordEncoder passwordEncoder;
    private final RbacService rbacService;
    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * 注入配置、用户、钱包和密码散列依赖，管理员账号与钱包必须在同一启动事务中保持一致。
     */
    public AdminBootstrapRunner(
            AdminBootstrapProperties properties,
            UserRepository userRepository,
            UserWalletRepository walletRepository,
            PasswordEncoder passwordEncoder,
            RbacService rbacService
    ) {
        this.properties = properties;
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.passwordEncoder = passwordEncoder;
        this.rbacService = rbacService;
    }

    /**
     * 应用启动后检查默认管理员。配置未启用或账号密码为空时直接跳过，避免生产环境意外创建弱口令账号。
     */
    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!shouldBootstrap()) {
            return;
        }

        var account = normalizeAccount(properties.account());
        userRepository.findByAccount(account)
                .ifPresentOrElse(this::ensureExistingAdminUsable, () -> createAdmin(account, properties.password()));
    }

    /**
     * 判断是否允许初始化管理员。账号和密码都必须显式配置，避免只开关启用就创建不可控账号。
     */
    private boolean shouldBootstrap() {
        return properties.enabled()
                && properties.account() != null
                && !properties.account().isBlank()
                && properties.password() != null
                && !properties.password().isBlank();
    }

    /**
     * 已存在同名账号时只允许它本来就是管理员。普通会员同名代表账号归属冲突，不能静默提权。
     */
    private void ensureExistingAdminUsable(User user) {
        if (user.getRole() != UserRole.ADMIN) {
            throw new IllegalStateException("管理员初始化账号已被普通会员占用: " + user.getAccount());
        }
        ensureWallet(user.getId());
        rbacService.ensureSuperAdminRole(user.getId());
    }

    /**
     * 创建默认管理员账号并补齐钱包。管理员仍拥有钱包记录，保证后台列表和统一用户模型不出现空洞。
     */
    private void createAdmin(String account, String password) {
        var user = new User();
        user.setAccount(account);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setInviteCode(nextInviteCode());
        user.setRole(UserRole.ADMIN);

        var savedUser = userRepository.save(user);
        ensureWallet(savedUser.getId());
        rbacService.ensureSuperAdminRole(savedUser.getId());
    }

    /**
     * 初始化管理员钱包。重复启动时如果钱包已存在则不改余额，避免覆盖真实资金状态。
     */
    private void ensureWallet(Long userId) {
        if (walletRepository.findByUserId(userId).isPresent()) {
            return;
        }
        var wallet = new UserWallet();
        wallet.setUserId(userId);
        walletRepository.save(wallet);
    }

    /**
     * 规范化管理员账号，保持与前台注册登录相同的大小写口径。
     */
    private String normalizeAccount(String account) {
        return account.trim().toLowerCase();
    }

    /**
     * 生成管理员占位邀请码，避免与会员邀请码冲突后导致启动失败。
     */
    private String nextInviteCode() {
        for (var attempts = 0; attempts < 10; attempts++) {
            var code = ADMIN_INVITE_PREFIX + randomInviteSuffix();
            if (!userRepository.existsByInviteCode(code)) {
                return code;
            }
        }
        throw new IllegalStateException("管理员邀请码生成失败");
    }

    /**
     * 生成邀请码随机后缀，使用安全随机数降低占位码可预测性。
     */
    private String randomInviteSuffix() {
        var builder = new StringBuilder(8);
        for (var index = 0; index < 8; index++) {
            builder.append(INVITE_ALPHABET.charAt(secureRandom.nextInt(INVITE_ALPHABET.length())));
        }
        return builder.toString();
    }
}
package com.taskmall.security;

import com.taskmall.config.JwtProperties;
import com.taskmall.user.UserRole;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

@Service
public class JwtService {

    private final JwtProperties properties;
    private final SecretKey key;

    public JwtService(JwtProperties properties) {
        this.properties = properties;
        this.key = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 签发访问令牌时写入角色。后台接口只信任后端签发的 role claim，不信任前端路由来源。
     */
    public String createAccessToken(AuthUser user) {
        var now = Instant.now();
        var expiresAt = now.plus(properties.accessTokenTtl());

        return Jwts.builder()
                .issuer(properties.issuer())
                .subject(user.id().toString())
                .claim("account", user.account())
                .claim("role", user.role().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(key)
                .compact();
    }

    /**
     * 解析访问令牌并恢复最小登录身份。旧 token 没有 role 时降级为普通会员，避免历史令牌误进后台。
     */
    public Optional<AuthUser> parse(String token) {
        try {
            var claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            var userId = Long.valueOf(claims.getSubject());
            var account = String.valueOf(claims.get("account"));
            var role = parseRole(claims.get("role"));
            return Optional.of(new AuthUser(userId, account, role));
        } catch (Exception exception) {
            return Optional.empty();
        }
    }

    /**
     * 读取令牌中的角色。无法识别时按普通会员处理，权限边界默认收紧而不是放大。
     */
    private UserRole parseRole(Object value) {
        if (value == null) {
            return UserRole.MEMBER;
        }
        try {
            return UserRole.valueOf(String.valueOf(value));
        } catch (IllegalArgumentException exception) {
            return UserRole.MEMBER;
        }
    }

    /**
     * 返回访问令牌有效期秒数，前端可用它做登录态过期提示。
     */
    public long accessTokenTtlSeconds() {
        return properties.accessTokenTtl().toSeconds();
    }
}
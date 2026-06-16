package com.taskmall.auth;

import com.taskmall.auth.dto.AuthResponse;
import com.taskmall.auth.dto.LoginRequest;
import com.taskmall.auth.dto.RegisterRequest;
import com.taskmall.common.ApiResponse;
import com.taskmall.securityaccount.RequestFingerprintResolver;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final RequestFingerprintResolver fingerprintResolver;

    /**
     * 注入认证服务和请求来源解析器，接口层负责把来源证据交给认证链路写登录日志。
     */
    public AuthController(AuthService authService, RequestFingerprintResolver fingerprintResolver) {
        this.authService = authService;
        this.fingerprintResolver = fingerprintResolver;
    }

    /**
     * 用户注册入口。注册成功后直接返回登录态，减少注册后再次登录的中间步骤。
     */
    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.ok(authService.register(request));
    }

    /**
     * 用户登录入口。认证细节放在服务层，控制器只补充登录来源用于安全日志。
     */
    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest servletRequest) {
        return ApiResponse.ok(authService.login(request, fingerprintResolver.loginContext(servletRequest)));
    }

    /**
     * 后台管理员登录入口。普通会员不能通过该入口换取后台 token，失败尝试也会进入登录日志。
     */
    @PostMapping("/admin/login")
    public ApiResponse<AuthResponse> adminLogin(@Valid @RequestBody LoginRequest request, HttpServletRequest servletRequest) {
        return ApiResponse.ok(authService.adminLogin(request, fingerprintResolver.loginContext(servletRequest)));
    }
}
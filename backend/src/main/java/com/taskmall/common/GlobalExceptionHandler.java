package com.taskmall.common;

import com.taskmall.security.ForbiddenException;
import com.taskmall.security.UnauthorizedException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 参数校验失败时返回第一个明确字段错误，减少前端自行解析校验异常。
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiResponse<Void> handleValidation(MethodArgumentNotValidException exception) {
        var message = exception.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getField() + " " + error.getDefaultMessage())
                .orElse("参数错误");
        return ApiResponse.fail("VALIDATION_ERROR", message);
    }

    /**
     * 业务异常保持 400 响应，让前端按业务 code 和 message 给出可读提示。
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(BusinessException.class)
    public ApiResponse<Void> handleBusiness(BusinessException exception) {
        return ApiResponse.fail(exception.getCode(), exception.getMessage());
    }

    /**
     * 未登录或登录态失效时返回 401，前端可据此引导用户重新登录。
     */
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(UnauthorizedException.class)
    public ApiResponse<Void> handleUnauthorized(UnauthorizedException exception) {
        return ApiResponse.fail("UNAUTHORIZED", exception.getMessage());
    }

    /**
     * 已登录但缺少管理员权限时返回 403，前端据此区分登录失效和越权访问。
     */
    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler(ForbiddenException.class)
    public ApiResponse<Void> handleForbidden(ForbiddenException exception) {
        return ApiResponse.fail("FORBIDDEN", exception.getMessage());
    }

    /**
     * 未归类异常统一返回 500，避免框架默认错误结构破坏前端响应拆包逻辑。
     */
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleException(Exception exception) {
        return ApiResponse.fail("INTERNAL_ERROR", exception.getMessage());
    }
}
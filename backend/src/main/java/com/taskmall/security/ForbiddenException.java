package com.taskmall.security;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class ForbiddenException extends RuntimeException {

    /**
     * 表示用户已登录但缺少当前业务所需权限，区别于未登录的认证失败。
     */
    public ForbiddenException(String message) {
        super(message);
    }
}
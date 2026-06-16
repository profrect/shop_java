package com.taskmall.user;

/**
 * 用户角色用于区分普通会员和后台管理员，后台权限边界只认该字段而不是前端入口。
 */
public enum UserRole {
    MEMBER,
    ADMIN
}
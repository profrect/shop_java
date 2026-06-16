package com.taskmall.risk;

/**
 * 风控规则作用域，用于区分全站、前台和后台管理入口。
 */
public enum RiskScope {
    ALL,
    FRONTEND,
    ADMIN
}
package com.taskmall.risk;

/**
 * Cloudflare 目标类型，用于表达 IP、CIDR、国家或 ASN 等边界值。
 */
public enum CloudflareTargetType {
    IP,
    CIDR,
    COUNTRY,
    ASN
}
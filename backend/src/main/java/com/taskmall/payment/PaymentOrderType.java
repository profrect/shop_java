package com.taskmall.payment;

/**
 * 支付订单类型，用于区分充值、提现和后续可扩展的链上订单。
 */
public enum PaymentOrderType {
    /**
     * 用户充值相关支付订单。
     */
    RECHARGE,
    /**
     * 用户提现相关支付订单。
     */
    WITHDRAW
}
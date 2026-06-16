package com.taskmall.payment;

/**
 * 支付和归集订单状态。自动化接入前只作为可审计订单框架，不直接改变用户余额。
 */
public enum PaymentOrderStatus {
    /**
     * 待处理，等待人工审核或外部适配器回调。
     */
    PENDING,
    /**
     * 处理中，表示已进入外部适配器或人工执行流程。
     */
    PROCESSING,
    /**
     * 已完成，表示外部支付或归集动作完成。
     */
    COMPLETED,
    /**
     * 已失败，表示外部支付或归集动作未完成。
     */
    FAILED,
    /**
     * 已取消，表示订单被后台终止。
     */
    CANCELLED
}
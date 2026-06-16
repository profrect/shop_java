package com.taskmall.payment;

/**
 * 站内转账订单状态。当前转账在同一事务内完成，保留状态字段便于后续扩展风控审核。
 */
public enum TransferOrderStatus {
    /**
     * 转账已完成，双方钱包流水已写入。
     */
    COMPLETED
}
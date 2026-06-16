package com.taskmall.payment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 支付订单仓储，提供自动回调和自动提现边界订单查询。
 */
public interface PaymentOrderRepository extends JpaRepository<PaymentOrder, Long> {

    /**
     * 查询用户自己的支付订单，用于前台观察充值/提现自动化订单进度。
     */
    List<PaymentOrder> findByUserIdOrderByIdDesc(Long userId);

    /**
     * 后台查询全部支付订单，用于审计外部适配器边界和人工处理结果。
     */
    List<PaymentOrder> findAllByOrderByIdDesc();
}
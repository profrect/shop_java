package com.taskmall.payment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 站内转账订单仓储，提供用户侧和后台侧转账记录查询。
 */
public interface TransferOrderRepository extends JpaRepository<TransferOrder, Long> {

    /**
     * 查询用户作为转出方或转入方的全部转账记录，用于前台转账明细。
     */
    List<TransferOrder> findByFromUserIdOrToUserIdOrderByIdDesc(Long fromUserId, Long toUserId);

    /**
     * 后台查询全部转账订单，便于财务审计站内资金流向。
     */
    List<TransferOrder> findAllByOrderByIdDesc();
}
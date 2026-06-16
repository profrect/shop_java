package com.taskmall.payment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * 支付通道仓储，提供前台可用通道和后台全量配置查询。
 */
public interface PaymentChannelRepository extends JpaRepository<PaymentChannel, Long> {

    /**
     * 按展示顺序查询前台可用充值通道，关闭的通道不会暴露给用户提交新订单。
     */
    List<PaymentChannel> findByEnabledTrueAndRechargeEnabledTrueOrderBySortOrderAscIdAsc();

    /**
     * 按展示顺序查询前台可用提现通道，关闭的通道不会进入提现支付订单。
     */
    List<PaymentChannel> findByEnabledTrueAndWithdrawEnabledTrueOrderBySortOrderAscIdAsc();

    /**
     * 后台查询全部通道，包含停用通道，方便恢复和审计历史配置。
     */
    List<PaymentChannel> findAllByOrderBySortOrderAscIdAsc();

    /**
     * 按编码查询通道，保存时用于做唯一性校验和错误提示。
     */
    Optional<PaymentChannel> findByChannelCode(String channelCode);

    /**
     * 判断通道编码是否已存在，避免后台创建重复通道。
     */
    boolean existsByChannelCode(String channelCode);
}
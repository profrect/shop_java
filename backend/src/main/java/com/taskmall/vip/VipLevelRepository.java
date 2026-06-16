package com.taskmall.vip;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * VIP 等级仓储，提供会员权益配置读取能力。
 */
public interface VipLevelRepository extends JpaRepository<VipLevel, Long> {

    /**
     * 按等级升序查询全部 VIP 配置，前台权益页和后台配置页保持同一排序。
     */
    List<VipLevel> findAllByOrderByLevelNoAsc();

    /**
     * 查询开放中的 VIP 配置，用户购买和任务权益计算只信任启用配置。
     */
    List<VipLevel> findByEnabledTrueOrderByLevelNoAsc();

    /**
     * 根据等级号读取 VIP 配置，用于校验购买目标和任务额度。
     */
    Optional<VipLevel> findByLevelNo(Integer levelNo);

    /**
     * 根据等级号读取启用配置，避免用户购买已下架的等级。
     */
    Optional<VipLevel> findByLevelNoAndEnabledTrue(Integer levelNo);
}
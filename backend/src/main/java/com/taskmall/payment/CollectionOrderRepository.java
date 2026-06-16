package com.taskmall.payment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 归集订单仓储，提供后台归集订单审计查询。
 */
public interface CollectionOrderRepository extends JpaRepository<CollectionOrder, Long> {

    /**
     * 后台按最新创建顺序查询归集订单，方便运营追踪待处理归集动作。
     */
    List<CollectionOrder> findAllByOrderByIdDesc();
}
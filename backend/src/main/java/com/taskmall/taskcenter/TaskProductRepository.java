package com.taskmall.taskcenter;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * 商品仓储，负责前台启用商品读取和后台商品配置管理。
 */
public interface TaskProductRepository extends JpaRepository<TaskProduct, Long> {

    /**
     * 后台按排序和最新 ID 查询全部商品，包含停用商品便于恢复。
     */
    List<TaskProduct> findAllByOrderBySortOrderAscIdDesc();

    /**
     * 前台只读取启用商品，避免展示已下架配置。
     */
    List<TaskProduct> findByEnabledTrueOrderBySortOrderAscIdDesc();

    /**
     * 以写锁读取商品配置，后台更新时确保并发保存不会互相覆盖关键字段。
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select product from TaskProduct product where product.id = :id")
    Optional<TaskProduct> findLockedById(Long id);
}
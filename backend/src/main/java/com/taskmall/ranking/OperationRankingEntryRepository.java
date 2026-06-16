package com.taskmall.ranking;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 运营榜单展示数据仓储，负责后台维护和前台读取启用展示数据。
 */
public interface OperationRankingEntryRepository extends JpaRepository<OperationRankingEntry, Long> {

    /**
     * 后台查询全部运营展示数据，按类型、排序和最新数据展示。
     */
    List<OperationRankingEntry> findAllByOrderByRankingTypeAscSortOrderAscIdDesc();

    /**
     * 前台查询某类启用运营展示数据，混排时不会读取停用配置。
     */
    List<OperationRankingEntry> findByRankingTypeAndEnabledTrueOrderBySortOrderAscIdDesc(RankingType rankingType);
}
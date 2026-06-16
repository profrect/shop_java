package com.taskmall.content;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 监管机构仓储，负责前台启用机构读取和后台全量机构维护。
 */
public interface RegulatoryAgencyRepository extends JpaRepository<RegulatoryAgency, Long> {

    /**
     * 查询全部监管机构配置，后台需要同时看到启用和停用记录以便恢复维护。
     */
    List<RegulatoryAgency> findAllByOrderBySortOrderAscIdDesc();

    /**
     * 查询启用监管机构，前台只展示运营确认开放的合规信息。
     */
    List<RegulatoryAgency> findByEnabledTrueOrderBySortOrderAscIdDesc();
}
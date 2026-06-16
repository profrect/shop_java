package com.taskmall.audit;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 后台操作日志仓储，负责审计记录写入和后台审计列表读取。
 */
public interface AdminOperationLogRepository extends JpaRepository<AdminOperationLog, Long> {

    /**
     * 查询最近后台操作日志，审计页按最新操作倒序展示。
     */
    List<AdminOperationLog> findTop200ByOrderByIdDesc();
}
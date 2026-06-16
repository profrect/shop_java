package com.taskmall.risk;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * 上传安全策略仓储，后续上传入口按策略编码读取大小和类型限制。
 */
public interface UploadSecurityPolicyRepository extends JpaRepository<UploadSecurityPolicy, Long> {

    /**
     * 按策略编码读取上传校验配置。
     */
    Optional<UploadSecurityPolicy> findByPolicyCode(String policyCode);

    /**
     * 后台按主键顺序展示全部上传安全策略。
     */
    List<UploadSecurityPolicy> findAllByOrderByIdAsc();
}
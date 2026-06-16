package com.taskmall.report;

import com.taskmall.common.ApiResponse;
import com.taskmall.security.SecurityContext;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 后台报表接口入口，集中暴露只读运营统计数据。
 */
@RestController
@RequestMapping("/reports")
public class ReportController {

    private final ReportService reportService;

    /**
     * 注入报表服务，接口层只负责权限校验和响应包装。
     */
    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    /**
     * 查询后台基础报表。必须具备管理员身份后访问，避免运营数据暴露给普通会员或未认证用户。
     */
    @GetMapping("/admin/overview")
    public ApiResponse<AdminReportOverview> adminOverview() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(reportService.adminOverview());
    }

    /**
     * 查询团队返佣报表。该接口只读取邀请层级和已结算返佣，不改变资金结算链路。
     */
    @GetMapping("/admin/team-commissions")
    public ApiResponse<List<AdminTeamCommissionReport>> adminTeamCommissions() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(reportService.adminTeamCommissions());
    }

    /**
     * 查询团队层级树。树形数据用于后台查看上下级结构，不参与返佣重新计算。
     */
    @GetMapping("/admin/team-tree")
    public ApiResponse<List<AdminTeamTreeNode>> adminTeamTree() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(reportService.adminTeamTree());
    }

    /**
     * 查询返佣明细。明细用于运营对账每一笔上级奖励来源。
     */
    @GetMapping("/admin/commission-details")
    public ApiResponse<List<AdminCommissionDetailReport>> adminCommissionDetails() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(reportService.adminCommissionDetails());
    }

    /**
     * 导出返佣明细 CSV。导出只读报表数据，避免导出动作影响资金状态。
     */
    @GetMapping("/admin/commission-details/export")
    public ResponseEntity<byte[]> exportCommissionDetails() {
        SecurityContext.requireAdmin();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename("commission-details.csv")
                        .build()
                        .toString())
                .contentType(new MediaType("text", "csv"))
                .body(reportService.exportCommissionDetailsCsv());
    }

    /**
     * 查询财务日报。日报只聚合真实订单和钱包流水，运营假数据不会进入财务口径。
     */
    @GetMapping("/admin/financial-daily")
    public ApiResponse<List<AdminFinancialDailyReport>> adminFinancialDailyReports() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(reportService.adminFinancialDailyReports());
    }

    /**
     * 导出财务日报 CSV。导出使用后端同一统计口径，避免前端重算导致对账差异。
     */
    @GetMapping("/admin/financial-daily/export")
    public ResponseEntity<byte[]> exportFinancialDailyReports() {
        SecurityContext.requireAdmin();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename("financial-daily.csv")
                        .build()
                        .toString())
                .contentType(new MediaType("text", "csv"))
                .body(reportService.exportFinancialDailyReportsCsv());
    }

    /**
     * 查询代理列表报表。代理数据按当前邀请关系和真实业务金额聚合，不重算返佣。
     */
    @GetMapping("/admin/agents")
    public ApiResponse<List<AdminAgentReport>> adminAgentReports() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(reportService.adminAgentReports());
    }

    /**
     * 导出代理列表 CSV。导出不改变团队关系、会员状态或返佣记录。
     */
    @GetMapping("/admin/agents/export")
    public ResponseEntity<byte[]> exportAgentReports() {
        SecurityContext.requireAdmin();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename("agent-reports.csv")
                        .build()
                        .toString())
                .contentType(new MediaType("text", "csv"))
                .body(reportService.exportAgentReportsCsv());
    }

    /**
     * 查询充值返利排行。排行只做运营展示，不触发任何返利发放。
     */
    @GetMapping("/admin/recharge-rebate-rankings")
    public ApiResponse<List<AdminRechargeRebateRankingReport>> adminRechargeRebateRankings() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(reportService.adminRechargeRebateRankings());
    }

    /**
     * 导出充值返利排行 CSV。导出只读排行结果，不生成钱包流水。
     */
    @GetMapping("/admin/recharge-rebate-rankings/export")
    public ResponseEntity<byte[]> exportRechargeRebateRankings() {
        SecurityContext.requireAdmin();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename("recharge-rebate-rankings.csv")
                        .build()
                        .toString())
                .contentType(new MediaType("text", "csv"))
                .body(reportService.exportRechargeRebateRankingsCsv());
    }

    /**
     * 查询综合统计报表。统计项覆盖会员、财务、任务、活动和支付适配边界。
     */
    @GetMapping("/admin/statistics")
    public ApiResponse<List<AdminStatisticsReport>> adminStatisticsReports() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(reportService.adminStatisticsReports());
    }

    /**
     * 导出综合统计 CSV。导出沿用后台统计项，保证页面和下载文件一致。
     */
    @GetMapping("/admin/statistics/export")
    public ResponseEntity<byte[]> exportStatisticsReports() {
        SecurityContext.requireAdmin();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename("statistics-reports.csv")
                        .build()
                        .toString())
                .contentType(new MediaType("text", "csv"))
                .body(reportService.exportStatisticsReportsCsv());
    }
}
package com.taskmall.user;

import com.taskmall.commission.CommissionRecordResponse;
import com.taskmall.common.ApiResponse;
import com.taskmall.security.SecurityContext;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/member")
public class MemberController {

    private final MemberService memberService;

    /**
     * 注入会员服务，接口层只负责从登录上下文取当前用户。
     */
    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    /**
     * 返回当前登录用户资料，前台账户页、VIP 展示和邀请入口共用该数据。
     */
    @GetMapping("/profile")
    public ApiResponse<MemberProfile> profile() {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(memberService.profile(user.id()));
    }

    /**
     * 返回当前用户团队概览，前台用于展示邀请码、邀请链接和直属下级列表。
     */
    @GetMapping("/team")
    public ApiResponse<TeamOverview> team() {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(memberService.teamOverview(user.id()));
    }

    /**
     * 返回当前用户邀请返佣记录，前台用于展示下级任务带来的收益。
     */
    @GetMapping("/commission-records")
    public ApiResponse<List<CommissionRecordResponse>> commissionRecords() {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(memberService.commissionRecords(user.id()));
    }

    /**
     * 返回当前用户最新实名申请，前台用于展示材料提交状态和审核备注。
     */
    @GetMapping("/kyc/application")
    public ApiResponse<KycApplicationResponse> latestKycApplication() {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(memberService.latestKycApplication(user.id()));
    }

    /**
     * 当前用户提交实名材料，提交后用户实名状态会进入待审核，提现继续等待审核通过。
     */
    @PostMapping("/kyc/applications")
    public ApiResponse<KycApplicationResponse> submitKycApplication(@Valid @RequestBody SubmitKycApplicationRequest request) {
        var user = SecurityContext.requireUser();
        return ApiResponse.ok(memberService.submitKycApplication(user.id(), request));
    }

    /**
     * 后台查询会员运营概览，只读聚合会员规模、状态分布和钱包余额规模。
     */
    @GetMapping("/admin/ops/overview")
    public ApiResponse<MemberOpsOverviewResponse> memberOpsOverview() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(memberService.memberOpsOverview());
    }

    /**
     * 后台查询会员运营列表，合并会员、钱包、团队和最近登录状态。
     */
    @GetMapping("/admin/ops/members")
    public ApiResponse<List<MemberOpsMemberResponse>> memberOpsMembers() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(memberService.memberOpsMembers());
    }

    /**
     * 后台查询单会员运营详情，只读展示账变、登录记录和直属团队。
     */
    @GetMapping("/admin/ops/members/{userId}")
    public ApiResponse<MemberOpsDetailResponse> memberOpsDetail(@PathVariable Long userId) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(memberService.memberOpsDetail(userId));
    }

    /**
     * 后台查询全部会员，合并会员状态、VIP、邀请关系和钱包余额。
     */
    @GetMapping("/admin/members")
    public ApiResponse<List<AdminMemberResponse>> adminMembers() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(memberService.adminMembers());
    }

    /**
     * 后台更新会员状态，禁用后用户无法继续登录。
     */
    @PutMapping("/admin/members/{userId}/status")
    public ApiResponse<AdminMemberResponse> updateStatus(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateMemberStatusRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(memberService.updateStatus(userId, request.status()));
    }

    /**
     * 后台更新实名审核状态，提现风控等敏感业务后续会以该状态作为准入依据。
     */
    @PutMapping("/admin/members/{userId}/kyc-status")
    public ApiResponse<AdminMemberResponse> updateKycStatus(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateKycStatusRequest request
    ) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(memberService.updateKycStatus(userId, request.status()));
    }

    /**
     * 后台批量调整会员 VIP 等级，用于运营按截图批量操作入口修正会员等级。
     */
    @PostMapping("/admin/members/batch-vip")
    public ApiResponse<BatchUpdateMemberVipResponse> batchUpdateVip(@Valid @RequestBody BatchUpdateMemberVipRequest request) {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(memberService.batchUpdateVip(request));
    }

    /**
     * 后台查询实名申请列表，审核人员用它查看用户材料、状态和审核痕迹。
     */
    @GetMapping("/admin/kyc-applications")
    public ApiResponse<List<KycApplicationResponse>> adminKycApplications() {
        SecurityContext.requireAdmin();
        return ApiResponse.ok(memberService.adminKycApplications());
    }

    /**
     * 后台审核实名申请，审核结论会同步写入用户实名状态，作为提现风控准入口径。
     */
    @PostMapping("/admin/kyc-applications/{applicationId}/review")
    public ApiResponse<KycApplicationResponse> reviewKycApplication(
            @PathVariable Long applicationId,
            @Valid @RequestBody ReviewKycApplicationRequest request
    ) {
        var admin = SecurityContext.requireAdmin();
        return ApiResponse.ok(memberService.reviewKycApplication(applicationId, admin.id(), request));
    }
}
package com.taskmall.user;

public record MemberProfile(
        Long id,
        String account,
        Integer vipLevel,
        String kycStatus,
        String inviteCode
) {
    /**
     * 将用户实体转换为会员资料响应，只暴露前台账户页需要的安全字段。
     */
    public static MemberProfile from(User user) {
        return new MemberProfile(
                user.getId(),
                user.getAccount(),
                user.getVipLevel(),
                user.getKycStatus().name(),
                user.getInviteCode()
        );
    }
}
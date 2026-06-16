<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>账号安全</span>
        <el-button type="primary" :loading="loading" @click="reload">刷新</el-button>
      </div>
    </template>

    <el-alert
      type="warning"
      show-icon
      :closable="false"
      title="账号安全后台只维护绑定状态、登录证据和找回审核；不会读取密码哈希或 Google 密钥明文，资金密码重置只清空凭据，用户提现前必须重新设置。"
    />

    <div class="security-admin-grid section-card">
      <el-card shadow="never" class="metric-card">
        <span>未设置资金密码</span>
        <strong>{{ missingFundPasswordCount }}</strong>
        <small>提现会被服务端拦截</small>
      </el-card>
      <el-card shadow="never" class="metric-card">
        <span>Google Auth 已启用</span>
        <strong>{{ googleEnabledCount }}</strong>
        <small>当前为可替换校验边界</small>
      </el-card>
      <el-card shadow="never" class="metric-card">
        <span>待审找回申请</span>
        <strong>{{ pendingResetCount }}</strong>
        <small>审核通过后才会替换密码</small>
      </el-card>
      <el-card shadow="never" class="metric-card">
        <span>登录失败记录</span>
        <strong>{{ failedLoginCount }}</strong>
        <small>来自最近 200 条登录日志</small>
      </el-card>
    </div>

    <el-tabs v-model="activeTab" class="section-card">
      <el-tab-pane label="会员安全状态" name="members">
        <el-table :data="memberSecurityRows" border v-loading="loading">
          <el-table-column prop="userId" label="会员ID" width="100" />
          <el-table-column prop="account" label="账号" min-width="140" />
          <el-table-column label="VIP" width="90">
            <template #default="{ row }">VIP{{ row.vipLevel }}</template>
          </el-table-column>
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'danger'">{{ row.status === 'ACTIVE' ? '正常' : '禁用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="实名" width="110">
            <template #default="{ row }">
              <el-tag :type="kycTag(row.kycStatus)">{{ kycText(row.kycStatus) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="资金密码" width="120">
            <template #default="{ row }">
              <el-tag :type="row.fundPasswordSet ? 'success' : 'warning'">{{ row.fundPasswordSet ? '已设置' : '未设置' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="Google Auth" width="130">
            <template #default="{ row }">
              <el-tag :type="row.googleAuthEnabled ? 'success' : 'info'">{{ row.googleAuthEnabled ? '已启用' : '未启用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="Telegram" min-width="180">
            <template #default="{ row }">{{ telegramText(row) }}</template>
          </el-table-column>
          <el-table-column label="密码更新时间" min-width="180">
            <template #default="{ row }">{{ dateTime(row.passwordUpdatedAt) }}</template>
          </el-table-column>
          <el-table-column label="资金密码更新时间" min-width="180">
            <template #default="{ row }">{{ dateTime(row.fundPasswordUpdatedAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="220" fixed="right">
            <template #default="{ row }">
              <el-button link type="warning" :disabled="!row.fundPasswordSet" @click="resetFundPassword(row)">清空资金密码</el-button>
              <el-button link type="danger" :disabled="!row.googleAuthEnabled" @click="disableGoogleAuth(row)">关闭 Google</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="登录日志" name="logs">
        <el-table :data="loginLogs" border v-loading="loading">
          <el-table-column prop="id" label="ID" width="90" />
          <el-table-column prop="account" label="账号" min-width="140" />
          <el-table-column label="用户ID" width="110">
            <template #default="{ row }">{{ row.userId ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="角色" width="110">
            <template #default="{ row }">{{ row.role || '-' }}</template>
          </el-table-column>
          <el-table-column label="结果" width="120">
            <template #default="{ row }">
              <el-tag :type="row.success ? 'success' : 'danger'">{{ row.success ? '成功' : '失败' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="失败原因" min-width="160">
            <template #default="{ row }">{{ row.failureReason || '-' }}</template>
          </el-table-column>
          <el-table-column prop="ipAddress" label="IP" min-width="150" />
          <el-table-column prop="userAgent" label="User-Agent" min-width="260" show-overflow-tooltip />
          <el-table-column label="时间" min-width="180">
            <template #default="{ row }">{{ dateTime(row.createdAt) }}</template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="找回密码审核" name="resets">
        <el-table :data="passwordResetRequests" border v-loading="loading">
          <el-table-column prop="id" label="申请ID" width="100" />
          <el-table-column prop="account" label="账号" min-width="140" />
          <el-table-column prop="contact" label="联系方式" min-width="180" />
          <el-table-column prop="remark" label="说明" min-width="220" show-overflow-tooltip />
          <el-table-column label="状态" width="120">
            <template #default="{ row }">
              <el-tag :type="resetStatusTag(row.status)">{{ resetStatusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="reviewRemark" label="审核备注" min-width="180" show-overflow-tooltip />
          <el-table-column label="来源" min-width="220">
            <template #default="{ row }">{{ row.ipAddress || '-' }} · {{ row.userAgent || '-' }}</template>
          </el-table-column>
          <el-table-column label="提交时间" min-width="180">
            <template #default="{ row }">{{ dateTime(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="审核时间" min-width="180">
            <template #default="{ row }">{{ dateTime(row.reviewedAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button link type="success" :disabled="row.status !== 'PENDING'" @click="reviewReset(row, 'APPROVED')">通过</el-button>
              <el-button link type="danger" :disabled="row.status !== 'PENDING'" @click="reviewReset(row, 'REJECTED')">驳回</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </el-card>
</template>

<script setup lang="ts">
import { ElMessage, ElMessageBox } from 'element-plus'
import { computed, onMounted, ref } from 'vue'
import { api, type AdminMemberSecurity, type KycStatus, type LoginLogItem, type PasswordResetRequestItem, type PasswordResetStatus } from '../api'

const activeTab = ref('members')
const loading = ref(false)
const memberSecurityRows = ref<AdminMemberSecurity[]>([])
const loginLogs = ref<LoginLogItem[]>([])
const passwordResetRequests = ref<PasswordResetRequestItem[]>([])

const missingFundPasswordCount = computed(() => memberSecurityRows.value.filter(row => !row.fundPasswordSet).length)
const googleEnabledCount = computed(() => memberSecurityRows.value.filter(row => row.googleAuthEnabled).length)
const pendingResetCount = computed(() => passwordResetRequests.value.filter(row => row.status === 'PENDING').length)
const failedLoginCount = computed(() => loginLogs.value.filter(row => !row.success).length)

// 后台统一展示时间，空值表示该安全动作尚未发生或未审核。
const dateTime = (value?: string) => (value ? new Date(value).toLocaleString() : '-')

// 将实名状态转换成后台可读文案，避免安全页直接暴露枚举影响判断。
const kycText = (status: KycStatus) => {
  const map = {
    UNVERIFIED: '未实名',
    PENDING: '待审核',
    VERIFIED: '已通过',
    REJECTED: '已驳回',
  }
  return map[status]
}

// 将实名状态映射成标签颜色，便于后台识别提现准入风险。
const kycTag = (status: KycStatus) => {
  const map = {
    UNVERIFIED: 'info',
    PENDING: 'warning',
    VERIFIED: 'success',
    REJECTED: 'danger',
  } as const
  return map[status]
}

// 展示 Telegram 绑定信息，只展示用户标识，不涉及任何外部 Bot 凭据。
const telegramText = (row: AdminMemberSecurity) => {
  if (!row.telegramBound) {
    return '-'
  }
  return [row.telegramUsername, row.telegramChatId].filter(Boolean).join(' / ')
}

// 将找回申请状态转换成后台审核员可读文案。
const resetStatusText = (status: PasswordResetStatus) => {
  const map = {
    PENDING: '待审核',
    APPROVED: '已通过',
    REJECTED: '已驳回',
  }
  return map[status]
}

// 将找回申请状态映射成标签颜色，突出待处理申请。
const resetStatusTag = (status: PasswordResetStatus) => {
  const map = {
    PENDING: 'warning',
    APPROVED: 'success',
    REJECTED: 'danger',
  } as const
  return map[status]
}

// 同时读取会员安全状态、登录日志和找回申请，便于后台在同一页面完成账号安全排查。
const reload = async () => {
  try {
    loading.value = true
    const [members, logs, resets] = await Promise.all([
      api.adminMemberSecurityOverviews(),
      api.adminLoginLogs(),
      api.adminPasswordResetRequests(),
    ])
    memberSecurityRows.value = members
    loginLogs.value = logs
    passwordResetRequests.value = resets
  } finally {
    loading.value = false
  }
}

// 后台清空资金密码前要求确认。清空只移除凭据，不直接设置新密码，用户提现前必须自己重新设置。
const resetFundPassword = async (member: AdminMemberSecurity) => {
  await ElMessageBox.confirm(`确认清空会员 ${member.account} 的资金密码？清空后该会员提现前必须重新设置。`, '清空资金密码确认', {
    confirmButtonText: '确认清空',
    cancelButtonText: '取消',
    type: 'warning',
  })
  await api.resetMemberFundPassword(member.userId)
  ElMessage.success('资金密码已清空')
  await reload()
}

// 后台关闭 Google Auth 前要求确认。关闭会清空密钥，避免旧二次验证边界继续被信任。
const disableGoogleAuth = async (member: AdminMemberSecurity) => {
  await ElMessageBox.confirm(`确认关闭会员 ${member.account} 的 Google Auth？`, '关闭 Google Auth 确认', {
    confirmButtonText: '确认关闭',
    cancelButtonText: '取消',
    type: 'warning',
  })
  await api.disableMemberGoogleAuth(member.userId)
  ElMessage.success('Google Auth 已关闭')
  await reload()
}

// 审核密码找回申请时写入备注。通过会替换用户登录密码，驳回只记录结论，不改变当前密码。
const reviewReset = async (request: PasswordResetRequestItem, status: Extract<PasswordResetStatus, 'APPROVED' | 'REJECTED'>) => {
  const label = status === 'APPROVED' ? '通过' : '驳回'
  const remark = await ElMessageBox.prompt(`请输入${label}备注`, '密码找回审核', {
    confirmButtonText: label,
    cancelButtonText: '取消',
    inputPlaceholder: '选填审核备注',
    type: status === 'APPROVED' ? 'success' : 'warning',
  })
  if (status === 'APPROVED') {
    await api.approvePasswordReset(request.id, { remark: remark.value || undefined })
  } else {
    await api.rejectPasswordReset(request.id, { remark: remark.value || undefined })
  }
  ElMessage.success(`找回申请已${label}`)
  await reload()
}

// 页面进入时加载账号安全数据，避免后台基于旧登录日志或旧申请状态做审核判断。
onMounted(reload)
</script>
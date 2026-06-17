<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>会员列表</span>
        <div>
          <el-button @click="goKycReview">实名审核</el-button>
          <el-button @click="goAccountSecurity">账号安全</el-button>
          <el-button v-if="admin.hasPermission('member:batch-vip')" type="warning" @click="openBatchVipDialog">等级修改</el-button>
          <el-button type="primary" :loading="loading" @click="loadMembers">刷新</el-button>
        </div>
      </div>
    </template>

    <el-table :data="members" border v-loading="loading" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="54" />
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column prop="account" label="账号" min-width="140" />
      <el-table-column label="角色" width="110">
        <template #default="{ row }">
          <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'">{{ roleText(row.role) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="VIP" width="90">
        <template #default="{ row }">VIP{{ row.vipLevel }}</template>
      </el-table-column>
      <el-table-column label="KYC" width="130">
        <template #default="{ row }">
          <el-tag :type="kycTag(row.kycStatus)">{{ kycText(row.kycStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="inviteCode" label="邀请码" width="130" />
      <el-table-column prop="parentId" label="上级ID" width="100" />
      <el-table-column label="可用余额" width="180">
        <template #default="{ row }">{{ money(row.availableBalance) }} USDT</template>
      </el-table-column>
      <el-table-column label="冻结余额" width="180">
        <template #default="{ row }">{{ money(row.frozenBalance) }} USDT</template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'danger'">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="注册时间" min-width="180" />
      <el-table-column label="操作" width="340" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="changeKycStatus(row, 'VERIFIED')">实名通过</el-button>
          <el-button link type="warning" @click="changeKycStatus(row, 'REJECTED')">实名驳回</el-button>
          <el-button v-if="row.role === 'ADMIN' && admin.hasPermission('rbac:write')" link type="primary" @click="goRoleAssignment(row)">分配角色</el-button>
          <el-button v-if="row.status === 'ACTIVE'" link type="danger" @click="changeStatus(row, 'DISABLED')">禁用</el-button>
          <el-button v-else link type="success" @click="changeStatus(row, 'ACTIVE')">启用</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="batchVipDialogVisible" title="批量等级修改" width="620px">
      <el-alert
        type="warning"
        show-icon
        :closable="false"
        title="该操作只修改会员 VIP 等级，不扣款、不补账变；请在备注中写明原因。"
      />
      <el-form :model="batchVipForm" label-width="120px" class="section-card">
        <el-form-item label="选中会员">
          <el-tag type="info">已选 {{ selectedMembers.length }} 人</el-tag>
          <span class="form-tip">可不勾选，改用下方账号批量输入。</span>
        </el-form-item>
        <el-form-item label="会员账号">
          <el-input
            v-model="batchVipForm.accountsText"
            type="textarea"
            :rows="5"
            maxlength="4000"
            placeholder="一行一个账号；可与表格勾选会员合并处理"
          />
        </el-form-item>
        <el-form-item label="目标等级" required>
          <el-select v-model="batchVipForm.targetVipLevel" placeholder="请选择 VIP 等级" filterable>
            <el-option
              v-for="level in vipLevels"
              :key="level.levelNo"
              :label="`VIP${level.levelNo} · ${level.name}${level.enabled ? '' : '（停用）'}`"
              :value="level.levelNo"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="原因备注">
          <el-input v-model="batchVipForm.remark" maxlength="255" placeholder="例如：运营修正、活动补发、人工核对" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="batchVipDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="batchVipSaving" @click="submitBatchVip">确认修改</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ElMessage, ElMessageBox } from 'element-plus'
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { api, type AdminMember, type KycStatus, type UserRole, type UserStatus, type VipLevel } from '../api'
import { useAdminStore } from '../stores/admin'

const router = useRouter()
const admin = useAdminStore()
const loading = ref(false)
const members = ref<AdminMember[]>([])
const vipLevels = ref<VipLevel[]>([])
const selectedMembers = ref<AdminMember[]>([])
const batchVipDialogVisible = ref(false)
const batchVipSaving = ref(false)

const batchVipForm = reactive({
  accountsText: '',
  targetVipLevel: undefined as number | undefined,
  remark: '',
})

// 后台金额统一展示 8 位小数，和钱包账变精度保持一致。
const money = (value: number) => Number(value).toFixed(8)

// 将管理员和普通会员角色转换成可读文案，避免后台误把管理员账号当作普通会员处理。
const roleText = (role: UserRole) => {
  const map = {
    MEMBER: '会员',
    ADMIN: '管理员',
  }
  return map[role]
}

// 将账号状态转换成后台操作员可读文案。
const statusText = (status: UserStatus) => {
  const map = {
    ACTIVE: '正常',
    DISABLED: '已禁用',
  }
  return map[status]
}

// 将实名状态转换成后台操作员可读文案，避免直接暴露枚举值影响审核判断。
const kycText = (status: KycStatus) => {
  const map = {
    UNVERIFIED: '未实名',
    PENDING: '待审核',
    VERIFIED: '已通过',
    REJECTED: '已驳回',
  }
  return map[status]
}

// 将实名状态映射到标签颜色，突出待审核和驳回状态，方便后台快速筛查。
const kycTag = (status: KycStatus) => {
  const map = {
    UNVERIFIED: 'info',
    PENDING: 'warning',
    VERIFIED: 'success',
    REJECTED: 'danger',
  } as const
  return map[status]
}

// 读取真实会员列表，合并用户资料、邀请关系和钱包余额。
const loadMembers = async () => {
  try {
    loading.value = true
    members.value = await api.adminMembers()
  } finally {
    loading.value = false
  }
}

// 读取 VIP 等级配置，批量修改只允许落到后台已存在的等级。
const loadVipLevels = async () => {
  vipLevels.value = await api.adminVipLevels()
}

// 记录表格勾选范围，批量等级修改会和手动输入账号合并处理。
const handleSelectionChange = (selection: AdminMember[]) => {
  selectedMembers.value = selection
}

// 打开等级修改弹窗，默认使用当前最高启用等级，减少误选空等级。
const openBatchVipDialog = async () => {
  await loadVipLevels()
  const enabledLevels = vipLevels.value.filter((level) => level.enabled)
  const nextLevel = enabledLevels[enabledLevels.length - 1] ?? vipLevels.value[vipLevels.value.length - 1]
  batchVipForm.accountsText = ''
  batchVipForm.targetVipLevel = nextLevel?.levelNo
  batchVipForm.remark = ''
  batchVipDialogVisible.value = true
}

// 将多行账号输入转换成去重列表，空行会被忽略。
const batchAccounts = () => Array.from(new Set(batchVipForm.accountsText
  .split(/\r?\n/)
  .map((account) => account.trim())
  .filter(Boolean)))

// 提交批量等级修改。该操作不碰钱包余额和账变，只修正用户等级字段。
const submitBatchVip = async () => {
  const userIds = selectedMembers.value.map((member) => member.id)
  const accounts = batchAccounts()
  if (!userIds.length && !accounts.length) {
    ElMessage.warning('请选择会员或输入会员账号')
    return
  }
  if (batchVipForm.targetVipLevel === undefined) {
    ElMessage.warning('请选择目标 VIP 等级')
    return
  }
  await ElMessageBox.confirm(`确认将 ${userIds.length + accounts.length} 个目标调整为 VIP${batchVipForm.targetVipLevel}？`, '等级修改确认', {
    confirmButtonText: '确认修改',
    cancelButtonText: '取消',
    type: 'warning',
  })
  try {
    batchVipSaving.value = true
    const result = await api.batchUpdateMemberVip({
      userIds,
      accounts,
      targetVipLevel: batchVipForm.targetVipLevel,
      remark: batchVipForm.remark.trim() || undefined,
    })
    const missingText = result.missingAccounts.length ? `，未匹配账号：${result.missingAccounts.join('、')}` : ''
    ElMessage.success(`已更新 ${result.updatedCount} 个会员${missingText}`)
    batchVipDialogVisible.value = false
    await loadMembers()
  } finally {
    batchVipSaving.value = false
  }
}

// 跳转到实名审核页，材料审核以申请记录为准，会员页只保留状态快捷维护。
const goKycReview = async () => {
  await router.push('/kyc-reviews')
}

// 跳转到账号安全页，敏感重置和登录审计集中在独立安全模块处理。
const goAccountSecurity = async () => {
  await router.push('/account-security')
}

// 跳转到权限管理页并带上管理员 ID，权限页会自动打开该管理员的角色分配弹窗。
const goRoleAssignment = async (member: AdminMember) => {
  await router.push({ path: '/rbac', query: { userId: member.id } })
}

// 状态变更需要二次确认，禁用会直接影响用户登录和后续业务操作。
const changeStatus = async (member: AdminMember, status: UserStatus) => {
  const label = status === 'ACTIVE' ? '启用' : '禁用'
  await ElMessageBox.confirm(`确认${label}会员 ${member.account}？`, '会员状态确认', {
    confirmButtonText: label,
    cancelButtonText: '取消',
    type: status === 'ACTIVE' ? 'success' : 'warning',
  })
  await api.updateMemberStatus(member.id, { status })
  ElMessage.success(`会员已${label}`)
  await loadMembers()
}

// 实名审核需要二次确认，审核结论会成为提现风控等敏感业务的准入口径。
const changeKycStatus = async (member: AdminMember, status: KycStatus) => {
  const label = status === 'VERIFIED' ? '通过' : status === 'REJECTED' ? '驳回' : kycText(status)
  await ElMessageBox.confirm(`确认将会员 ${member.account} 实名状态改为${label}？`, '实名审核确认', {
    confirmButtonText: label,
    cancelButtonText: '取消',
    type: status === 'VERIFIED' ? 'success' : 'warning',
  })
  await api.updateMemberKycStatus(member.id, { status })
  ElMessage.success(`实名审核已${label}`)
  await loadMembers()
}

// 进入会员管理页立即加载真实数据，避免后台看到旧的占位列表。
onMounted(loadMembers)
</script>
<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>会员列表</span>
        <div class="header-actions">
          <el-button @click="goKycReview">实名审核</el-button>
          <el-button @click="goAccountSecurity">账号安全</el-button>
          <el-button v-if="admin.hasPermission('member:create')" type="success" @click="openCreateDialog">新增会员</el-button>
          <el-button v-if="admin.hasPermission('member:batch-control')" type="warning" @click="openBatchControlDialog">批量控制</el-button>
          <el-button v-if="admin.hasPermission('member:batch-vip')" type="warning" @click="openBatchVipDialog">等级修改</el-button>
          <el-button type="primary" :loading="loading" @click="loadMembers">刷新</el-button>
        </div>
      </div>
    </template>

    <el-form :model="filters" class="filter-form" inline>
      <el-form-item label="搜索">
        <el-input v-model="filters.keyword" clearable placeholder="账号 / ID / 邀请码" @keyup.enter="loadMembers" />
      </el-form-item>
      <el-form-item label="VIP">
        <el-select v-model="filters.vipLevel" clearable placeholder="全部" style="width: 120px">
          <el-option v-for="level in vipLevels" :key="level.levelNo" :label="`VIP${level.levelNo}`" :value="level.levelNo" />
        </el-select>
      </el-form-item>
      <el-form-item label="分组">
        <el-select v-model="filters.memberGroup" clearable filterable allow-create placeholder="全部" style="width: 150px">
          <el-option v-for="group in memberGroups" :key="group" :label="group" :value="group" />
        </el-select>
      </el-form-item>
      <el-form-item label="账号状态">
        <el-select v-model="filters.status" clearable placeholder="全部" style="width: 130px">
          <el-option label="正常" value="ACTIVE" />
          <el-option label="已禁用" value="DISABLED" />
        </el-select>
      </el-form-item>
      <el-form-item label="实名状态">
        <el-select v-model="filters.kycStatus" clearable placeholder="全部" style="width: 130px">
          <el-option label="未实名" value="UNVERIFIED" />
          <el-option label="待审核" value="PENDING" />
          <el-option label="已通过" value="VERIFIED" />
          <el-option label="已驳回" value="REJECTED" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="loadMembers">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </el-form-item>
    </el-form>

    <div class="filter-tags" v-if="filterOptions.length">
      <el-tag
        v-for="option in filterOptions"
        :key="option.key"
        class="filter-tag"
        :type="activeFilterKey(option.key) ? 'primary' : 'info'"
        effect="plain"
        @click="applyFilterOption(option.key)"
      >
        {{ option.label }} · {{ option.count }}
      </el-tag>
    </div>

    <el-table :data="members" border v-loading="loading" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="54" />
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column prop="account" label="账号" min-width="150" />
      <el-table-column label="VIP" width="90">
        <template #default="{ row }">VIP{{ row.vipLevel }}</template>
      </el-table-column>
      <el-table-column prop="memberGroup" label="分组" min-width="110" />
      <el-table-column prop="languageCode" label="语言" width="100" />
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'danger'">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="实名" width="120">
        <template #default="{ row }">
          <el-tag :type="kycTag(row.kycStatus)">{{ kycText(row.kycStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="业务开关" min-width="240">
        <template #default="{ row }">
          <div class="switch-tags">
            <el-tag :type="row.withdrawEnabled ? 'success' : 'danger'" size="small">提现{{ row.withdrawEnabled ? '开' : '关' }}</el-tag>
            <el-tag :type="row.taskEnabled ? 'success' : 'danger'" size="small">任务{{ row.taskEnabled ? '开' : '关' }}</el-tag>
            <el-tag :type="row.upgradeRebateEnabled ? 'success' : 'danger'" size="small">升级/返佣{{ row.upgradeRebateEnabled ? '开' : '关' }}</el-tag>
            <el-tag :type="row.inviteEnabled ? 'success' : 'danger'" size="small">邀请{{ row.inviteEnabled ? '开' : '关' }}</el-tag>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="inviteCode" label="邀请码" width="130" />
      <el-table-column prop="parentId" label="上级ID" width="100" />
      <el-table-column label="可用余额" width="160">
        <template #default="{ row }">{{ money(row.availableBalance) }}</template>
      </el-table-column>
      <el-table-column label="冻结余额" width="160">
        <template #default="{ row }">{{ money(row.frozenBalance) }}</template>
      </el-table-column>
      <el-table-column prop="createdAt" label="注册时间" min-width="180" />
      <el-table-column label="操作" width="390" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row)">详情</el-button>
          <el-button v-if="admin.hasPermission('member:write')" link type="primary" @click="openControlDialog(row)">控制</el-button>
          <el-button link type="primary" @click="changeKycStatus(row, 'VERIFIED')">实名通过</el-button>
          <el-button link type="warning" @click="changeKycStatus(row, 'REJECTED')">实名驳回</el-button>
          <el-button v-if="row.role === 'ADMIN' && admin.hasPermission('rbac:write')" link type="primary" @click="goRoleAssignment(row)">分配角色</el-button>
          <el-button v-if="row.status === 'ACTIVE'" link type="danger" @click="changeStatus(row, 'DISABLED')">禁用</el-button>
          <el-button v-else link type="success" @click="changeStatus(row, 'ACTIVE')">启用</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="createDialogVisible" title="新增会员" width="660px">
      <el-alert type="info" show-icon :closable="false" title="新增会员只创建账号和空钱包，不提供改钱、补单或模拟登录能力。" />
      <el-form :model="createForm" label-width="120px" class="section-card">
        <el-form-item label="账号" required>
          <el-input v-model="createForm.account" maxlength="64" placeholder="4-64 位账号" />
        </el-form-item>
        <el-form-item label="登录密码" required>
          <el-input v-model="createForm.password" type="password" maxlength="64" show-password placeholder="至少 6 位" />
        </el-form-item>
        <el-form-item label="VIP 等级">
          <el-select v-model="createForm.vipLevel" filterable>
            <el-option v-for="level in vipLevels" :key="level.levelNo" :label="`VIP${level.levelNo} · ${level.name}`" :value="level.levelNo" />
          </el-select>
        </el-form-item>
        <el-form-item label="会员分组">
          <el-input v-model="createForm.memberGroup" maxlength="64" placeholder="默认" />
        </el-form-item>
        <el-form-item label="语言">
          <el-input v-model="createForm.languageCode" maxlength="16" placeholder="zh-CN" />
        </el-form-item>
        <el-form-item label="账号状态">
          <el-radio-group v-model="createForm.status">
            <el-radio-button label="ACTIVE">正常</el-radio-button>
            <el-radio-button label="DISABLED">禁用</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="上级 ID">
          <el-input-number v-model="createForm.parentId" :min="1" :precision="0" controls-position="right" />
        </el-form-item>
        <el-form-item label="上级邀请码">
          <el-input v-model="createForm.parentInviteCode" maxlength="32" placeholder="可选，与上级 ID 二选一或保持一致" />
        </el-form-item>
        <el-form-item label="业务开关">
          <div class="switch-row">
            <el-switch v-model="createForm.withdrawEnabled" active-text="提现" />
            <el-switch v-model="createForm.taskEnabled" active-text="任务" />
            <el-switch v-model="createForm.upgradeRebateEnabled" active-text="升级/返佣" />
            <el-switch v-model="createForm.inviteEnabled" active-text="邀请" />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="createSaving" @click="submitCreateMember">确认新增</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="controlDialogVisible" title="会员控制" width="620px">
      <el-alert type="warning" show-icon :closable="false" title="控制项只影响后续业务准入，不回写历史订单、余额和账变。" />
      <el-form :model="controlForm" label-width="120px" class="section-card">
        <el-form-item label="会员">
          <el-tag type="info">{{ currentMember?.account }}</el-tag>
        </el-form-item>
        <el-form-item label="账号状态">
          <el-radio-group v-model="controlForm.status">
            <el-radio-button label="ACTIVE">正常</el-radio-button>
            <el-radio-button label="DISABLED">禁用</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="会员分组">
          <el-input v-model="controlForm.memberGroup" maxlength="64" />
        </el-form-item>
        <el-form-item label="语言">
          <el-input v-model="controlForm.languageCode" maxlength="16" />
        </el-form-item>
        <el-form-item label="业务开关">
          <div class="switch-row">
            <el-switch v-model="controlForm.withdrawEnabled" active-text="提现" />
            <el-switch v-model="controlForm.taskEnabled" active-text="任务" />
            <el-switch v-model="controlForm.upgradeRebateEnabled" active-text="升级/返佣" />
            <el-switch v-model="controlForm.inviteEnabled" active-text="邀请" />
          </div>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="controlForm.remark" maxlength="255" placeholder="例如：风控关闭提现、运营分组调整" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="controlDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="controlSaving" @click="submitMemberControls">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="batchControlDialogVisible" title="批量控制" width="680px">
      <el-alert type="warning" show-icon :closable="false" title="批量控制不提供改钱、补单、模拟登录；资金类动作仍走充值/提现审核和钱包账变链路。" />
      <el-form :model="batchControlForm" label-width="120px" class="section-card">
        <el-form-item label="选中会员">
          <el-tag type="info">已选 {{ selectedMembers.length }} 人</el-tag>
          <span class="form-tip">可不勾选，改用下方账号批量输入。</span>
        </el-form-item>
        <el-form-item label="会员账号">
          <el-input v-model="batchControlForm.accountsText" type="textarea" :rows="5" maxlength="4000" placeholder="一行一个账号；可与表格勾选会员合并处理" />
        </el-form-item>
        <el-form-item label="账号状态">
          <el-select v-model="batchControlForm.status" clearable placeholder="不改变">
            <el-option label="正常" value="ACTIVE" />
            <el-option label="已禁用" value="DISABLED" />
          </el-select>
        </el-form-item>
        <el-form-item label="会员分组">
          <el-input v-model="batchControlForm.memberGroup" maxlength="64" placeholder="留空不改变" />
        </el-form-item>
        <el-form-item label="语言">
          <el-input v-model="batchControlForm.languageCode" maxlength="16" placeholder="留空不改变" />
        </el-form-item>
        <el-form-item label="业务开关">
          <div class="tri-state-grid">
            <el-select v-model="batchControlForm.withdrawEnabled" placeholder="提现不改变">
              <el-option label="提现不改变" :value="undefined" />
              <el-option label="开启提现" :value="true" />
              <el-option label="关闭提现" :value="false" />
            </el-select>
            <el-select v-model="batchControlForm.taskEnabled" placeholder="任务不改变">
              <el-option label="任务不改变" :value="undefined" />
              <el-option label="开启任务" :value="true" />
              <el-option label="关闭任务" :value="false" />
            </el-select>
            <el-select v-model="batchControlForm.upgradeRebateEnabled" placeholder="升级/返佣不改变">
              <el-option label="升级/返佣不改变" :value="undefined" />
              <el-option label="开启升级/返佣" :value="true" />
              <el-option label="关闭升级/返佣" :value="false" />
            </el-select>
            <el-select v-model="batchControlForm.inviteEnabled" placeholder="邀请不改变">
              <el-option label="邀请不改变" :value="undefined" />
              <el-option label="开启邀请" :value="true" />
              <el-option label="关闭邀请" :value="false" />
            </el-select>
          </div>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="batchControlForm.remark" maxlength="255" placeholder="例如：风险账号批量关闭提现" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="batchControlDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="batchControlSaving" @click="submitBatchControls">确认控制</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="batchVipDialogVisible" title="批量等级修改" width="620px">
      <el-alert type="warning" show-icon :closable="false" title="该操作只修改会员 VIP 等级，不扣款、不补账变；请在备注中写明原因。" />
      <el-form :model="batchVipForm" label-width="120px" class="section-card">
        <el-form-item label="选中会员">
          <el-tag type="info">已选 {{ selectedMembers.length }} 人</el-tag>
          <span class="form-tip">可不勾选，改用下方账号批量输入。</span>
        </el-form-item>
        <el-form-item label="会员账号">
          <el-input v-model="batchVipForm.accountsText" type="textarea" :rows="5" maxlength="4000" placeholder="一行一个账号；可与表格勾选会员合并处理" />
        </el-form-item>
        <el-form-item label="目标等级" required>
          <el-select v-model="batchVipForm.targetVipLevel" placeholder="请选择 VIP 等级" filterable>
            <el-option v-for="level in vipLevels" :key="level.levelNo" :label="`VIP${level.levelNo} · ${level.name}${level.enabled ? '' : '（停用）'}`" :value="level.levelNo" />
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

    <el-drawer v-model="detailVisible" size="72%" title="会员详情">
      <div v-loading="detailLoading" v-if="memberDetail">
        <el-descriptions :column="3" border>
          <el-descriptions-item label="账号">{{ memberDetail.member.account }}</el-descriptions-item>
          <el-descriptions-item label="VIP">VIP{{ memberDetail.member.vipLevel }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ statusText(memberDetail.member.status) }}</el-descriptions-item>
          <el-descriptions-item label="实名">{{ kycText(memberDetail.member.kycStatus) }}</el-descriptions-item>
          <el-descriptions-item label="邀请码">{{ memberDetail.member.inviteCode }}</el-descriptions-item>
          <el-descriptions-item label="上级ID">{{ memberDetail.member.parentId || '-' }}</el-descriptions-item>
          <el-descriptions-item label="直属下级">{{ memberDetail.member.directCount }}</el-descriptions-item>
          <el-descriptions-item label="可用余额">{{ money(memberDetail.member.availableBalance) }}</el-descriptions-item>
          <el-descriptions-item label="冻结余额">{{ money(memberDetail.member.frozenBalance) }}</el-descriptions-item>
          <el-descriptions-item label="账变收入">{{ money(memberDetail.ledgerIncomeAmount) }}</el-descriptions-item>
          <el-descriptions-item label="账变支出">{{ money(memberDetail.ledgerOutcomeAmount) }}</el-descriptions-item>
          <el-descriptions-item label="最近登录IP">{{ memberDetail.member.lastLoginIp || '-' }}</el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left">直属下级</el-divider>
        <el-table :data="memberDetail.directMembers" border>
          <el-table-column prop="id" label="ID" width="90" />
          <el-table-column prop="account" label="账号" />
          <el-table-column label="VIP" width="90">
            <template #default="{ row }">VIP{{ row.vipLevel }}</template>
          </el-table-column>
          <el-table-column label="状态" width="110">
            <template #default="{ row }">{{ statusText(row.status) }}</template>
          </el-table-column>
          <el-table-column prop="createdAt" label="注册时间" />
        </el-table>

        <el-divider content-position="left">近期账变</el-divider>
        <el-table :data="memberDetail.recentLedgers" border>
          <el-table-column prop="id" label="ID" width="90" />
          <el-table-column prop="bizType" label="业务类型" min-width="150" />
          <el-table-column prop="bizNo" label="业务号" min-width="180" />
          <el-table-column label="方向" width="100">
            <template #default="{ row }">{{ directionText(row.direction) }}</template>
          </el-table-column>
          <el-table-column label="金额" width="150">
            <template #default="{ row }">{{ money(row.amount) }}</template>
          </el-table-column>
          <el-table-column label="余额" width="150">
            <template #default="{ row }">{{ money(row.balanceAfter) }}</template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="150" />
          <el-table-column prop="createdAt" label="时间" min-width="180" />
        </el-table>

        <el-divider content-position="left">登录轨迹</el-divider>
        <el-table :data="memberDetail.recentLoginLogs" border>
          <el-table-column prop="id" label="ID" width="90" />
          <el-table-column label="结果" width="100">
            <template #default="{ row }">{{ row.success ? '成功' : '失败' }}</template>
          </el-table-column>
          <el-table-column prop="failureReason" label="失败原因" min-width="130" />
          <el-table-column prop="ipAddress" label="IP" min-width="140" />
          <el-table-column prop="userAgent" label="User-Agent" min-width="260" />
          <el-table-column prop="createdAt" label="时间" min-width="180" />
        </el-table>
      </div>
    </el-drawer>
  </el-card>
</template>

<script setup lang="ts">
import { ElMessage, ElMessageBox } from 'element-plus'
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  api,
  type AdminMember,
  type AdminMemberFilters,
  type BatchUpdateMemberControlsPayload,
  type KycStatus,
  type MemberFilterOption,
  type MemberOpsDetail,
  type UserRole,
  type UserStatus,
  type VipLevel,
} from '../api'
import { useAdminStore } from '../stores/admin'

const router = useRouter()
const admin = useAdminStore()
const loading = ref(false)
const members = ref<AdminMember[]>([])
const vipLevels = ref<VipLevel[]>([])
const filterOptions = ref<MemberFilterOption[]>([])
const selectedMembers = ref<AdminMember[]>([])
const currentMember = ref<AdminMember>()
const memberDetail = ref<MemberOpsDetail>()
const detailVisible = ref(false)
const detailLoading = ref(false)
const createDialogVisible = ref(false)
const createSaving = ref(false)
const controlDialogVisible = ref(false)
const controlSaving = ref(false)
const batchControlDialogVisible = ref(false)
const batchControlSaving = ref(false)
const batchVipDialogVisible = ref(false)
const batchVipSaving = ref(false)

const filters = reactive<AdminMemberFilters>({})

const createForm = reactive({
  account: '',
  password: '',
  vipLevel: 0,
  parentId: undefined as number | undefined,
  parentInviteCode: '',
  status: 'ACTIVE' as UserStatus,
  languageCode: 'zh-CN',
  memberGroup: '默认',
  withdrawEnabled: true,
  taskEnabled: true,
  upgradeRebateEnabled: true,
  inviteEnabled: true,
})

const controlForm = reactive({
  status: 'ACTIVE' as UserStatus,
  languageCode: 'zh-CN',
  memberGroup: '默认',
  withdrawEnabled: true,
  taskEnabled: true,
  upgradeRebateEnabled: true,
  inviteEnabled: true,
  remark: '',
})

const batchControlForm = reactive({
  accountsText: '',
  status: undefined as UserStatus | undefined,
  languageCode: '',
  memberGroup: '',
  withdrawEnabled: undefined as boolean | undefined,
  taskEnabled: undefined as boolean | undefined,
  upgradeRebateEnabled: undefined as boolean | undefined,
  inviteEnabled: undefined as boolean | undefined,
  remark: '',
})

const batchVipForm = reactive({
  accountsText: '',
  targetVipLevel: undefined as number | undefined,
  remark: '',
})

const memberGroups = computed(() => filterOptions.value
  .filter((option) => option.key.startsWith('GROUP:'))
  .map((option) => option.label))

const money = (value: number) => Number(value).toFixed(8)

const roleText = (role: UserRole) => ({ MEMBER: '会员', ADMIN: '管理员' })[role]

const statusText = (status: UserStatus) => ({ ACTIVE: '正常', DISABLED: '已禁用' })[status]

const kycText = (status: KycStatus) => ({
  UNVERIFIED: '未实名',
  PENDING: '待审核',
  VERIFIED: '已通过',
  REJECTED: '已驳回',
})[status]

const kycTag = (status: KycStatus) => ({
  UNVERIFIED: 'info',
  PENDING: 'warning',
  VERIFIED: 'success',
  REJECTED: 'danger',
} as const)[status]

const directionText = (direction: 'IN' | 'OUT' | 'FREEZE' | 'UNFREEZE') => ({
  IN: '收入',
  OUT: '支出',
  FREEZE: '冻结',
  UNFREEZE: '解冻',
})[direction]

const loadMembers = async () => {
  try {
    loading.value = true
    members.value = await api.adminMembers(cleanFilters())
  } finally {
    loading.value = false
  }
}

const loadVipLevels = async () => {
  vipLevels.value = await api.adminVipLevels()
}

const loadFilterOptions = async () => {
  filterOptions.value = await api.memberFilterOptions()
}

const cleanFilters = (): AdminMemberFilters => ({
  keyword: filters.keyword?.trim() || undefined,
  vipLevel: filters.vipLevel,
  status: filters.status,
  kycStatus: filters.kycStatus,
  memberGroup: filters.memberGroup?.trim() || undefined,
})

const resetFilters = async () => {
  filters.keyword = undefined
  filters.vipLevel = undefined
  filters.status = undefined
  filters.kycStatus = undefined
  filters.memberGroup = undefined
  await loadMembers()
}

const activeFilterKey = (key: string) => {
  if (key === 'ALL') return filters.vipLevel === undefined && !filters.memberGroup
  if (key.startsWith('VIP')) return filters.vipLevel === Number(key.replace('VIP', ''))
  if (key.startsWith('GROUP:')) return filters.memberGroup === key.replace('GROUP:', '')
  return false
}

const applyFilterOption = async (key: string) => {
  if (key === 'ALL') {
    filters.vipLevel = undefined
    filters.memberGroup = undefined
  } else if (key.startsWith('VIP')) {
    filters.vipLevel = Number(key.replace('VIP', ''))
    filters.memberGroup = undefined
  } else if (key.startsWith('GROUP:')) {
    filters.memberGroup = key.replace('GROUP:', '')
    filters.vipLevel = undefined
  }
  await loadMembers()
}

const handleSelectionChange = (selection: AdminMember[]) => {
  selectedMembers.value = selection
}

const resetCreateForm = () => {
  createForm.account = ''
  createForm.password = ''
  createForm.vipLevel = 0
  createForm.parentId = undefined
  createForm.parentInviteCode = ''
  createForm.status = 'ACTIVE'
  createForm.languageCode = 'zh-CN'
  createForm.memberGroup = '默认'
  createForm.withdrawEnabled = true
  createForm.taskEnabled = true
  createForm.upgradeRebateEnabled = true
  createForm.inviteEnabled = true
}

const openCreateDialog = async () => {
  await loadVipLevels()
  resetCreateForm()
  createDialogVisible.value = true
}

const submitCreateMember = async () => {
  if (!createForm.account.trim() || !createForm.password.trim()) {
    ElMessage.warning('请填写账号和密码')
    return
  }
  try {
    createSaving.value = true
    await api.createAdminMember({
      account: createForm.account.trim(),
      password: createForm.password,
      vipLevel: createForm.vipLevel,
      parentId: createForm.parentId,
      parentInviteCode: createForm.parentInviteCode.trim() || undefined,
      status: createForm.status,
      languageCode: createForm.languageCode.trim() || undefined,
      memberGroup: createForm.memberGroup.trim() || undefined,
      withdrawEnabled: createForm.withdrawEnabled,
      taskEnabled: createForm.taskEnabled,
      upgradeRebateEnabled: createForm.upgradeRebateEnabled,
      inviteEnabled: createForm.inviteEnabled,
    })
    ElMessage.success('会员已新增')
    createDialogVisible.value = false
    await Promise.all([loadMembers(), loadFilterOptions()])
  } finally {
    createSaving.value = false
  }
}

const openControlDialog = (member: AdminMember) => {
  currentMember.value = member
  controlForm.status = member.status
  controlForm.languageCode = member.languageCode
  controlForm.memberGroup = member.memberGroup
  controlForm.withdrawEnabled = member.withdrawEnabled
  controlForm.taskEnabled = member.taskEnabled
  controlForm.upgradeRebateEnabled = member.upgradeRebateEnabled
  controlForm.inviteEnabled = member.inviteEnabled
  controlForm.remark = ''
  controlDialogVisible.value = true
}

const submitMemberControls = async () => {
  if (!currentMember.value) return
  try {
    controlSaving.value = true
    await api.updateMemberControls(currentMember.value.id, {
      status: controlForm.status,
      languageCode: controlForm.languageCode.trim() || undefined,
      memberGroup: controlForm.memberGroup.trim() || undefined,
      withdrawEnabled: controlForm.withdrawEnabled,
      taskEnabled: controlForm.taskEnabled,
      upgradeRebateEnabled: controlForm.upgradeRebateEnabled,
      inviteEnabled: controlForm.inviteEnabled,
      remark: controlForm.remark.trim() || undefined,
    })
    ElMessage.success('会员控制已更新')
    controlDialogVisible.value = false
    await Promise.all([loadMembers(), loadFilterOptions()])
  } finally {
    controlSaving.value = false
  }
}

const openBatchControlDialog = () => {
  batchControlForm.accountsText = ''
  batchControlForm.status = undefined
  batchControlForm.languageCode = ''
  batchControlForm.memberGroup = ''
  batchControlForm.withdrawEnabled = undefined
  batchControlForm.taskEnabled = undefined
  batchControlForm.upgradeRebateEnabled = undefined
  batchControlForm.inviteEnabled = undefined
  batchControlForm.remark = ''
  batchControlDialogVisible.value = true
}

const batchAccounts = (text: string) => Array.from(new Set(text
  .split(/\r?\n/)
  .map((account) => account.trim())
  .filter(Boolean)))

const submitBatchControls = async () => {
  const userIds = selectedMembers.value.map((member) => member.id)
  const accounts = batchAccounts(batchControlForm.accountsText)
  if (!userIds.length && !accounts.length) {
    ElMessage.warning('请选择会员或输入会员账号')
    return
  }
  const payload: BatchUpdateMemberControlsPayload = {
    userIds,
    accounts,
    status: batchControlForm.status,
    languageCode: batchControlForm.languageCode.trim() || undefined,
    memberGroup: batchControlForm.memberGroup.trim() || undefined,
    withdrawEnabled: batchControlForm.withdrawEnabled,
    taskEnabled: batchControlForm.taskEnabled,
    upgradeRebateEnabled: batchControlForm.upgradeRebateEnabled,
    inviteEnabled: batchControlForm.inviteEnabled,
    remark: batchControlForm.remark.trim() || undefined,
  }
  await ElMessageBox.confirm(`确认批量更新 ${userIds.length + accounts.length} 个目标的控制项？`, '批量控制确认', {
    confirmButtonText: '确认控制',
    cancelButtonText: '取消',
    type: 'warning',
  })
  try {
    batchControlSaving.value = true
    const result = await api.batchUpdateMemberControls(payload)
    const missingText = result.missingAccounts.length ? `，未匹配账号：${result.missingAccounts.join('、')}` : ''
    ElMessage.success(`已更新 ${result.updatedCount} 个会员${missingText}`)
    batchControlDialogVisible.value = false
    await Promise.all([loadMembers(), loadFilterOptions()])
  } finally {
    batchControlSaving.value = false
  }
}

const openBatchVipDialog = async () => {
  await loadVipLevels()
  const enabledLevels = vipLevels.value.filter((level) => level.enabled)
  const nextLevel = enabledLevels[enabledLevels.length - 1] ?? vipLevels.value[vipLevels.value.length - 1]
  batchVipForm.accountsText = ''
  batchVipForm.targetVipLevel = nextLevel?.levelNo
  batchVipForm.remark = ''
  batchVipDialogVisible.value = true
}

const submitBatchVip = async () => {
  const userIds = selectedMembers.value.map((member) => member.id)
  const accounts = batchAccounts(batchVipForm.accountsText)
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
    await Promise.all([loadMembers(), loadFilterOptions()])
  } finally {
    batchVipSaving.value = false
  }
}

const openDetail = async (member: AdminMember) => {
  currentMember.value = member
  detailVisible.value = true
  try {
    detailLoading.value = true
    memberDetail.value = await api.adminMemberDetail(member.id)
  } finally {
    detailLoading.value = false
  }
}

const goKycReview = async () => {
  await router.push('/kyc-reviews')
}

const goAccountSecurity = async () => {
  await router.push('/account-security')
}

const goRoleAssignment = async (member: AdminMember) => {
  await router.push({ path: '/rbac', query: { userId: member.id } })
}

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

onMounted(async () => {
  await Promise.all([loadVipLevels(), loadFilterOptions(), loadMembers()])
})
</script>

<style scoped>
.header-actions,
.switch-row,
.switch-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
}

.filter-form {
  margin-bottom: 12px;
}

.filter-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}

.filter-tag {
  cursor: pointer;
}

.tri-state-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
  width: 100%;
}

.form-tip {
  margin-left: 8px;
  color: #909399;
  font-size: 12px;
}
</style>
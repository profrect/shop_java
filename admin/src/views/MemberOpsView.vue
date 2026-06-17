<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>会员运营</span>
        <el-button :loading="loading" @click="loadAll">刷新</el-button>
      </div>
    </template>

    <el-alert
      type="info"
      show-icon
      :closable="false"
      title="会员运营页只读聚合会员、钱包流水、登录轨迹和团队数据；调整等级请继续走会员管理的批量等级入口。"
    />

    <section class="page-grid section-card">
      <el-card class="metric-card" shadow="never">
        <span>会员总数</span>
        <strong>{{ overview?.totalMembers ?? 0 }}</strong>
        <small>包含正常和禁用账号</small>
      </el-card>
      <el-card class="metric-card" shadow="never">
        <span>正常会员</span>
        <strong>{{ overview?.activeMembers ?? 0 }}</strong>
        <small>可登录和参与业务</small>
      </el-card>
      <el-card class="metric-card" shadow="never">
        <span>实名通过</span>
        <strong>{{ overview?.kycVerifiedMembers ?? 0 }}</strong>
        <small>提现准入参考口径</small>
      </el-card>
      <el-card class="metric-card" shadow="never">
        <span>钱包余额</span>
        <strong>{{ money(overview?.totalAvailableBalance ?? 0) }}</strong>
        <small>冻结：{{ money(overview?.totalFrozenBalance ?? 0) }}</small>
      </el-card>
    </section>

    <div class="section-toolbar member-ops-toolbar">
      <el-input v-model="keyword" placeholder="搜索账号 / 邀请码 / IP" clearable />
      <el-select v-model="statusFilter" clearable placeholder="账号状态">
        <el-option label="正常" value="ACTIVE" />
        <el-option label="禁用" value="DISABLED" />
      </el-select>
      <el-select v-model="kycFilter" clearable placeholder="实名状态">
        <el-option label="未实名" value="UNVERIFIED" />
        <el-option label="待审核" value="PENDING" />
        <el-option label="已通过" value="VERIFIED" />
        <el-option label="已驳回" value="REJECTED" />
      </el-select>
    </div>

    <el-table :data="filteredMembers" border v-loading="loading" class="section-card">
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column prop="account" label="账号" min-width="140" />
      <el-table-column label="VIP" width="90">
        <template #default="{ row }">VIP{{ row.vipLevel }}</template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'danger'">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="实名" width="120">
        <template #default="{ row }">{{ kycText(row.kycStatus) }}</template>
      </el-table-column>
      <el-table-column prop="directCount" label="直属" width="90" />
      <el-table-column label="可用余额" min-width="140">
        <template #default="{ row }">{{ money(row.availableBalance) }}</template>
      </el-table-column>
      <el-table-column label="冻结余额" min-width="140">
        <template #default="{ row }">{{ money(row.frozenBalance) }}</template>
      </el-table-column>
      <el-table-column prop="lastLoginIp" label="最近 IP" min-width="140" show-overflow-tooltip />
      <el-table-column prop="lastLoginAt" label="最近登录" min-width="180" />
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-drawer v-model="detailVisible" title="会员运营详情" size="720px">
      <section v-if="detailLoading" class="section-card">
        <el-skeleton :rows="6" animated />
      </section>
      <template v-else-if="detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="账号">{{ detail.member.account }}</el-descriptions-item>
          <el-descriptions-item label="VIP">VIP{{ detail.member.vipLevel }}</el-descriptions-item>
          <el-descriptions-item label="账号状态">{{ statusText(detail.member.status) }}</el-descriptions-item>
          <el-descriptions-item label="实名状态">{{ kycText(detail.member.kycStatus) }}</el-descriptions-item>
          <el-descriptions-item label="可用余额">{{ money(detail.member.availableBalance) }}</el-descriptions-item>
          <el-descriptions-item label="冻结余额">{{ money(detail.member.frozenBalance) }}</el-descriptions-item>
          <el-descriptions-item label="近期收入">{{ money(detail.ledgerIncomeAmount) }}</el-descriptions-item>
          <el-descriptions-item label="近期支出/冻结">{{ money(detail.ledgerOutcomeAmount) }}</el-descriptions-item>
        </el-descriptions>

        <el-tabs class="section-card">
          <el-tab-pane label="近期账变">
            <el-table :data="detail.recentLedgers" border>
              <el-table-column prop="bizType" label="业务" width="120" />
              <el-table-column prop="bizNo" label="单号" min-width="180" show-overflow-tooltip />
              <el-table-column label="方向" width="100">
                <template #default="{ row }">{{ ledgerDirectionText(row.direction) }}</template>
              </el-table-column>
              <el-table-column label="金额" width="140">
                <template #default="{ row }">{{ money(row.amount) }}</template>
              </el-table-column>
              <el-table-column label="余额快照" width="140">
                <template #default="{ row }">{{ money(row.balanceAfter) }}</template>
              </el-table-column>
              <el-table-column prop="createdAt" label="时间" min-width="180" />
            </el-table>
          </el-tab-pane>
          <el-tab-pane label="登录轨迹">
            <el-table :data="detail.recentLoginLogs" border>
              <el-table-column prop="createdAt" label="时间" min-width="180" />
              <el-table-column prop="ipAddress" label="IP" min-width="140" />
              <el-table-column label="结果" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.success ? 'success' : 'danger'">{{ row.success ? '成功' : '失败' }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="failureReason" label="失败原因" min-width="140" />
              <el-table-column prop="userAgent" label="UA" min-width="220" show-overflow-tooltip />
            </el-table>
          </el-tab-pane>
          <el-tab-pane label="直属团队">
            <el-table :data="detail.directMembers" border>
              <el-table-column prop="id" label="ID" width="90" />
              <el-table-column prop="account" label="账号" min-width="140" />
              <el-table-column label="VIP" width="90">
                <template #default="{ row }">VIP{{ row.vipLevel }}</template>
              </el-table-column>
              <el-table-column label="状态" width="110">
                <template #default="{ row }">{{ statusText(row.status) }}</template>
              </el-table-column>
              <el-table-column prop="createdAt" label="注册时间" min-width="180" />
            </el-table>
          </el-tab-pane>
        </el-tabs>
      </template>
    </el-drawer>
  </el-card>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { api, type KycStatus, type MemberOpsDetail, type MemberOpsMember, type MemberOpsOverview, type UserStatus } from '../api'

const loading = ref(false)
const detailLoading = ref(false)
const overview = ref<MemberOpsOverview | null>(null)
const members = ref<MemberOpsMember[]>([])
const detail = ref<MemberOpsDetail | null>(null)
const detailVisible = ref(false)
const keyword = ref('')
const statusFilter = ref<UserStatus | ''>('')
const kycFilter = ref<KycStatus | ''>('')

const money = (value: number) => Number(value).toFixed(8)
const statusText = (value: UserStatus) => ({ ACTIVE: '正常', DISABLED: '禁用' })[value] ?? value
const kycText = (value: KycStatus) => ({ UNVERIFIED: '未实名', PENDING: '待审核', VERIFIED: '已通过', REJECTED: '已驳回' })[value] ?? value
const ledgerDirectionText = (value: string) => ({ IN: '收入', OUT: '支出', FREEZE: '冻结', UNFREEZE: '解冻' })[value] ?? value

const filteredMembers = computed(() => {
  const key = keyword.value.trim().toLowerCase()
  return members.value.filter((member) => {
    const matchedKeyword = !key
      || member.account.toLowerCase().includes(key)
      || member.inviteCode.toLowerCase().includes(key)
      || (member.lastLoginIp ?? '').toLowerCase().includes(key)
    const matchedStatus = !statusFilter.value || member.status === statusFilter.value
    const matchedKyc = !kycFilter.value || member.kycStatus === kycFilter.value
    return matchedKeyword && matchedStatus && matchedKyc
  })
})

const loadAll = async () => {
  try {
    loading.value = true
    const [overviewData, memberData] = await Promise.all([
      api.memberOpsOverview(),
      api.memberOpsMembers(),
    ])
    overview.value = overviewData
    members.value = memberData
  } finally {
    loading.value = false
  }
}

const openDetail = async (member: MemberOpsMember) => {
  detailVisible.value = true
  detail.value = null
  try {
    detailLoading.value = true
    detail.value = await api.memberOpsDetail(member.id)
  } finally {
    detailLoading.value = false
  }
}

onMounted(loadAll)
</script>
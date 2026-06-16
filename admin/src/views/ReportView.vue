<template>
  <el-card shadow="never" v-loading="loading">
    <template #header>
      <div class="card-header">
        <span>报表管理</span>
        <div>
          <el-button :loading="exporting" @click="exportCommissions">导出返佣明细</el-button>
          <el-button type="primary" :loading="loading" @click="loadReports">刷新</el-button>
        </div>
      </div>
    </template>

    <div class="report-grid">
      <el-card v-for="item in summaryCards" :key="item.title" shadow="never" class="metric-card">
        <span>{{ item.title }}</span>
        <strong>{{ item.value }}</strong>
        <small>{{ item.desc }}</small>
      </el-card>
    </div>

    <el-card shadow="never" class="section-card">
      <template #header>财务口径</template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="钱包可用余额">{{ money(overview?.walletAvailableBalance) }}</el-descriptions-item>
        <el-descriptions-item label="钱包冻结余额">{{ money(overview?.walletFrozenBalance) }}</el-descriptions-item>
        <el-descriptions-item label="已审充值金额">{{ money(overview?.approvedRechargeAmount) }}</el-descriptions-item>
        <el-descriptions-item label="待审充值笔数">{{ overview?.pendingRechargeOrders ?? 0 }}</el-descriptions-item>
        <el-descriptions-item label="已通过提现金额">{{ money(overview?.approvedWithdrawAmount) }}</el-descriptions-item>
        <el-descriptions-item label="待审提现笔数">{{ overview?.pendingWithdrawOrders ?? 0 }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card shadow="never" class="section-card">
      <template #header>任务与返佣口径</template>
      <el-table :data="businessRows" border>
        <el-table-column prop="label" label="指标" min-width="180" />
        <el-table-column prop="value" label="数值" min-width="160" />
        <el-table-column prop="desc" label="说明" min-width="260" />
      </el-table>
    </el-card>

    <el-card shadow="never" class="section-card">
      <template #header>
        <div class="card-header">
          <span>财务日报</span>
          <el-button :loading="exporting" @click="exportFinancialDaily">导出财务日报</el-button>
        </div>
      </template>
      <el-table :data="financialDailyReports" border>
        <el-table-column prop="reportDate" label="日期" width="120" />
        <el-table-column prop="registeredMembers" label="新增会员" width="100" />
        <el-table-column prop="approvedRechargeCount" label="通过充值笔数" width="120" />
        <el-table-column label="通过充值金额" min-width="160">
          <template #default="{ row }">{{ money(row.approvedRechargeAmount) }}</template>
        </el-table-column>
        <el-table-column prop="pendingRechargeCount" label="待审充值" width="100" />
        <el-table-column prop="approvedWithdrawCount" label="通过提现笔数" width="120" />
        <el-table-column label="通过提现金额" min-width="160">
          <template #default="{ row }">{{ money(row.approvedWithdrawAmount) }}</template>
        </el-table-column>
        <el-table-column prop="pendingWithdrawCount" label="待审提现" width="100" />
        <el-table-column label="任务奖励" min-width="150">
          <template #default="{ row }">{{ money(row.taskRewardAmount) }}</template>
        </el-table-column>
        <el-table-column label="邀请返佣" min-width="150">
          <template #default="{ row }">{{ money(row.commissionAmount) }}</template>
        </el-table-column>
        <el-table-column label="运营奖励" min-width="150">
          <template #default="{ row }">{{ money(row.operationRewardAmount) }}</template>
        </el-table-column>
        <el-table-column label="充提净额" min-width="150">
          <template #default="{ row }">{{ money(row.netRechargeWithdrawAmount) }}</template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card shadow="never" class="section-card">
      <template #header>
        <div class="card-header">
          <span>代理列表</span>
          <el-button :loading="exporting" @click="exportAgents">导出代理列表</el-button>
        </div>
      </template>
      <el-table :data="agentReports" border>
        <el-table-column prop="userId" label="会员ID" width="100" />
        <el-table-column prop="account" label="账号" min-width="150" />
        <el-table-column label="VIP" width="90">
          <template #default="{ row }">VIP{{ row.vipLevel }}</template>
        </el-table-column>
        <el-table-column prop="parentId" label="上级ID" width="110" />
        <el-table-column prop="directCount" label="直属人数" width="110" />
        <el-table-column prop="secondLevelCount" label="二级人数" width="110" />
        <el-table-column prop="totalTeamCount" label="团队总人数" width="120" />
        <el-table-column label="自充金额" min-width="150">
          <template #default="{ row }">{{ money(row.ownRechargeAmount) }}</template>
        </el-table-column>
        <el-table-column label="直属充值" min-width="150">
          <template #default="{ row }">{{ money(row.directRechargeAmount) }}</template>
        </el-table-column>
        <el-table-column label="团队充值" min-width="150">
          <template #default="{ row }">{{ money(row.teamRechargeAmount) }}</template>
        </el-table-column>
        <el-table-column label="团队任务收益" min-width="150">
          <template #default="{ row }">{{ money(row.teamTaskRewardAmount) }}</template>
        </el-table-column>
        <el-table-column label="返佣金额" min-width="150">
          <template #default="{ row }">{{ money(row.commissionAmount) }}</template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card shadow="never" class="section-card">
      <template #header>
        <div class="card-header">
          <span>充值返利排行</span>
          <el-button :loading="exporting" @click="exportRechargeRebates">导出充值返利排行</el-button>
        </div>
      </template>
      <el-table :data="rechargeRebateRankings" border>
        <el-table-column prop="rankNo" label="排名" width="90" />
        <el-table-column prop="userId" label="会员ID" width="100" />
        <el-table-column prop="account" label="账号" min-width="150" />
        <el-table-column label="VIP" width="90">
          <template #default="{ row }">VIP{{ row.vipLevel }}</template>
        </el-table-column>
        <el-table-column prop="directCount" label="直属人数" width="110" />
        <el-table-column prop="totalTeamCount" label="团队总人数" width="120" />
        <el-table-column label="自充金额" min-width="150">
          <template #default="{ row }">{{ money(row.ownRechargeAmount) }}</template>
        </el-table-column>
        <el-table-column label="团队充值" min-width="150">
          <template #default="{ row }">{{ money(row.teamRechargeAmount) }}</template>
        </el-table-column>
        <el-table-column label="返佣金额" min-width="150">
          <template #default="{ row }">{{ money(row.commissionAmount) }}</template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card shadow="never" class="section-card">
      <template #header>
        <div class="card-header">
          <span>综合统计报表</span>
          <el-button :loading="exporting" @click="exportStatistics">导出综合统计</el-button>
        </div>
      </template>
      <el-table :data="statisticsReports" border>
        <el-table-column prop="module" label="模块" width="120" />
        <el-table-column prop="metric" label="指标" min-width="150" />
        <el-table-column prop="countValue" label="数量" width="120" />
        <el-table-column label="金额" min-width="150">
          <template #default="{ row }">{{ money(row.amountValue) }}</template>
        </el-table-column>
        <el-table-column prop="description" label="说明" min-width="320" />
      </el-table>
    </el-card>

    <el-card shadow="never" class="section-card">
      <template #header>
        <div class="card-header">
          <span>团队返佣报表</span>
          <span class="muted">按直属团队、二级团队和已结算返佣倒序展示</span>
        </div>
      </template>
      <el-descriptions :column="3" border class="team-summary">
        <el-descriptions-item label="团队长数量">{{ teamSummary.leaderCount }}</el-descriptions-item>
        <el-descriptions-item label="直属成员数">{{ teamSummary.directCount }}</el-descriptions-item>
        <el-descriptions-item label="二级成员数">{{ teamSummary.secondLevelCount }}</el-descriptions-item>
        <el-descriptions-item label="返佣笔数">{{ teamSummary.commissionCount }}</el-descriptions-item>
        <el-descriptions-item label="返佣金额">{{ money(teamSummary.commissionAmount) }}</el-descriptions-item>
        <el-descriptions-item label="下级收益基数">{{ money(teamSummary.commissionBaseAmount) }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="teamReports" border class="team-table">
        <el-table-column prop="userId" label="会员ID" width="100" />
        <el-table-column prop="account" label="账号" min-width="150" />
        <el-table-column label="VIP" width="90">
          <template #default="{ row }">VIP{{ row.vipLevel }}</template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'danger'">{{ row.status === 'ACTIVE' ? '正常' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="parentId" label="上级ID" width="110" />
        <el-table-column prop="directCount" label="直属人数" width="110" />
        <el-table-column prop="secondLevelCount" label="二级人数" width="110" />
        <el-table-column prop="commissionCount" label="返佣笔数" width="110" />
        <el-table-column label="返佣金额" min-width="170">
          <template #default="{ row }">{{ money(row.commissionAmount) }}</template>
        </el-table-column>
        <el-table-column label="下级收益基数" min-width="170">
          <template #default="{ row }">{{ money(row.commissionBaseAmount) }}</template>
        </el-table-column>
        <el-table-column label="注册时间" min-width="180">
          <template #default="{ row }">{{ dateTime(row.joinedAt) }}</template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card shadow="never" class="section-card">
      <template #header>
        <div class="card-header">
          <span>团队层级树</span>
          <span class="muted">按当前邀请关系展示上下级结构</span>
        </div>
      </template>
      <el-table :data="teamTree" row-key="userId" border default-expand-all>
        <el-table-column prop="account" label="账号" min-width="180" />
        <el-table-column prop="userId" label="会员ID" width="100" />
        <el-table-column prop="parentId" label="上级ID" width="110" />
        <el-table-column label="VIP" width="90">
          <template #default="{ row }">VIP{{ row.vipLevel }}</template>
        </el-table-column>
        <el-table-column prop="directCount" label="直属人数" width="110" />
        <el-table-column prop="totalTeamCount" label="团队总人数" width="120" />
        <el-table-column prop="commissionCount" label="返佣笔数" width="110" />
        <el-table-column label="返佣金额" min-width="160">
          <template #default="{ row }">{{ money(row.commissionAmount) }}</template>
        </el-table-column>
        <el-table-column label="注册时间" min-width="180">
          <template #default="{ row }">{{ dateTime(row.joinedAt) }}</template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card shadow="never" class="section-card">
      <template #header>
        <div class="card-header">
          <span>返佣明细</span>
          <span class="muted">展示每一笔已生成返佣的来源业务</span>
        </div>
      </template>
      <el-table :data="commissionDetails" border>
        <el-table-column prop="id" label="记录ID" width="100" />
        <el-table-column prop="account" label="上级账号" min-width="150" />
        <el-table-column prop="sourceAccount" label="来源账号" min-width="150" />
        <el-table-column prop="sourceBizNo" label="来源业务号" min-width="180" show-overflow-tooltip />
        <el-table-column label="收益基数" min-width="150">
          <template #default="{ row }">{{ money(row.baseAmount) }}</template>
        </el-table-column>
        <el-table-column label="返佣比例" width="120">
          <template #default="{ row }">{{ rate(row.rate) }}</template>
        </el-table-column>
        <el-table-column label="返佣金额" min-width="150">
          <template #default="{ row }">{{ money(row.amount) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="110" />
        <el-table-column label="创建时间" min-width="180">
          <template #default="{ row }">{{ dateTime(row.createdAt) }}</template>
        </el-table-column>
      </el-table>
    </el-card>
  </el-card>
</template>

<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { computed, onMounted, ref } from 'vue'
import {
  api,
  type AdminAgentReport,
  type AdminCommissionDetailReport,
  type AdminFinancialDailyReport,
  type AdminRechargeRebateRankingReport,
  type AdminReportOverview,
  type AdminStatisticsReport,
  type AdminTeamCommissionReport,
  type AdminTeamTreeNode,
} from '../api'

const loading = ref(false)
const exporting = ref(false)
const overview = ref<AdminReportOverview | null>(null)
const teamReports = ref<AdminTeamCommissionReport[]>([])
const teamTree = ref<AdminTeamTreeNode[]>([])
const commissionDetails = ref<AdminCommissionDetailReport[]>([])
const financialDailyReports = ref<AdminFinancialDailyReport[]>([])
const agentReports = ref<AdminAgentReport[]>([])
const rechargeRebateRankings = ref<AdminRechargeRebateRankingReport[]>([])
const statisticsReports = ref<AdminStatisticsReport[]>([])

// 报表金额统一按钱包精度展示，避免运营在不同页面看到不同精度。
const money = (value?: number) => `${Number(value ?? 0).toFixed(8)} USDT`

// 返佣比例保留 6 位小数，和 VIP 返佣系数配置精度保持一致。
const rate = (value?: number) => Number(value ?? 0).toFixed(6)

// 时间统一转成本地格式，后台报表只负责展示，不参与任何结算判断。
const dateTime = (value?: string) => value ? new Date(value).toLocaleString() : '-'

// CSV 下载统一使用浏览器 Blob，文件内容完全来自后端报表口径。
const downloadCsv = (blob: Blob, filename: string) => {
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  link.click()
  URL.revokeObjectURL(url)
}

// 顶部摘要聚合最常看的运营指标，详细财务和业务口径放在下方分区。
const summaryCards = computed(() => [
  { title: '会员总数', value: String(overview.value?.totalMembers ?? 0), desc: `正常 ${overview.value?.activeMembers ?? 0} · 禁用 ${overview.value?.disabledMembers ?? 0}` },
  { title: '钱包余额', value: money(overview.value?.walletAvailableBalance), desc: `冻结 ${money(overview.value?.walletFrozenBalance)}` },
  { title: '任务收益', value: money(overview.value?.approvedTaskRewardAmount), desc: `已结算 ${overview.value?.approvedTaskRecords ?? 0} 条` },
  { title: '邀请返佣', value: money(overview.value?.settledCommissionAmount), desc: `已结算 ${overview.value?.settledCommissionCount ?? 0} 条` },
])

// 业务明细表固定解释统计口径，避免运营把待提交、待结算和已结算任务混为同一口径。
const businessRows = computed(() => [
  { label: '启用任务数', value: overview.value?.enabledTaskCount ?? 0, desc: '当前会出现在前台任务大厅的任务配置数量' },
  { label: '停用任务数', value: overview.value?.disabledTaskCount ?? 0, desc: '后台保留但前台不可领取的任务配置数量' },
  { label: '已领取未提交', value: overview.value?.claimedTaskRecords ?? 0, desc: '用户已领取但尚未提交凭证的任务记录' },
  { label: '已提交待结算', value: overview.value?.submittedTaskRecords ?? 0, desc: '用户已提交，等待后端结算状态推进的任务记录' },
  { label: '已结算任务', value: overview.value?.approvedTaskRecords ?? 0, desc: '已经发放任务收益的任务记录数量' },
  { label: '已结算返佣', value: overview.value?.settledCommissionCount ?? 0, desc: '下级任务收益触发并已入账的上级返佣记录数量' },
])

// 团队汇总只聚合后端返回的只读报表，不在前端重新推导邀请关系。
const teamSummary = computed(() => teamReports.value.reduce((summary, row) => ({
  leaderCount: summary.leaderCount + 1,
  directCount: summary.directCount + row.directCount,
  secondLevelCount: summary.secondLevelCount + row.secondLevelCount,
  commissionCount: summary.commissionCount + row.commissionCount,
  commissionAmount: summary.commissionAmount + row.commissionAmount,
  commissionBaseAmount: summary.commissionBaseAmount + row.commissionBaseAmount,
}), {
  leaderCount: 0,
  directCount: 0,
  secondLevelCount: 0,
  commissionCount: 0,
  commissionAmount: 0,
  commissionBaseAmount: 0,
}))

// 读取后台报表时并行加载总览、团队、财务、代理、排行和统计，保证页面刷新后的口径一致。
const loadReports = async () => {
  try {
    loading.value = true
    const [overviewData, teamData, treeData, detailData, dailyData, agentData, rebateData, statisticsData] = await Promise.all([
      api.adminReportOverview(),
      api.adminTeamCommissionReports(),
      api.adminTeamTree(),
      api.adminCommissionDetails(),
      api.adminFinancialDailyReports(),
      api.adminAgentReports(),
      api.adminRechargeRebateRankings(),
      api.adminStatisticsReports(),
    ])
    overview.value = overviewData
    teamReports.value = teamData
    teamTree.value = treeData
    commissionDetails.value = detailData
    financialDailyReports.value = dailyData
    agentReports.value = agentData
    rechargeRebateRankings.value = rebateData
    statisticsReports.value = statisticsData
  } finally {
    loading.value = false
  }
}

// 返佣明细导出使用后端 CSV，前端只负责触发下载，避免两端导出口径不一致。
const exportCommissions = async () => {
  try {
    exporting.value = true
    const response = await api.exportCommissionDetails()
    downloadCsv(response.data, 'commission-details.csv')
    ElMessage.success('返佣明细已导出')
  } finally {
    exporting.value = false
  }
}

// 财务日报导出使用后端 CSV，保证下载文件和页面统计同源。
const exportFinancialDaily = async () => {
  try {
    exporting.value = true
    const response = await api.exportFinancialDailyReports()
    downloadCsv(response.data, 'financial-daily.csv')
    ElMessage.success('财务日报已导出')
  } finally {
    exporting.value = false
  }
}

// 代理列表导出使用后端 CSV，团队范围和页面展示保持一致。
const exportAgents = async () => {
  try {
    exporting.value = true
    const response = await api.exportAgentReports()
    downloadCsv(response.data, 'agent-reports.csv')
    ElMessage.success('代理列表已导出')
  } finally {
    exporting.value = false
  }
}

// 充值返利排行导出使用后端 CSV，导出动作不触发任何返利发放。
const exportRechargeRebates = async () => {
  try {
    exporting.value = true
    const response = await api.exportRechargeRebateRankings()
    downloadCsv(response.data, 'recharge-rebate-rankings.csv')
    ElMessage.success('充值返利排行已导出')
  } finally {
    exporting.value = false
  }
}

// 综合统计导出使用后端 CSV，避免前端自行拼装造成口径分裂。
const exportStatistics = async () => {
  try {
    exporting.value = true
    const response = await api.exportStatisticsReports()
    downloadCsv(response.data, 'statistics-reports.csv')
    ElMessage.success('综合统计已导出')
  } finally {
    exporting.value = false
  }
}

// 进入报表页立即加载真实数据，替代早期占位报表。
onMounted(loadReports)
</script>
<template>
  <div class="page-grid" v-loading="loading">
    <el-card v-for="card in cards" :key="card.title" shadow="never" class="metric-card">
      <span>{{ card.title }}</span>
      <strong>{{ card.value }}</strong>
      <small>{{ card.desc }}</small>
    </el-card>
  </div>

  <el-card shadow="never" class="section-card">
    <template #header>
      <div class="card-header">
        <span>待处理提醒</span>
        <el-button type="primary" @click="router.push('/orders')">去审核订单</el-button>
      </div>
    </template>
    <div class="notification-reminder-grid">
      <div>
        <span>待审充值</span>
        <strong>{{ notificationOverview?.pendingRechargeOrders ?? 0 }}</strong>
        <small>只读统计充值订单 PENDING 状态</small>
      </div>
      <div>
        <span>待审提现</span>
        <strong>{{ notificationOverview?.pendingWithdrawOrders ?? 0 }}</strong>
        <small>只读统计提现订单 PENDING 状态</small>
      </div>
      <div>
        <span>总待处理</span>
        <strong>{{ notificationOverview?.totalPendingOrders ?? 0 }}</strong>
        <small>实时聚合，不生成提醒数据</small>
      </div>
    </div>
  </el-card>

  <el-card shadow="never" class="section-card">
    <template #header>
      <div class="card-header">
        <span>服务状态</span>
        <el-button :loading="loading" @click="loadDashboard">刷新</el-button>
      </div>
    </template>
    <el-descriptions :column="2" border>
      <el-descriptions-item label="后端服务">{{ health?.service ?? '-' }}</el-descriptions-item>
      <el-descriptions-item label="服务状态">{{ health?.status ?? '-' }}</el-descriptions-item>
      <el-descriptions-item label="Redis">{{ health?.redis ?? '-' }}</el-descriptions-item>
      <el-descriptions-item label="检查时间">{{ health?.time ?? '-' }}</el-descriptions-item>
    </el-descriptions>
  </el-card>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { api, type AdminNotificationOverview, type AdminReportOverview, type HealthInfo } from '../api'

const router = useRouter()

const loading = ref(false)
const health = ref<HealthInfo | null>(null)
const overview = ref<AdminReportOverview | null>(null)
const notificationOverview = ref<AdminNotificationOverview | null>(null)

// 金额统一保留 8 位小数，和钱包账变、充值提现审核列表保持一致。
const money = (value?: number) => `${Number(value ?? 0).toFixed(8)} USDT`

// 控制台卡片只展示最关键运营指标，详细拆分进入报表页查看。
const cards = computed(() => [
  { title: '会员总数', value: String(overview.value?.totalMembers ?? 0), desc: `正常 ${overview.value?.activeMembers ?? 0} · 禁用 ${overview.value?.disabledMembers ?? 0}` },
  { title: '已审充值', value: money(overview.value?.approvedRechargeAmount), desc: `待审充值 ${overview.value?.pendingRechargeOrders ?? 0} 笔` },
  { title: '待审提现', value: String(overview.value?.pendingWithdrawOrders ?? 0), desc: `已出款 ${money(overview.value?.approvedWithdrawAmount)}` },
  { title: '任务收益', value: money(overview.value?.approvedTaskRewardAmount), desc: `已结算任务 ${overview.value?.approvedTaskRecords ?? 0} 条` },
])

// 并行读取健康检查和基础报表，避免控制台指标和服务状态分开刷新造成误判。
const loadDashboard = async () => {
  try {
    loading.value = true
    const [healthInfo, reportOverview, nextNotificationOverview] = await Promise.all([
      api.health().catch(() => null),
      api.adminReportOverview(),
      api.adminNotificationOverview(),
    ])
    health.value = healthInfo
    overview.value = reportOverview
    notificationOverview.value = nextNotificationOverview
  } finally {
    loading.value = false
  }
}

// 进入控制台立即加载实时概况，替代早期静态占位卡片。
onMounted(loadDashboard)
</script>
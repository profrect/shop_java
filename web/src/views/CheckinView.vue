<template>
  <main class="app-shell with-nav">
    <van-nav-bar title="每日签到" fixed placeholder />

    <section class="checkin-hero">
      <span class="eyebrow">DAILY CHECK-IN</span>
      <h1>{{ status?.checkedToday ? '今日已签到' : '今日待签到' }}</h1>
      <p>{{ status?.config.description || '每日签到奖励会直接进入可用余额，并保留钱包账变流水。' }}</p>
      <div class="checkin-reward-card">
        <span>今日奖励</span>
        <strong>{{ money(status?.config.rewardAmount ?? 0) }} USDT</strong>
      </div>
      <van-button
        round
        block
        type="primary"
        :loading="checking"
        :disabled="!status?.config.enabled || status?.checkedToday"
        @click="submitCheckin"
      >
        {{ checkinButtonText }}
      </van-button>
    </section>

    <section class="checkin-summary">
      <div>
        <span>累计签到</span>
        <strong>{{ totalCount }} 天</strong>
      </div>
      <div>
        <span>累计奖励</span>
        <strong>{{ money(totalReward) }}</strong>
      </div>
      <div>
        <span>连续签到</span>
        <strong>{{ streakCount }} 天</strong>
      </div>
    </section>

    <section v-if="status?.todayRecord" class="panel checkin-today-card">
      <div class="section-title compact-title">
        <div>
          <h2>今日记录</h2>
          <p>签到奖励已按业务单号入账，可在钱包流水核对。</p>
        </div>
      </div>
      <van-cell :title="status.todayRecord.bizNo" :label="dateTime(status.todayRecord.createdAt)">
        <template #value>
          <strong class="money">+{{ money(status.todayRecord.rewardAmount) }}</strong>
          <small>{{ status.todayRecord.checkinDate }}</small>
        </template>
      </van-cell>
    </section>

    <section class="panel checkin-record-panel">
      <div class="section-title compact-title">
        <div>
          <h2>最近签到</h2>
          <p>展示最近 30 条签到记录，方便核对奖励发放。</p>
        </div>
        <van-button size="small" round type="primary" :loading="loading" @click="loadStatus">刷新</van-button>
      </div>
      <van-cell-group inset>
        <van-cell v-for="record in status?.recentRecords ?? []" :key="record.id" :title="record.checkinDate" :label="record.bizNo">
          <template #value>
            <strong class="money">+{{ money(record.rewardAmount) }}</strong>
            <small>{{ dateTime(record.createdAt) }}</small>
          </template>
        </van-cell>
      </van-cell-group>
      <van-empty v-if="status && !status.recentRecords.length" description="暂无签到记录" />
    </section>

    <BottomNav />
  </main>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { showFailToast, showSuccessToast } from 'vant'
import { api, type CheckinStatus } from '../api'
import BottomNav from '../components/BottomNav.vue'
import { useSessionStore } from '../stores/session'

const session = useSessionStore()
const status = ref<CheckinStatus | null>(null)
const loading = ref(false)
const checking = ref(false)

// 签到按钮文案同时体现配置启停和今日状态，减少用户重复点击造成的无效请求。
const checkinButtonText = computed(() => {
  if (!status.value?.config.enabled) {
    return '签到暂未开放'
  }
  if (status.value.checkedToday) {
    return '今日已签到'
  }
  return '立即签到领奖励'
})

// 统计最近记录里的累计天数，当前接口只返回最近窗口，不把它误写成全站历史总数。
const totalCount = computed(() => status.value?.recentRecords.length ?? 0)

// 统计最近记录里的奖励合计，用于让用户快速核对近期签到收益。
const totalReward = computed(() => (status.value?.recentRecords ?? []).reduce((sum, record) => sum + Number(record.rewardAmount), 0))

// 基于最近记录计算从最近一天开始的连续签到天数，日期断档后立即停止累计。
const streakCount = computed(() => {
  const dates = [...new Set((status.value?.recentRecords ?? []).map(record => record.checkinDate))]
    .sort((left, right) => right.localeCompare(left))
  if (!dates.length) {
    return 0
  }

  let streak = 0
  let cursor = new Date(`${dates[0]}T00:00:00`)
  for (const date of dates) {
    const expected = cursor.toISOString().slice(0, 10)
    if (date !== expected) {
      break
    }
    streak += 1
    cursor.setDate(cursor.getDate() - 1)
  }
  return streak
})

// 统一展示 8 位小数，签到奖励和钱包流水金额保持同一精度。
const money = (value: number) => Number(value).toFixed(8)

// 统一格式化签到时间，移动端列表避免直接展示原始 ISO 字符串。
const dateTime = (value: string) => new Date(value).toLocaleString()

// 拉取当前签到状态，页面初始化和签到成功后都以服务端状态为准。
const loadStatus = async () => {
  try {
    loading.value = true
    status.value = await api.checkinStatus()
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '加载签到状态失败')
  } finally {
    loading.value = false
  }
}

// 提交签到后不在前端直接加余额，而是刷新服务端钱包概览和签到状态，保证资金口径只以后端为准。
const submitCheckin = async () => {
  try {
    checking.value = true
    await api.checkin()
    showSuccessToast('签到成功，奖励已到账')
    await Promise.all([loadStatus(), session.loadOverview()])
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '签到失败')
  } finally {
    checking.value = false
  }
}

// 进入签到页立即读取服务端状态，今日是否可签必须由后端幂等规则决定。
onMounted(loadStatus)
</script>
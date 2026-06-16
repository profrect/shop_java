<template>
  <main class="app-shell with-nav">
    <van-nav-bar title="幸运抽奖" fixed placeholder />

    <section class="lottery-hero">
      <span class="eyebrow">LUCKY DRAW</span>
      <h1>{{ status?.config.enabled ? '每日免费抽奖' : '抽奖暂未开放' }}</h1>
      <p>{{ status?.config.description || '每日免费抽奖，余额类奖品中奖后会直接进入可用余额。' }}</p>
      <div class="lottery-draw-card">
        <span>今日剩余次数</span>
        <strong>{{ status?.remainingDrawsToday ?? 0 }} / {{ status?.config.dailyDrawLimit ?? 0 }}</strong>
      </div>
      <van-button
        round
        block
        type="primary"
        :loading="drawing"
        :disabled="!status?.config.enabled || !status?.remainingDrawsToday"
        @click="draw"
      >
        {{ drawButtonText }}
      </van-button>
    </section>

    <section class="lottery-summary">
      <div>
        <span>今日已抽</span>
        <strong>{{ status?.usedDrawsToday ?? 0 }} 次</strong>
      </div>
      <div>
        <span>奖池数量</span>
        <strong>{{ status?.prizes.length ?? 0 }} 个</strong>
      </div>
    </section>

    <section v-if="latestRecord" class="panel lottery-result-card">
      <div class="section-title compact-title">
        <div>
          <h2>最近中奖</h2>
          <p>抽奖记录先落库，余额奖再按业务号进入钱包流水。</p>
        </div>
        <van-tag :type="latestRecord.specified ? 'warning' : 'primary'">
          {{ latestRecord.specified ? '指定中奖' : '随机中奖' }}
        </van-tag>
      </div>
      <div class="lottery-result-main">
        <span>{{ prizeTypeText(latestRecord.prizeType) }}</span>
        <strong>{{ latestRecord.prizeName }}</strong>
        <p v-if="latestRecord.prizeType === 'BALANCE'">+{{ money(latestRecord.amount) }} USDT</p>
        <p v-else>{{ latestRecord.bizNo }}</p>
      </div>
    </section>

    <section class="panel lottery-prize-panel">
      <div class="section-title compact-title">
        <div>
          <h2>当前奖池</h2>
          <p>权重越高，随机命中概率越高；库存为 0 表示不限量。</p>
        </div>
        <van-button size="small" round type="primary" :loading="loading" @click="loadStatus">刷新</van-button>
      </div>
      <van-cell v-for="prize in status?.prizes ?? []" :key="prize.id" class="task-card" :title="prize.name" :label="prize.description || prizeTypeText(prize.prizeType)">
        <template #value>
          <div class="task-action">
            <strong :class="prize.prizeType === 'BALANCE' ? 'money' : ''">
              {{ prize.prizeType === 'BALANCE' ? `+${money(prize.amount)}` : prizeTypeText(prize.prizeType) }}
            </strong>
            <small>权重 {{ prize.weight }} · 库存 {{ prize.stock > 0 ? prize.stock : '不限' }}</small>
          </div>
        </template>
      </van-cell>
      <van-empty v-if="status && !status.prizes.length" description="暂无可抽奖品" />
    </section>

    <section class="panel lottery-record-panel">
      <div class="section-title compact-title">
        <div>
          <h2>抽奖记录</h2>
          <p>最近 30 条抽奖结果，余额类中奖可在钱包流水核对。</p>
        </div>
      </div>
      <van-cell-group inset>
        <van-cell v-for="record in status?.recentRecords ?? []" :key="record.id" :title="record.prizeName" :label="record.bizNo">
          <template #value>
            <div class="task-action">
              <strong :class="record.prizeType === 'BALANCE' ? 'money' : ''">
                {{ record.prizeType === 'BALANCE' ? `+${money(record.amount)}` : prizeTypeText(record.prizeType) }}
              </strong>
              <small>{{ dateTime(record.createdAt) }}</small>
            </div>
          </template>
        </van-cell>
      </van-cell-group>
      <van-empty v-if="status && !status.recentRecords.length" description="暂无抽奖记录" />
    </section>

    <BottomNav />
  </main>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { showFailToast, showSuccessToast } from 'vant'
import { api, type LotteryPrizeType, type LotteryRecordItem, type LotteryStatus } from '../api'
import BottomNav from '../components/BottomNav.vue'
import { useSessionStore } from '../stores/session'

const session = useSessionStore()
const status = ref<LotteryStatus | null>(null)
const latestRecord = ref<LotteryRecordItem | null>(null)
const loading = ref(false)
const drawing = ref(false)

// 抽奖按钮文案同时体现入口启停和剩余次数，避免用户重复触发无效抽奖请求。
const drawButtonText = computed(() => {
  if (!status.value?.config.enabled) {
    return '抽奖暂未开放'
  }
  if (!status.value.remainingDrawsToday) {
    return '今日次数已用完'
  }
  return '立即抽奖'
})

// 统一展示 8 位金额精度，抽奖余额奖励和钱包流水金额保持同一口径。
const money = (value: number) => Number(value).toFixed(8)

// 将奖品类型转换为移动端展示文案，避免直接暴露后端枚举。
const prizeTypeText = (type: LotteryPrizeType) => {
  const map = {
    BALANCE: '余额奖励',
    VIRTUAL: '虚拟奖品',
    NONE: '谢谢参与',
  }
  return map[type]
}

// 统一格式化抽奖时间，记录列表不直接展示原始 ISO 字符串。
const dateTime = (value: string) => new Date(value).toLocaleString()

// 拉取抽奖状态，页面初始化和抽奖成功后都以服务端次数、奖池和记录为准。
const loadStatus = async () => {
  try {
    loading.value = true
    status.value = await api.lotteryStatus()
    latestRecord.value = status.value.recentRecords[0] ?? latestRecord.value
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '加载抽奖状态失败')
  } finally {
    loading.value = false
  }
}

// 执行免费抽奖。前台不自行改余额，余额类奖品由后端完成记录落库、钱包入账和流水写入。
const draw = async () => {
  try {
    drawing.value = true
    const record = await api.drawLottery()
    latestRecord.value = record
    showSuccessToast(record.prizeType === 'BALANCE' ? `中奖 ${money(record.amount)} USDT` : `抽中：${record.prizeName}`)
    await Promise.all([loadStatus(), session.loadOverview()])
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '抽奖失败')
  } finally {
    drawing.value = false
  }
}

// 进入抽奖页立即读取服务端状态，每日次数和指定中奖都必须以后端实时状态为准。
onMounted(loadStatus)
</script>
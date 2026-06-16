<template>
  <main class="app-shell with-nav">
    <van-nav-bar title="任务大厅" fixed placeholder />

    <section class="task-summary">
      <div>
        <span>当前等级</span>
        <strong>VIP{{ session.profile?.vipLevel ?? 0 }}</strong>
      </div>
      <div>
        <span>可用余额</span>
        <strong>{{ money(session.wallet?.availableBalance ?? 0) }} USDT</strong>
      </div>
    </section>

    <van-pull-refresh v-model="refreshing" @refresh="reload">
      <van-tabs v-model:active="activeTab" shrink>
        <van-tab title="可领任务" name="tasks">
          <van-cell v-for="task in tasks" :key="task.id" class="task-card">
            <template #title>
              <strong>{{ task.title }}</strong>
            </template>
            <template #label>
              <div class="task-meta">
                <span>VIP{{ task.requiredVipLevel }} 起领 · {{ rewardModeText(task.rewardMode) }}</span>
                <span v-if="task.minAvailableBalance > 0">余额满 {{ money(task.minAvailableBalance) }} USDT 可领</span>
                <span v-if="task.dailyClaimLimit > 0">每日限量 {{ task.dailyClaimLimit }} 单</span>
                <span>{{ task.description || '完成任务后提交凭证，系统自动结算收益。' }}</span>
                <small v-if="task.recordStatus">状态：{{ recordStatusText(task.recordStatus) }}</small>
              </div>
            </template>
            <template #value>
              <div class="task-action">
                <span class="money">+{{ money(task.reward) }}</span>
                <van-button size="small" round type="primary" :disabled="!canClaim(task)" @click="claim(task)">
                  {{ task.recordId ? '已领取' : '领取' }}
                </van-button>
                <van-button v-if="task.recordStatus === 'CLAIMED' && task.recordId" size="small" round plain type="success" @click="openSubmit(task.recordId)">
                  提交
                </van-button>
              </div>
            </template>
          </van-cell>
          <van-empty v-if="!tasks.length" description="暂无可领任务" />
        </van-tab>

        <van-tab title="我的记录" name="records">
          <van-cell-group inset>
            <van-cell v-for="record in records" :key="record.id" :title="record.taskTitle" :label="record.createdAt">
              <template #value>
                <strong class="money">+{{ money(record.reward) }}</strong>
                <small :class="['status-text', record.status.toLowerCase()]">{{ recordStatusText(record.status) }}</small>
              </template>
            </van-cell>
          </van-cell-group>
          <van-empty v-if="!records.length" description="暂无任务记录" />
        </van-tab>
      </van-tabs>
    </van-pull-refresh>

    <van-popup v-model:show="showSubmit" round position="bottom">
      <section class="wallet-form">
        <h2>提交任务凭证</h2>
        <van-form @submit="submitRecord">
          <van-field v-model="submitNote" name="note" label="凭证" type="textarea" rows="3" placeholder="填写截图说明、订单号或完成备注" />
          <van-button block round type="primary" native-type="submit" :loading="submitting">提交并结算</van-button>
        </van-form>
      </section>
    </van-popup>

    <BottomNav />
  </main>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showFailToast, showSuccessToast } from 'vant'
import { api, type TaskItem, type TaskRecordItem, type TaskRecordStatus, type TaskRewardMode } from '../api'
import BottomNav from '../components/BottomNav.vue'
import { useSessionStore } from '../stores/session'

const router = useRouter()
const session = useSessionStore()
const tasks = ref<TaskItem[]>([])
const records = ref<TaskRecordItem[]>([])
const refreshing = ref(false)
const activeTab = ref('tasks')
const showSubmit = ref(false)
const submitting = ref(false)
const currentRecordId = ref<number | null>(null)
const submitNote = ref('')

// 统一展示任务奖励精度，和钱包账变金额保持一致。
const money = (value: number) => Number(value).toFixed(8)

// 将任务记录状态转换为用户可理解文案，避免直接暴露后端枚举。
const recordStatusText = (status: TaskRecordStatus) => {
  const map = {
    CLAIMED: '待提交',
    SUBMITTED: '已提交',
    APPROVED: '已结算',
  }
  return map[status]
}

// 将任务收益模式转换为用户可理解文案，固定收益展示基础金额，VIP 加成提示领取时会叠加等级权益。
const rewardModeText = (mode: TaskRewardMode) => {
  const map = {
    FIXED: '固定收益',
    VIP_BONUS: 'VIP 加成',
  }
  return map[mode]
}

// 判断任务是否允许当前用户领取，页面只做体验层拦截，最终权限以后端校验为准。
const canClaim = (task: TaskItem) => {
  const vipMatched = (session.profile?.vipLevel ?? 0) >= task.requiredVipLevel
  const balanceMatched = (session.wallet?.availableBalance ?? 0) >= task.minAvailableBalance
  return !task.recordId && vipMatched && balanceMatched
}

// 同步刷新任务、记录和账户概览，保证领取或结算后页面状态一致。
const reload = async () => {
  try {
    await session.loadOverview()
    const [taskRows, recordRows] = await Promise.all([
      api.tasks(),
      session.isLoggedIn ? api.taskRecords() : Promise.resolve([]),
    ])
    tasks.value = taskRows
    records.value = recordRows
  } finally {
    refreshing.value = false
  }
}

// 领取任务前要求登录，领取成功后刷新任务状态，防止重复点击。
const claim = async (task: TaskItem) => {
  if (!session.isLoggedIn) {
    await router.push({ path: '/login', query: { redirect: '/tasks' } })
    return
  }

  try {
    await api.claimTask(task.id)
    showSuccessToast('领取成功')
    await reload()
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '领取失败')
  }
}

// 打开任务提交弹层，记录当前要提交的任务记录 ID。
const openSubmit = (recordId: number) => {
  currentRecordId.value = recordId
  submitNote.value = ''
  showSubmit.value = true
}

// 提交任务后由后端自动结算收益，并刷新余额、记录和任务状态。
const submitRecord = async () => {
  if (!currentRecordId.value) {
    return
  }

  try {
    submitting.value = true
    await api.submitTask(currentRecordId.value, { note: submitNote.value || undefined })
    showSuccessToast('任务已结算')
    showSubmit.value = false
    activeTab.value = 'records'
    await reload()
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '提交失败')
  } finally {
    submitting.value = false
  }
}

// 进入任务页立即读取最新任务和领取记录，避免展示过期可领取状态。
onMounted(reload)
</script>
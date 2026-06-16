<template>
  <main class="app-shell with-nav">
    <van-nav-bar title="分享任务" fixed placeholder />

    <section class="share-hero">
      <span class="eyebrow">SHARE TASKS</span>
      <h1>分享平台，提交凭证领奖励</h1>
      <p>分享任务需要后台审核，审核通过后奖励会进入可用余额，并保留钱包账变流水。</p>
    </section>

    <section class="task-summary">
      <div>
        <span>可参与任务</span>
        <strong>{{ availableCount }}</strong>
      </div>
      <div>
        <span>待审核</span>
        <strong>{{ pendingCount }}</strong>
      </div>
    </section>

    <section class="panel share-task-panel">
      <div class="section-title compact-title">
        <div>
          <h2>任务列表</h2>
          <p>领取后提交分享链接或截图，后台审核通过后发奖。</p>
        </div>
        <van-button size="small" round type="primary" :loading="loading" @click="reload">刷新</van-button>
      </div>

      <van-cell v-for="task in tasks" :key="task.id" class="task-card">
        <template #title>
          <div class="task-meta">
            <strong>{{ task.title }}</strong>
            <span>{{ task.description || task.proofRequirement || '完成分享后提交凭证等待审核。' }}</span>
            <small>VIP{{ task.requiredVipLevel }} 起 · 每日额度 {{ task.dailyClaimLimit > 0 ? task.dailyClaimLimit : '不限' }}</small>
          </div>
        </template>
        <template #value>
          <div class="task-action">
            <strong class="money">+{{ money(task.reward) }}</strong>
            <van-tag v-if="task.recordStatus" :type="recordTag(task.recordStatus)">{{ recordText(task.recordStatus) }}</van-tag>
            <van-button v-if="!task.recordId" size="small" round type="primary" :loading="claimingId === task.id" @click="claim(task)">领取</van-button>
            <van-button v-else-if="task.recordStatus === 'CLAIMED' || task.recordStatus === 'REJECTED'" size="small" round type="primary" @click="openSubmit(task)">提交凭证</van-button>
          </div>
        </template>
      </van-cell>
      <van-empty v-if="!tasks.length" description="暂无分享任务" />
    </section>

    <section class="panel share-record-panel">
      <div class="section-title compact-title">
        <div>
          <h2>提交记录</h2>
          <p>审核通过后奖励会同步到钱包流水。</p>
        </div>
      </div>
      <van-cell-group inset>
        <van-cell v-for="record in records" :key="record.id" :title="record.shareTaskTitle" :label="record.bizNo">
          <template #value>
            <div class="task-action">
              <strong :class="record.status === 'APPROVED' ? 'money' : ''">{{ money(record.reward) }}</strong>
              <van-tag :type="recordTag(record.status)">{{ recordText(record.status) }}</van-tag>
              <small v-if="record.reviewRemark">{{ record.reviewRemark }}</small>
            </div>
          </template>
        </van-cell>
      </van-cell-group>
      <van-empty v-if="!records.length" description="暂无分享任务记录" />
    </section>

    <van-popup v-model:show="submitVisible" round position="bottom">
      <section class="wallet-form">
        <h2>提交分享凭证</h2>
        <p>{{ selectedTask?.proofRequirement || '请提交可核验的分享链接、说明或截图地址。' }}</p>
        <van-form @submit="submitProof">
          <van-field v-model="submitForm.proofText" name="proofText" label="分享说明" type="textarea" rows="3" placeholder="请输入分享链接或说明" />
          <van-field v-model="submitForm.proofImageUrl" name="proofImageUrl" label="截图地址" placeholder="请输入分享截图地址" />
          <van-button block round type="primary" native-type="submit" :loading="submitting">提交审核</van-button>
        </van-form>
      </section>
    </van-popup>

    <BottomNav />
  </main>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { showFailToast, showSuccessToast } from 'vant'
import { api, type ShareTaskItem, type ShareTaskRecordItem, type ShareTaskRecordStatus } from '../api'
import BottomNav from '../components/BottomNav.vue'

const tasks = ref<ShareTaskItem[]>([])
const records = ref<ShareTaskRecordItem[]>([])
const loading = ref(false)
const submitting = ref(false)
const claimingId = ref<number | null>(null)
const submitVisible = ref(false)
const selectedTask = ref<ShareTaskItem | null>(null)

const submitForm = reactive({
  proofText: '',
  proofImageUrl: '',
})

// 可参与数量只统计未领取任务，帮助用户快速判断还有多少分享任务可操作。
const availableCount = computed(() => tasks.value.filter(task => !task.recordId).length)

// 待审核数量来自用户记录，表示已经提交但还没有后台审核的分享任务。
const pendingCount = computed(() => records.value.filter(record => record.status === 'SUBMITTED').length)

// 统一展示分享奖励精度，和钱包入账流水保持同一金额口径。
const money = (value: number) => Number(value).toFixed(8)

// 将分享任务记录状态转换成用户可理解的文案。
const recordText = (status: ShareTaskRecordStatus) => {
  const map = {
    CLAIMED: '待提交',
    SUBMITTED: '待审核',
    APPROVED: '已通过',
    REJECTED: '已驳回',
  }
  return map[status]
}

// 将分享任务记录状态映射成移动端标签颜色，突出待审、通过和驳回。
const recordTag = (status: ShareTaskRecordStatus) => {
  const map = {
    CLAIMED: 'default',
    SUBMITTED: 'warning',
    APPROVED: 'success',
    REJECTED: 'danger',
  } as const
  return map[status]
}

// 同步拉取分享任务和用户记录，任务列表展示状态必须以后端记录为准。
const reload = async () => {
  try {
    loading.value = true
    const [nextTasks, nextRecords] = await Promise.all([
      api.shareTasks(),
      api.shareTaskRecords(),
    ])
    tasks.value = nextTasks
    records.value = nextRecords
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '加载分享任务失败')
  } finally {
    loading.value = false
  }
}

// 领取分享任务只创建待提交记录，不产生资金变化，避免未提交凭证就发奖。
const claim = async (task: ShareTaskItem) => {
  try {
    claimingId.value = task.id
    await api.claimShareTask(task.id)
    showSuccessToast('分享任务已领取')
    await reload()
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '领取失败')
  } finally {
    claimingId.value = null
  }
}

// 打开提交弹窗时清空上次凭证，避免误把上一条任务材料提交到当前记录。
const openSubmit = (task: ShareTaskItem) => {
  selectedTask.value = task
  submitForm.proofText = ''
  submitForm.proofImageUrl = ''
  submitVisible.value = true
}

// 提交分享凭证后等待后台审核，前台不直接改余额，奖励发放以后端审核结果为准。
const submitProof = async () => {
  if (!selectedTask.value?.recordId) {
    showFailToast('请先领取分享任务')
    return
  }
  if (!submitForm.proofText.trim() && !submitForm.proofImageUrl.trim()) {
    showFailToast('请填写分享说明或截图地址')
    return
  }

  try {
    submitting.value = true
    await api.submitShareTask(selectedTask.value.recordId, {
      proofText: submitForm.proofText.trim() || undefined,
      proofImageUrl: submitForm.proofImageUrl.trim() || undefined,
    })
    showSuccessToast('凭证已提交，等待审核')
    submitVisible.value = false
    await reload()
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '提交失败')
  } finally {
    submitting.value = false
  }
}

// 进入分享任务页立即读取任务和记录，避免用户基于缓存状态重复操作。
onMounted(reload)
</script>
<template>
  <main class="app-shell with-nav">
    <van-nav-bar :title="pageText.navTitle" fixed placeholder />

    <section class="task-center-hero">
      <span class="eyebrow">{{ pageText.eyebrow }}</span>
      <h1>{{ pageText.heroTitle }}</h1>
      <p>{{ pageText.heroDesc }}</p>
      <van-button round type="primary" :loading="autoAssigning" @click="autoAssignPlans">{{ pageText.autoAssignButton }}</van-button>
    </section>

    <section class="task-summary">
      <div>
        <span>{{ pageText.itemSummaryLabel }}</span>
        <strong>{{ claimableCount }}</strong>
      </div>
      <div>
        <span>待审核</span>
        <strong>{{ pendingCount }}</strong>
      </div>
      <div>
        <span>{{ pageText.planSummaryLabel }}</span>
        <strong>{{ activePlanCount }}</strong>
      </div>
    </section>

    <van-pull-refresh v-model="refreshing" @refresh="reload">
      <van-tabs v-model:active="activeTab" shrink>
        <van-tab :title="pageText.itemsTab" name="items">
          <van-cell v-for="item in items" :key="item.id" class="task-card task-center-card">
            <template #title>
              <div class="task-meta">
                <strong>{{ item.title }}</strong>
                <span>{{ item.description || item.proofRequirement || pageText.itemFallback }}</span>
                <small>
                  {{ taskTypeText(item.taskType) }} · VIP{{ item.requiredVipLevel }} 起 · {{ rewardModeText(item.rewardMode) }}
                </small>
                <small v-if="item.productName">{{ pageText.productLabel }}：{{ item.productName }}</small>
                <small v-if="item.minAvailableBalance > 0">余额满 {{ money(item.minAvailableBalance) }} USDT 可领</small>
                <small v-if="item.recordStatus">状态：{{ recordText(item.recordStatus) }}</small>
              </div>
            </template>
            <template #value>
              <div class="task-action">
                <strong class="money">+{{ money(item.reward) }}</strong>
                <van-tag :type="taskTypeTag(item.taskType)">{{ taskTypeText(item.taskType) }}</van-tag>
                <van-button v-if="!item.recordId" size="small" round type="primary" :loading="claimingId === item.id" @click="claimItem(item)">
                  领取
                </van-button>
                <van-button v-else-if="item.recordStatus === 'CLAIMED' || item.recordStatus === 'REJECTED'" size="small" round plain type="success" @click="openSubmit(item)">
                  提交
                </van-button>
              </div>
            </template>
          </van-cell>
          <van-empty v-if="!items.length" :description="pageText.emptyItems" />
        </van-tab>

        <van-tab :title="pageText.plansTab" name="plans">
          <van-cell-group inset>
            <van-cell v-for="plan in plans" :key="plan.id" class="task-card">
              <template #title>
                <div class="task-meta">
                  <strong>{{ plan.name }}</strong>
                  <span>{{ plan.description || pageText.planFallback }}</span>
                  <small>VIP{{ plan.requiredVipLevel }} 起 · {{ plan.autoAssignEnabled ? '自动拉入' : '人工分配' }}</small>
                  <small>{{ plan.taskItemTitles.length ? plan.taskItemTitles.join(' / ') : '暂无计划任务' }}</small>
                </div>
              </template>
              <template #value>
                <div class="task-action">
                  <van-tag :type="plan.currentUserPlanRecordStatus === 'COMPLETED' ? 'success' : 'primary'">
                    {{ plan.currentUserPlanRecordStatus ? planStatusText(plan.currentUserPlanRecordStatus) : '未参与' }}
                  </van-tag>
                </div>
              </template>
            </van-cell>
          </van-cell-group>
          <van-empty v-if="!plans.length" :description="pageText.emptyPlans" />
        </van-tab>

        <van-tab title="记录" name="records">
          <van-cell-group inset>
            <van-cell v-for="record in records" :key="record.id" :title="record.taskTitle" :label="record.bizNo">
              <template #value>
                <div class="task-action">
                  <strong :class="record.status === 'APPROVED' ? 'money' : ''">{{ money(record.reward) }}</strong>
                  <van-tag :type="recordTag(record.status)">{{ recordText(record.status) }}</van-tag>
                  <small v-if="record.planName">{{ record.planName }}</small>
                  <small v-if="record.reviewRemark">{{ record.reviewRemark }}</small>
                </div>
              </template>
            </van-cell>
          </van-cell-group>
          <van-empty v-if="!records.length" description="暂无任务中心记录" />
        </van-tab>

        <van-tab title="计划记录" name="planRecords">
          <van-cell-group inset>
            <van-cell v-for="record in planRecords" :key="record.id" :title="record.planName" :label="record.assignedAt">
              <template #value>
                <div class="task-action">
                  <strong>{{ record.currentStep }}/{{ record.totalSteps }}</strong>
                  <van-tag :type="record.status === 'COMPLETED' ? 'success' : 'primary'">
                    {{ planStatusText(record.status) }}
                  </van-tag>
                  <small>{{ record.source === 'AUTO' ? '自动拉入' : '人工分配' }}</small>
                </div>
              </template>
            </van-cell>
          </van-cell-group>
          <van-empty v-if="!planRecords.length" description="暂无计划记录" />
        </van-tab>
      </van-tabs>
    </van-pull-refresh>

    <van-popup v-model:show="submitVisible" round position="bottom">
      <section class="wallet-form">
        <h2>{{ pageText.submitTitle }}</h2>
        <p>{{ selectedItem?.proofRequirement || pageText.submitHint }}</p>
        <van-form @submit="submitRecord">
          <van-field v-model="submitForm.proofText" name="proofText" label="文字凭证" type="textarea" rows="3" placeholder="请输入任务完成说明或链接" />
          <van-field v-model="submitForm.proofImageUrl" name="proofImageUrl" label="截图地址" placeholder="请输入截图地址" />
          <van-field v-model="submitForm.note" name="note" label="备注" placeholder="可选备注" />
          <van-button block round type="primary" native-type="submit" :loading="submitting">提交审核</van-button>
        </van-form>
      </section>
    </van-popup>

    <BottomNav />
  </main>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showFailToast, showSuccessToast } from 'vant'
import { api, type SiteConfig, type TaskCenterItem, type TaskCenterItemType, type TaskCenterRecordItem, type TaskCenterRecordStatus, type TaskCenterRewardMode, type TaskPlanItem, type TaskPlanRecordItem, type TaskPlanRecordStatus } from '../api'
import BottomNav from '../components/BottomNav.vue'
import { useSessionStore } from '../stores/session'

const router = useRouter()
const session = useSessionStore()
const siteConfig = ref<SiteConfig | null>(null)
const items = ref<TaskCenterItem[]>([])
const plans = ref<TaskPlanItem[]>([])
const records = ref<TaskCenterRecordItem[]>([])
const planRecords = ref<TaskPlanRecordItem[]>([])
const activeTab = ref('items')
const refreshing = ref(false)
const submitting = ref(false)
const autoAssigning = ref(false)
const claimingId = ref<number | null>(null)
const submitVisible = ref(false)
const selectedItem = ref<TaskCenterItem | null>(null)

const submitForm = reactive({
  proofText: '',
  proofImageUrl: '',
  note: '',
})

// 投资项目模式复用任务中心商品、计划和审核入账链路，只切换前台展示口径。
const investmentMode = computed(() => siteConfig.value?.systemPlayMode === 'INVESTMENT_PROJECT')

const pageText = computed(() => investmentMode.value ? {
  navTitle: '投资项目',
  eyebrow: 'INVESTMENT PROJECT',
  heroTitle: '投资项目与收益计划',
  heroDesc: '投资项目复用任务中心商品、任务和计划链路，收益必须提交审核后才会进入钱包可用余额。',
  autoAssignButton: '自动匹配项目',
  itemSummaryLabel: '可参与项目',
  planSummaryLabel: '项目计划',
  itemsTab: '项目',
  plansTab: '计划',
  productLabel: '项目',
  itemFallback: '参与项目后提交凭证，等待后台审核。',
  planFallback: '计划会按顺序生成项目记录，完成审核后推进进度。',
  emptyItems: '暂无投资项目',
  emptyPlans: '暂无项目计划',
  submitTitle: '提交项目凭证',
  submitHint: '请提交可核验的文字说明、截图地址或完成备注。',
} : {
  navTitle: '任务中心',
  eyebrow: 'TASK CENTER',
  heroTitle: '商品、视频与 VA 任务计划',
  heroDesc: '任务中心奖励必须在提交后由后台审核，通过后才会进入钱包可用余额。',
  autoAssignButton: '自动拉入计划',
  itemSummaryLabel: '可领任务',
  planSummaryLabel: '计划中',
  itemsTab: '任务',
  plansTab: '计划',
  productLabel: '商品',
  itemFallback: '完成任务后提交凭证，等待后台审核。',
  planFallback: '计划会按顺序生成任务记录，完成审核后推进进度。',
  emptyItems: '暂无任务中心任务',
  emptyPlans: '暂无任务计划',
  submitTitle: '提交任务凭证',
  submitHint: '请提交可核验的文字说明、截图地址或完成备注。',
})

// 可领任务只统计未生成领取记录的任务，帮助用户快速判断剩余可操作任务。
const claimableCount = computed(() => items.value.filter((item) => !item.recordId).length)

// 待审核数量来自用户提交记录，表示已提交但后台尚未审核的任务。
const pendingCount = computed(() => records.value.filter((record) => record.status === 'SUBMITTED').length)

// 计划中数量只统计 ACTIVE 计划记录，完成和取消不再占用进行中提示。
const activePlanCount = computed(() => planRecords.value.filter((record) => record.status === 'ACTIVE').length)

// 统一展示金额精度，和钱包账变流水保持同一口径。
const money = (value: number) => Number(value).toFixed(8)

// 将任务类型转换成前台用户可理解的文案。
const taskTypeText = (type: TaskCenterItemType) => {
  const map = {
    PRODUCT: '商品任务',
    VIDEO: '视频任务',
    VA: 'VA 任务',
  }
  return map[type]
}

// 将任务类型映射成移动端标签颜色，方便用户区分不同任务入口。
const taskTypeTag = (type: TaskCenterItemType) => {
  const map = {
    PRODUCT: 'primary',
    VIDEO: 'warning',
    VA: 'success',
  } as const
  return map[type]
}

// 将收益模式转换成前台用户可理解文案。
const rewardModeText = (mode: TaskCenterRewardMode) => {
  const map = {
    FIXED: '固定收益',
    VIP_BONUS: 'VIP 加成',
  }
  return map[mode]
}

// 将任务记录状态转换成用户可理解文案。
const recordText = (status: TaskCenterRecordStatus) => {
  const map = {
    CLAIMED: '待提交',
    SUBMITTED: '待审核',
    APPROVED: '已通过',
    REJECTED: '已驳回',
  }
  return map[status]
}

// 将记录状态映射成标签颜色，突出待审、通过和驳回结果。
const recordTag = (status: TaskCenterRecordStatus) => {
  const map = {
    CLAIMED: 'default',
    SUBMITTED: 'warning',
    APPROVED: 'success',
    REJECTED: 'danger',
  } as const
  return map[status]
}

// 将计划记录状态转换成用户可理解文案。
const planStatusText = (status: TaskPlanRecordStatus) => {
  const map = {
    ACTIVE: '进行中',
    COMPLETED: '已完成',
    CANCELLED: '已取消',
  }
  return map[status]
}

// 同步刷新任务、计划和记录，任务中心状态必须以后端记录为准。
const reload = async () => {
  try {
    await session.loadOverview()
    const [nextSiteConfig, nextItems, nextPlans, nextRecords, nextPlanRecords] = await Promise.all([
      api.homeContent().then((content) => content.siteConfig),
      api.taskCenterItems(),
      api.taskCenterPlans(),
      session.isLoggedIn ? api.taskCenterRecords() : Promise.resolve([]),
      session.isLoggedIn ? api.taskPlanRecords() : Promise.resolve([]),
    ])
    siteConfig.value = nextSiteConfig
    items.value = nextItems
    plans.value = nextPlans
    records.value = nextRecords
    planRecords.value = nextPlanRecords
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '加载任务中心失败')
  } finally {
    refreshing.value = false
  }
}

// 领取任务前要求登录，领取只生成记录，不触发余额奖励。
const claimItem = async (item: TaskCenterItem) => {
  if (!session.isLoggedIn) {
    await router.push({ path: '/login', query: { redirect: '/task-center' } })
    return
  }
  try {
    claimingId.value = item.id
    await api.claimTaskCenterItem(item.id)
    showSuccessToast('任务已领取')
    await reload()
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '领取失败')
  } finally {
    claimingId.value = null
  }
}

// 打开提交弹窗时清空上次凭证，避免误提交到当前任务。
const openSubmit = (item: TaskCenterItem) => {
  selectedItem.value = item
  submitForm.proofText = ''
  submitForm.proofImageUrl = ''
  submitForm.note = ''
  submitVisible.value = true
}

// 提交凭证后等待后台审核，前台不直接改余额，奖励发放以后端审核结果为准。
const submitRecord = async () => {
  if (!selectedItem.value?.recordId) {
    showFailToast('请先领取任务')
    return
  }
  if (selectedItem.value.proofRequired && !submitForm.proofText.trim() && !submitForm.proofImageUrl.trim() && !submitForm.note.trim()) {
    showFailToast('请填写任务凭证')
    return
  }

  try {
    submitting.value = true
    await api.submitTaskCenterRecord(selectedItem.value.recordId, {
      proofText: submitForm.proofText.trim() || undefined,
      proofImageUrl: submitForm.proofImageUrl.trim() || undefined,
      note: submitForm.note.trim() || undefined,
    })
    showSuccessToast('凭证已提交，等待审核')
    submitVisible.value = false
    activeTab.value = 'records'
    await reload()
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '提交失败')
  } finally {
    submitting.value = false
  }
}

// 自动拉入计划只生成计划记录和领取记录，资金仍等待计划内任务审核通过后发放。
const autoAssignPlans = async () => {
  if (!session.isLoggedIn) {
    await router.push({ path: '/login', query: { redirect: '/task-center' } })
    return
  }
  try {
    autoAssigning.value = true
    const assigned = await api.autoAssignTaskPlans()
    showSuccessToast(assigned.length ? `已拉入 ${assigned.length} 个计划` : '暂无可自动拉入计划')
    activeTab.value = assigned.length ? 'planRecords' : activeTab.value
    await reload()
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '自动拉入失败')
  } finally {
    autoAssigning.value = false
  }
}

// 进入任务中心立即读取最新任务和计划状态，避免用户基于缓存重复操作。
onMounted(reload)
</script>
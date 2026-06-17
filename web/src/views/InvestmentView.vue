<template>
  <main class="app-shell with-nav">
    <van-nav-bar title="投资项目" fixed placeholder :left-arrow="Boolean(route.params.id)" @click-left="router.back()" />

    <section class="investment-hero">
      <span>INVESTMENT PROJECT</span>
      <h1>精选投资项目</h1>
      <p>项目展示复用任务中心商品、任务和计划数据；参与后仍按任务中心提交凭证、后台审核、通过后入账的闭环处理。</p>
    </section>

    <van-pull-refresh v-model="refreshing" @refresh="reload">
      <section class="investment-summary">
        <div>
          <span>可展示项目</span>
          <strong>{{ products.length }}</strong>
        </div>
        <div>
          <span>可参与任务</span>
          <strong>{{ items.length }}</strong>
        </div>
        <div>
          <span>审核记录</span>
          <strong>{{ records.length }}</strong>
        </div>
      </section>

      <van-tabs v-model:active="activeTab" shrink>
        <van-tab title="项目" name="products">
          <article v-for="product in displayProducts" :key="product.id" class="investment-card" @click="openProduct(product)">
            <div class="investment-card-head">
              <div>
                <span>{{ product.productType || 'INVESTMENT' }}</span>
                <h2>{{ product.name }}</h2>
              </div>
              <van-tag :type="salesTag(product.salesStatus)">{{ salesText(product.salesStatus) }}</van-tag>
            </div>
            <p>{{ product.description || product.investmentNote || '项目说明由后台投资项目配置维护。' }}</p>
            <div class="investment-metrics">
              <div>
                <span>起投金额</span>
                <strong>{{ money(product.price) }}</strong>
              </div>
              <div>
                <span>周期</span>
                <strong>{{ product.investmentDays }} 天</strong>
              </div>
              <div>
                <span>收益率</span>
                <strong>{{ product.dailyYieldRate }}%</strong>
              </div>
            </div>
            <van-progress :percentage="product.purchasedProgress" stroke-width="8" />
            <div class="investment-meta">
              <span>收益类型：{{ yieldText(product.yieldType) }}</span>
              <span>派息：{{ dividendText(product.dividendType) }}</span>
              <span v-if="product.maxInvestAmount > 0">上限：{{ money(product.maxInvestAmount) }}</span>
              <span v-if="product.bonusAmount > 0">赠送：{{ money(product.bonusAmount) }}</span>
            </div>
            <van-button round block type="primary" :disabled="product.salesStatus !== 'ON_SALE'" @click.stop="activeTab = 'items'">
              查看参与任务
            </van-button>
          </article>
          <van-empty v-if="!products.length" description="暂无投资项目" />
        </van-tab>

        <van-tab title="参与" name="items">
          <van-cell v-for="item in items" :key="item.id" class="task-card">
            <template #title>
              <div class="task-meta">
                <strong>{{ item.productName || item.title }}</strong>
                <span>{{ item.description || item.proofRequirement || '参与项目后提交凭证等待审核。' }}</span>
                <small>VIP{{ item.requiredVipLevel }} 起 · 奖励 {{ money(item.reward) }}</small>
                <small v-if="item.recordStatus">状态：{{ recordText(item.recordStatus) }}</small>
              </div>
            </template>
            <template #value>
              <div class="task-action">
                <van-button v-if="!item.recordId" size="small" round type="primary" :loading="claimingId === item.id" @click="claimItem(item.id)">
                  参与
                </van-button>
                <van-button v-else-if="item.recordStatus === 'CLAIMED' || item.recordStatus === 'REJECTED'" size="small" round plain type="success" @click="openSubmit(item)">
                  提交
                </van-button>
                <van-tag v-else type="warning">{{ recordText(item.recordStatus) }}</van-tag>
              </div>
            </template>
          </van-cell>
          <van-empty v-if="!items.length" description="暂无可参与项目任务" />
        </van-tab>

        <van-tab title="记录" name="records">
          <van-cell-group inset>
            <van-cell v-for="record in records" :key="record.id" :title="record.productName || record.taskTitle" :label="record.bizNo">
              <template #value>
                <div class="task-action">
                  <strong :class="record.status === 'APPROVED' ? 'money' : ''">{{ money(record.reward) }}</strong>
                  <van-tag :type="recordTag(record.status)">{{ recordText(record.status) }}</van-tag>
                </div>
              </template>
            </van-cell>
          </van-cell-group>
          <van-empty v-if="!records.length" description="暂无项目记录" />
        </van-tab>
      </van-tabs>
    </van-pull-refresh>

    <van-popup v-model:show="submitVisible" round position="bottom">
      <section class="wallet-form">
        <h2>提交项目凭证</h2>
        <p>{{ selectedItem?.proofRequirement || '请提交可核验的项目参与说明、截图地址或备注。' }}</p>
        <van-form @submit="submitRecord">
          <van-field v-model="submitForm.proofText" name="proofText" label="文字凭证" type="textarea" rows="3" placeholder="请输入项目完成说明或链接" />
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
import { useRoute, useRouter } from 'vue-router'
import { showFailToast, showSuccessToast } from 'vant'
import { api, type TaskCenterItem, type TaskCenterRecordStatus, type TaskProductItem } from '../api'
import BottomNav from '../components/BottomNav.vue'

const route = useRoute()
const router = useRouter()
const activeTab = ref('products')
const refreshing = ref(false)
const submitting = ref(false)
const claimingId = ref<number | null>(null)
const submitVisible = ref(false)
const products = ref<TaskProductItem[]>([])
const items = ref<TaskCenterItem[]>([])
const records = ref<Awaited<ReturnType<typeof api.taskCenterRecords>>>([])
const selectedItem = ref<TaskCenterItem | null>(null)

const submitForm = reactive({ proofText: '', proofImageUrl: '', note: '' })

const currentProductId = computed(() => Number(route.params.id || 0))
const displayProducts = computed(() => currentProductId.value ? products.value.filter((product) => product.id === currentProductId.value) : products.value)

const money = (value: number) => Number(value).toFixed(8)
const salesText = (value: string) => ({ ON_SALE: '销售中', SOLD_OUT: '已售罄', COMING_SOON: '预热中' })[value] ?? value
const salesTag = (value: string) => ({ ON_SALE: 'success', SOLD_OUT: 'default', COMING_SOON: 'warning' } as const)[value] ?? 'default'
const yieldText = (value: string) => ({ FIXED: '固定收益', DAILY_RATE: '日收益率', TOTAL_RATE: '总收益率' })[value] ?? value
const dividendText = (value: string) => ({ AFTER_REVIEW: '审核后展示', DAILY: '每日派息', MATURITY: '到期派息' })[value] ?? value
const recordText = (status?: TaskCenterRecordStatus) => status ? ({ CLAIMED: '待提交', SUBMITTED: '待审核', APPROVED: '已通过', REJECTED: '已驳回' })[status] : '未参与'
const recordTag = (status: TaskCenterRecordStatus) => ({ CLAIMED: 'default', SUBMITTED: 'warning', APPROVED: 'success', REJECTED: 'danger' } as const)[status]

const reload = async () => {
  try {
    const [productData, itemData, recordData] = await Promise.all([
      api.taskCenterProducts(),
      api.taskCenterItems(),
      api.taskCenterRecords().catch(() => []),
    ])
    products.value = productData.filter((product) => product.productType === 'INVESTMENT' || product.investmentDays > 1)
    items.value = itemData.filter((item) => item.productName)
    records.value = recordData
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '投资项目加载失败')
  } finally {
    refreshing.value = false
  }
}

const openProduct = (product: TaskProductItem) => {
  if (currentProductId.value === product.id) {
    return
  }
  router.push(`/investments/${product.id}`)
}

const claimItem = async (itemId: number) => {
  try {
    claimingId.value = itemId
    await api.claimTaskCenterItem(itemId)
    showSuccessToast('已参与，等待提交凭证')
    await reload()
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '参与失败')
  } finally {
    claimingId.value = null
  }
}

const openSubmit = (item: TaskCenterItem) => {
  selectedItem.value = item
  Object.assign(submitForm, { proofText: '', proofImageUrl: '', note: '' })
  submitVisible.value = true
}

const submitRecord = async () => {
  if (!selectedItem.value?.recordId) {
    return
  }
  try {
    submitting.value = true
    await api.submitTaskCenterRecord(selectedItem.value.recordId, {
      proofText: submitForm.proofText.trim() || undefined,
      proofImageUrl: submitForm.proofImageUrl.trim() || undefined,
      note: submitForm.note.trim() || undefined,
    })
    showSuccessToast('已提交审核')
    submitVisible.value = false
    await reload()
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '提交失败')
  } finally {
    submitting.value = false
  }
}

onMounted(reload)
</script>
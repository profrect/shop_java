<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>任务中心</span>
        <div>
          <el-button :loading="loading" @click="reload">刷新</el-button>
          <el-button type="primary" @click="openCreateProduct">新增商品</el-button>
          <el-button type="primary" @click="openCreateItem">新增任务</el-button>
          <el-button type="primary" @click="openCreatePlan">新增计划</el-button>
        </div>
      </div>
    </template>

    <el-alert
      type="info"
      show-icon
      :closable="false"
      title="任务中心计划拉入只生成计划记录和任务领取记录；用户提交后必须后台审核通过，奖励才会通过钱包流水幂等入账。"
    />

    <el-tabs v-model="activeTab" class="section-card">
      <el-tab-pane label="商品设置" name="products">
        <el-table :data="products" border v-loading="loading">
          <el-table-column prop="name" label="商品名称" min-width="180" />
          <el-table-column prop="description" label="说明" min-width="220" show-overflow-tooltip />
          <el-table-column prop="imageUrl" label="图片地址" min-width="220" show-overflow-tooltip />
          <el-table-column label="展示价格" width="150">
            <template #default="{ row }">{{ money(row.price) }} USDT</template>
          </el-table-column>
          <el-table-column prop="sortOrder" label="排序" width="90" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openEditProduct(row)">编辑</el-button>
              <el-button link :type="row.enabled ? 'danger' : 'success'" @click="toggleProduct(row)">
                {{ row.enabled ? '停用' : '启用' }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="任务配置" name="items">
        <el-table :data="items" border v-loading="loading">
          <el-table-column prop="title" label="任务名称" min-width="180" />
          <el-table-column label="类型" width="110">
            <template #default="{ row }">{{ taskTypeText(row.taskType) }}</template>
          </el-table-column>
          <el-table-column prop="productName" label="商品" min-width="150" />
          <el-table-column label="奖励" width="150">
            <template #default="{ row }">{{ money(row.reward) }} USDT</template>
          </el-table-column>
          <el-table-column label="收益模式" width="120">
            <template #default="{ row }">{{ rewardModeText(row.rewardMode) }}</template>
          </el-table-column>
          <el-table-column label="门槛" width="170">
            <template #default="{ row }">VIP{{ row.requiredVipLevel }} / {{ money(row.minAvailableBalance) }}</template>
          </el-table-column>
          <el-table-column label="每日额度" width="110">
            <template #default="{ row }">{{ row.dailyClaimLimit > 0 ? row.dailyClaimLimit : '不限' }}</template>
          </el-table-column>
          <el-table-column label="凭证" width="90">
            <template #default="{ row }">{{ row.proofRequired ? '需要' : '可选' }}</template>
          </el-table-column>
          <el-table-column prop="sortOrder" label="排序" width="90" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 'ENABLED' ? 'success' : 'info'">{{ statusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openEditItem(row)">编辑</el-button>
              <el-button link :type="row.status === 'ENABLED' ? 'danger' : 'success'" @click="toggleItem(row)">
                {{ row.status === 'ENABLED' ? '下架' : '上架' }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="提交审核" name="records">
        <el-table :data="records" border v-loading="loading">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="account" label="账号" min-width="130">
            <template #default="{ row }">{{ row.account || `用户 #${row.userId}` }}</template>
          </el-table-column>
          <el-table-column prop="taskTitle" label="任务" min-width="180" />
          <el-table-column prop="productName" label="商品" min-width="130" />
          <el-table-column prop="planName" label="计划" min-width="130" />
          <el-table-column label="奖励" width="150">
            <template #default="{ row }">{{ money(row.reward) }} USDT</template>
          </el-table-column>
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <el-tag :type="recordTag(row.status)">{{ recordStatusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="proofText" label="文字凭证" min-width="220" show-overflow-tooltip />
          <el-table-column prop="proofImageUrl" label="图片凭证" min-width="220" show-overflow-tooltip />
          <el-table-column prop="submitNote" label="备注" min-width="160" show-overflow-tooltip />
          <el-table-column prop="reviewRemark" label="审核备注" min-width="160" show-overflow-tooltip />
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button link type="success" :disabled="row.status !== 'SUBMITTED'" @click="reviewRecord(row, 'approve')">通过</el-button>
              <el-button link type="danger" :disabled="row.status !== 'SUBMITTED'" @click="reviewRecord(row, 'reject')">驳回</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="任务计划" name="plans">
        <el-table :data="plans" border v-loading="loading">
          <el-table-column prop="name" label="计划名称" min-width="180" />
          <el-table-column prop="description" label="说明" min-width="220" show-overflow-tooltip />
          <el-table-column label="最低等级" width="110">
            <template #default="{ row }">VIP{{ row.requiredVipLevel }}</template>
          </el-table-column>
          <el-table-column label="人数上限" width="110">
            <template #default="{ row }">{{ row.maxMembers > 0 ? row.maxMembers : '不限' }}</template>
          </el-table-column>
          <el-table-column label="自动拉入" width="110">
            <template #default="{ row }">
              <el-tag :type="row.autoAssignEnabled ? 'success' : 'info'">{{ row.autoAssignEnabled ? '开启' : '关闭' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="计划任务" min-width="260">
            <template #default="{ row }">{{ row.taskItemTitles.join(' / ') || '未配置' }}</template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 'ENABLED' ? 'success' : 'info'">{{ statusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="240" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openEditPlan(row)">编辑</el-button>
              <el-button link type="success" :disabled="row.status !== 'ENABLED'" @click="assignPlan(row)">拉入用户</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="计划记录" name="planRecords">
        <el-table :data="planRecords" border v-loading="loading">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="account" label="账号" min-width="130">
            <template #default="{ row }">{{ row.account || `用户 #${row.userId}` }}</template>
          </el-table-column>
          <el-table-column prop="planName" label="计划" min-width="180" />
          <el-table-column label="来源" width="110">
            <template #default="{ row }">{{ row.source === 'AUTO' ? '自动拉入' : '人工分配' }}</template>
          </el-table-column>
          <el-table-column label="进度" width="110">
            <template #default="{ row }">{{ row.currentStep }}/{{ row.totalSteps }}</template>
          </el-table-column>
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <el-tag :type="row.status === 'COMPLETED' ? 'success' : 'primary'">{{ planRecordStatusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="assignedAt" label="拉入时间" min-width="180" />
          <el-table-column prop="completedAt" label="完成时间" min-width="180" />
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="productDialogVisible" :title="editingProduct ? '编辑商品' : '新增商品'" width="560px">
      <el-form :model="productForm" label-width="96px">
        <el-form-item label="商品名称" required><el-input v-model="productForm.name" maxlength="128" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="productForm.description" type="textarea" :rows="3" maxlength="2000" /></el-form-item>
        <el-form-item label="图片地址"><el-input v-model="productForm.imageUrl" maxlength="500" /></el-form-item>
        <el-form-item label="展示价格" required><el-input-number v-model="productForm.price" :min="0" :precision="8" :step="1" /></el-form-item>
        <el-form-item label="排序" required><el-input-number v-model="productForm.sortOrder" :min="0" :precision="0" :step="1" /></el-form-item>
        <el-form-item label="启用" required><el-switch v-model="productForm.enabled" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="productDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveProduct">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="itemDialogVisible" :title="editingItem ? '编辑任务' : '新增任务'" width="620px">
      <el-form :model="itemForm" label-width="110px">
        <el-form-item label="任务名称" required><el-input v-model="itemForm.title" maxlength="128" /></el-form-item>
        <el-form-item label="任务说明"><el-input v-model="itemForm.description" type="textarea" :rows="3" maxlength="2000" /></el-form-item>
        <el-form-item label="关联商品"><el-select v-model="itemForm.productId" clearable filterable><el-option v-for="product in products" :key="product.id" :label="product.name" :value="product.id" /></el-select></el-form-item>
        <el-form-item label="任务类型" required><el-select v-model="itemForm.taskType"><el-option label="商品任务" value="PRODUCT" /><el-option label="视频任务" value="VIDEO" /><el-option label="VA 任务" value="VA" /></el-select></el-form-item>
        <el-form-item label="奖励" required><el-input-number v-model="itemForm.reward" :min="0.00000001" :precision="8" :step="1" /></el-form-item>
        <el-form-item label="收益模式" required><el-select v-model="itemForm.rewardMode"><el-option label="固定收益" value="FIXED" /><el-option label="VIP 加成" value="VIP_BONUS" /></el-select></el-form-item>
        <el-form-item label="最低等级" required><el-input-number v-model="itemForm.requiredVipLevel" :min="0" :precision="0" :step="1" /></el-form-item>
        <el-form-item label="每日额度" required><el-input-number v-model="itemForm.dailyClaimLimit" :min="0" :precision="0" :step="1" /><span class="form-tip">0 表示不限量</span></el-form-item>
        <el-form-item label="余额门槛" required><el-input-number v-model="itemForm.minAvailableBalance" :min="0" :precision="8" :step="10" /><span class="form-tip">只校验，不冻结或扣款</span></el-form-item>
        <el-form-item label="需要凭证" required><el-switch v-model="itemForm.proofRequired" /></el-form-item>
        <el-form-item label="凭证要求"><el-input v-model="itemForm.proofRequirement" type="textarea" :rows="3" maxlength="500" /></el-form-item>
        <el-form-item label="排序" required><el-input-number v-model="itemForm.sortOrder" :min="0" :precision="0" :step="1" /></el-form-item>
        <el-form-item label="状态" required><el-select v-model="itemForm.status"><el-option label="启用" value="ENABLED" /><el-option label="停用" value="DISABLED" /></el-select></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="itemDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveItem">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="planDialogVisible" :title="editingPlan ? '编辑计划' : '新增计划'" width="620px">
      <el-form :model="planForm" label-width="110px">
        <el-form-item label="计划名称" required><el-input v-model="planForm.name" maxlength="128" /></el-form-item>
        <el-form-item label="计划说明"><el-input v-model="planForm.description" type="textarea" :rows="3" maxlength="2000" /></el-form-item>
        <el-form-item label="最低等级" required><el-input-number v-model="planForm.requiredVipLevel" :min="0" :precision="0" :step="1" /></el-form-item>
        <el-form-item label="人数上限" required><el-input-number v-model="planForm.maxMembers" :min="0" :precision="0" :step="1" /><span class="form-tip">0 表示不限量</span></el-form-item>
        <el-form-item label="自动拉入" required><el-switch v-model="planForm.autoAssignEnabled" /></el-form-item>
        <el-form-item label="计划任务"><el-select v-model="planForm.taskItemIds" multiple filterable><el-option v-for="item in items" :key="item.id" :label="item.title" :value="item.id" /></el-select></el-form-item>
        <el-form-item label="排序" required><el-input-number v-model="planForm.sortOrder" :min="0" :precision="0" :step="1" /></el-form-item>
        <el-form-item label="状态" required><el-select v-model="planForm.status"><el-option label="启用" value="ENABLED" /><el-option label="停用" value="DISABLED" /></el-select></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="planDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="savePlan">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ElMessage, ElMessageBox } from 'element-plus'
import { onMounted, reactive, ref } from 'vue'
import { api, type SaveTaskCenterItemPayload, type SaveTaskPlanPayload, type SaveTaskProductPayload, type TaskCenterItem, type TaskCenterItemStatus, type TaskCenterItemType, type TaskCenterRecordItem, type TaskCenterRecordStatus, type TaskCenterRewardMode, type TaskPlanItem, type TaskPlanRecordItem, type TaskPlanRecordStatus, type TaskPlanStatus, type TaskProductItem } from '../api'

const activeTab = ref('products')
const loading = ref(false)
const saving = ref(false)
const products = ref<TaskProductItem[]>([])
const items = ref<TaskCenterItem[]>([])
const records = ref<TaskCenterRecordItem[]>([])
const plans = ref<TaskPlanItem[]>([])
const planRecords = ref<TaskPlanRecordItem[]>([])
const productDialogVisible = ref(false)
const itemDialogVisible = ref(false)
const planDialogVisible = ref(false)
const editingProduct = ref<TaskProductItem | null>(null)
const editingItem = ref<TaskCenterItem | null>(null)
const editingPlan = ref<TaskPlanItem | null>(null)

const defaultProductPayload = (): SaveTaskProductPayload => ({
  name: '',
  description: '',
  imageUrl: '',
  price: 0,
  investmentDays: 1,
  dailyYieldRate: 0,
  yieldType: 'FIXED',
  salesStatus: 'ON_SALE',
  dividendType: 'AFTER_REVIEW',
  dividendTime: '',
  immediateDividend: false,
  bonusAmount: 0,
  maxInvestAmount: 0,
  purchasedProgress: 0,
  originalPrice: 0,
  productType: 'INVESTMENT',
  investmentNote: '',
  sortOrder: 0,
  enabled: true,
})

const productForm = reactive<SaveTaskProductPayload>(defaultProductPayload())
const itemForm = reactive<SaveTaskCenterItemPayload>({ productId: undefined, title: '', description: '', taskType: 'PRODUCT', reward: 1, rewardMode: 'FIXED', requiredVipLevel: 0, dailyClaimLimit: 0, minAvailableBalance: 0, proofRequired: true, proofRequirement: '', status: 'ENABLED', sortOrder: 0 })
const planForm = reactive<SaveTaskPlanPayload>({ name: '', description: '', requiredVipLevel: 0, maxMembers: 0, autoAssignEnabled: false, status: 'ENABLED', sortOrder: 0, taskItemIds: [] })

// 统一展示金额精度，后台配置、审核记录和钱包流水保持同一口径。
const money = (value: number) => Number(value).toFixed(8)

// 将通用启停状态转换成运营可读文案。
const statusText = (status: TaskCenterItemStatus | TaskPlanStatus) => ({ ENABLED: '启用', DISABLED: '停用' })[status]

// 将任务类型转换成运营可读文案。
const taskTypeText = (type: TaskCenterItemType) => ({ PRODUCT: '商品任务', VIDEO: '视频任务', VA: 'VA 任务' })[type]

// 将收益模式转换成运营可读文案。
const rewardModeText = (mode: TaskCenterRewardMode) => ({ FIXED: '固定收益', VIP_BONUS: 'VIP 加成' })[mode]

// 将任务记录状态转换成审核人员可读文案。
const recordStatusText = (status: TaskCenterRecordStatus) => ({ CLAIMED: '待提交', SUBMITTED: '待审核', APPROVED: '已通过', REJECTED: '已驳回' })[status]

// 将任务记录状态映射成后台标签颜色，方便快速识别待审核和终态记录。
const recordTag = (status: TaskCenterRecordStatus) => ({ CLAIMED: 'info', SUBMITTED: 'warning', APPROVED: 'success', REJECTED: 'danger' } as const)[status]

// 将计划记录状态转换成后台人员可读文案。
const planRecordStatusText = (status: TaskPlanRecordStatus) => ({ ACTIVE: '进行中', COMPLETED: '已完成', CANCELLED: '已取消' })[status]

// 同时加载商品、任务、审核记录、计划和计划记录，避免配置与审核页使用不同时间点数据。
const reload = async () => {
  try {
    loading.value = true
    const [nextProducts, nextItems, nextRecords, nextPlans, nextPlanRecords] = await Promise.all([
      api.adminTaskCenterProducts(),
      api.adminTaskCenterItems(),
      api.adminTaskCenterRecords(),
      api.adminTaskPlans(),
      api.adminTaskPlanRecords(),
    ])
    products.value = nextProducts
    items.value = nextItems
    records.value = nextRecords
    plans.value = nextPlans
    planRecords.value = nextPlanRecords
  } finally {
    loading.value = false
  }
}

// 打开新增商品弹窗时重置表单，避免复用上次编辑残留。
const openCreateProduct = () => {
  editingProduct.value = null
  Object.assign(productForm, defaultProductPayload())
  productDialogVisible.value = true
}

const productToPayload = (product: TaskProductItem): SaveTaskProductPayload => ({
  name: product.name,
  description: product.description ?? '',
  imageUrl: product.imageUrl ?? '',
  price: Number(product.price),
  investmentDays: product.investmentDays,
  dailyYieldRate: Number(product.dailyYieldRate),
  yieldType: product.yieldType,
  salesStatus: product.salesStatus,
  dividendType: product.dividendType,
  dividendTime: product.dividendTime ?? '',
  immediateDividend: product.immediateDividend,
  bonusAmount: Number(product.bonusAmount),
  maxInvestAmount: Number(product.maxInvestAmount),
  purchasedProgress: product.purchasedProgress,
  originalPrice: Number(product.originalPrice),
  productType: product.productType,
  investmentNote: product.investmentNote ?? '',
  sortOrder: product.sortOrder,
  enabled: product.enabled,
})

// 打开编辑商品弹窗时复制行数据，避免输入过程污染表格行。
const openEditProduct = (product: TaskProductItem) => {
  editingProduct.value = product
  Object.assign(productForm, productToPayload(product))
  productDialogVisible.value = true
}

// 保存商品配置。商品只影响展示和任务关联，不进入钱包账务。
const saveProduct = async () => {
  if (!productForm.name.trim()) {
    ElMessage.warning('请输入商品名称')
    return
  }
  const payload: SaveTaskProductPayload = {
    ...productForm,
    name: productForm.name.trim(),
    description: productForm.description?.trim() || undefined,
    imageUrl: productForm.imageUrl?.trim() || undefined,
    dividendTime: productForm.dividendTime?.trim() || undefined,
    investmentNote: productForm.investmentNote?.trim() || undefined,
    price: Number(productForm.price),
    investmentDays: Number(productForm.investmentDays),
    dailyYieldRate: Number(productForm.dailyYieldRate),
    bonusAmount: Number(productForm.bonusAmount),
    maxInvestAmount: Number(productForm.maxInvestAmount),
    purchasedProgress: Number(productForm.purchasedProgress),
    originalPrice: Number(productForm.originalPrice),
    sortOrder: Number(productForm.sortOrder),
  }
  try {
    saving.value = true
    if (editingProduct.value) {
      await api.updateTaskCenterProduct(editingProduct.value.id, payload)
      ElMessage.success('商品已更新')
    } else {
      await api.createTaskCenterProduct(payload)
      ElMessage.success('商品已创建')
    }
    productDialogVisible.value = false
    await reload()
  } finally {
    saving.value = false
  }
}

// 启停商品只影响前台展示和后续任务关联，不删除历史任务记录。
const toggleProduct = async (product: TaskProductItem) => {
  await api.updateTaskCenterProduct(product.id, { ...productToPayload(product), enabled: !product.enabled })
  ElMessage.success(product.enabled ? '商品已停用' : '商品已启用')
  await reload()
}

// 打开新增任务弹窗时重置表单，默认要求凭证并启用任务。
const openCreateItem = () => {
  editingItem.value = null
  Object.assign(itemForm, { productId: undefined, title: '', description: '', taskType: 'PRODUCT' as TaskCenterItemType, reward: 1, rewardMode: 'FIXED' as TaskCenterRewardMode, requiredVipLevel: 0, dailyClaimLimit: 0, minAvailableBalance: 0, proofRequired: true, proofRequirement: '', status: 'ENABLED' as TaskCenterItemStatus, sortOrder: 0 })
  itemDialogVisible.value = true
}

// 打开编辑任务弹窗时复制行数据，避免直接修改表格行。
const openEditItem = (item: TaskCenterItem) => {
  editingItem.value = item
  Object.assign(itemForm, { productId: item.productId, title: item.title, description: item.description ?? '', taskType: item.taskType, reward: Number(item.reward), rewardMode: item.rewardMode, requiredVipLevel: item.requiredVipLevel, dailyClaimLimit: item.dailyClaimLimit, minAvailableBalance: Number(item.minAvailableBalance), proofRequired: item.proofRequired, proofRequirement: item.proofRequirement ?? '', status: item.status, sortOrder: item.sortOrder })
  itemDialogVisible.value = true
}

// 保存任务中心任务。配置只影响后续领取，已领取记录继续按快照奖励审核发放。
const saveItem = async () => {
  if (!itemForm.title.trim()) {
    ElMessage.warning('请输入任务名称')
    return
  }
  const payload: SaveTaskCenterItemPayload = { productId: itemForm.productId, title: itemForm.title.trim(), description: itemForm.description?.trim() || undefined, taskType: itemForm.taskType, reward: Number(itemForm.reward), rewardMode: itemForm.rewardMode, requiredVipLevel: Number(itemForm.requiredVipLevel), dailyClaimLimit: Number(itemForm.dailyClaimLimit), minAvailableBalance: Number(itemForm.minAvailableBalance), proofRequired: itemForm.proofRequired, proofRequirement: itemForm.proofRequirement?.trim() || undefined, status: itemForm.status, sortOrder: Number(itemForm.sortOrder) }
  try {
    saving.value = true
    if (editingItem.value) {
      await api.updateTaskCenterItem(editingItem.value.id, payload)
      ElMessage.success('任务已更新')
    } else {
      await api.createTaskCenterItem(payload)
      ElMessage.success('任务已创建')
    }
    itemDialogVisible.value = false
    await reload()
  } finally {
    saving.value = false
  }
}

// 上下架任务只影响后续展示和领取，不删除历史记录，确保审核和资金流水可追溯。
const toggleItem = async (item: TaskCenterItem) => {
  const nextStatus: TaskCenterItemStatus = item.status === 'ENABLED' ? 'DISABLED' : 'ENABLED'
  await api.updateTaskCenterItem(item.id, { productId: item.productId, title: item.title, description: item.description || undefined, taskType: item.taskType, reward: Number(item.reward), rewardMode: item.rewardMode, requiredVipLevel: item.requiredVipLevel, dailyClaimLimit: item.dailyClaimLimit, minAvailableBalance: Number(item.minAvailableBalance), proofRequired: item.proofRequired, proofRequirement: item.proofRequirement || undefined, status: nextStatus, sortOrder: item.sortOrder })
  ElMessage.success(nextStatus === 'ENABLED' ? '任务已上架' : '任务已下架')
  await reload()
}

// 审核任务中心记录。通过才触发钱包奖励入账，驳回只记录审核结果。
const reviewRecord = async (record: TaskCenterRecordItem, action: 'approve' | 'reject') => {
  const { value } = await ElMessageBox.prompt('请输入审核备注', action === 'approve' ? '通过任务' : '驳回任务', { inputType: 'textarea', inputPlaceholder: '可选' })
  if (action === 'approve') {
    await api.approveTaskCenterRecord(record.id, { remark: value || undefined })
    ElMessage.success('任务已通过，奖励已入账')
  } else {
    await api.rejectTaskCenterRecord(record.id, { remark: value || undefined })
    ElMessage.success('任务已驳回')
  }
  await reload()
}

// 打开新增计划弹窗时重置计划组合和拉入规则。
const openCreatePlan = () => {
  editingPlan.value = null
  Object.assign(planForm, { name: '', description: '', requiredVipLevel: 0, maxMembers: 0, autoAssignEnabled: false, status: 'ENABLED' as TaskPlanStatus, sortOrder: 0, taskItemIds: [] })
  planDialogVisible.value = true
}

// 打开编辑计划弹窗时复制当前计划配置，任务组合整体替换保存。
const openEditPlan = (plan: TaskPlanItem) => {
  editingPlan.value = plan
  Object.assign(planForm, { name: plan.name, description: plan.description ?? '', requiredVipLevel: plan.requiredVipLevel, maxMembers: plan.maxMembers, autoAssignEnabled: plan.autoAssignEnabled, status: plan.status, sortOrder: plan.sortOrder, taskItemIds: [...plan.taskItemIds] })
  planDialogVisible.value = true
}

// 保存任务计划。计划只定义拉入规则，不直接发放任何奖励。
const savePlan = async () => {
  if (!planForm.name.trim()) {
    ElMessage.warning('请输入计划名称')
    return
  }
  const payload: SaveTaskPlanPayload = { name: planForm.name.trim(), description: planForm.description?.trim() || undefined, requiredVipLevel: Number(planForm.requiredVipLevel), maxMembers: Number(planForm.maxMembers), autoAssignEnabled: planForm.autoAssignEnabled, status: planForm.status, sortOrder: Number(planForm.sortOrder), taskItemIds: planForm.taskItemIds }
  try {
    saving.value = true
    if (editingPlan.value) {
      await api.updateTaskPlan(editingPlan.value.id, payload)
      ElMessage.success('计划已更新')
    } else {
      await api.createTaskPlan(payload)
      ElMessage.success('计划已创建')
    }
    planDialogVisible.value = false
    await reload()
  } finally {
    saving.value = false
  }
}

// 人工拉入用户到任务计划，只生成计划记录和领取记录，奖励仍需审核通过后发放。
const assignPlan = async (plan: TaskPlanItem) => {
  const { value } = await ElMessageBox.prompt('请输入用户 ID', '人工拉入计划', { inputPattern: /^\d+$/, inputErrorMessage: '用户 ID 必须是数字' })
  await api.assignTaskPlan(plan.id, { userId: Number(value) })
  ElMessage.success('用户已拉入任务计划')
  activeTab.value = 'planRecords'
  await reload()
}

// 进入后台任务中心页立即读取最新配置和审核记录，避免运营基于旧状态操作。
onMounted(reload)
</script>
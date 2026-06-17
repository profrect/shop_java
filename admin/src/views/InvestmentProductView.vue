<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>投资项目</span>
        <div>
          <el-button :loading="loading" @click="loadProducts">刷新</el-button>
          <el-button type="primary" @click="openCreate">新增项目</el-button>
        </div>
      </div>
    </template>

    <el-alert
      type="info"
      show-icon
      :closable="false"
      title="投资项目复用任务中心商品、任务和计划链路；这里维护展示字段，不新增扣款、派息、分红或独立资金账本。"
    />

    <el-table :data="products" border v-loading="loading" class="section-card">
      <el-table-column prop="name" label="项目名称" min-width="170" />
      <el-table-column label="起投金额" width="150">
        <template #default="{ row }">{{ money(row.price) }} USDT</template>
      </el-table-column>
      <el-table-column label="周期" width="100">
        <template #default="{ row }">{{ row.investmentDays }} 天</template>
      </el-table-column>
      <el-table-column label="收益率" width="120">
        <template #default="{ row }">{{ row.dailyYieldRate }}%</template>
      </el-table-column>
      <el-table-column label="派息" width="130">
        <template #default="{ row }">{{ dividendTypeText(row.dividendType) }}</template>
      </el-table-column>
      <el-table-column label="销售状态" width="120">
        <template #default="{ row }">
          <el-tag :type="salesTag(row.salesStatus)">{{ salesStatusText(row.salesStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="进度" width="130">
        <template #default="{ row }">
          <el-progress :percentage="row.purchasedProgress" :stroke-width="8" />
        </template>
      </el-table-column>
      <el-table-column prop="productType" label="类型" width="120" />
      <el-table-column prop="sortOrder" label="排序" width="90" />
      <el-table-column label="启用" width="100">
        <template #default="{ row }">
          <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link :type="row.enabled ? 'danger' : 'success'" @click="toggleEnabled(row)">
            {{ row.enabled ? '停用' : '启用' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑投资项目' : '新增投资项目'" width="760px">
      <el-form :model="form" label-width="118px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="项目名称" required><el-input v-model="form.name" maxlength="128" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="图片地址"><el-input v-model="form.imageUrl" maxlength="500" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="起投金额" required><el-input-number v-model="form.price" :min="0" :precision="8" :step="10" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="原价展示"><el-input-number v-model="form.originalPrice" :min="0" :precision="8" :step="10" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="周期天数" required><el-input-number v-model="form.investmentDays" :min="1" :precision="0" :step="1" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="收益率" required><el-input-number v-model="form.dailyYieldRate" :min="0" :precision="4" :step="0.1" /><span class="form-tip">百分比展示</span></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="收益类型" required>
              <el-select v-model="form.yieldType">
                <el-option label="固定收益" value="FIXED" />
                <el-option label="日收益率" value="DAILY_RATE" />
                <el-option label="总收益率" value="TOTAL_RATE" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="销售状态" required>
              <el-select v-model="form.salesStatus">
                <el-option label="销售中" value="ON_SALE" />
                <el-option label="已售罄" value="SOLD_OUT" />
                <el-option label="预热中" value="COMING_SOON" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="派息类型" required>
              <el-select v-model="form.dividendType">
                <el-option label="审核后展示" value="AFTER_REVIEW" />
                <el-option label="每日派息" value="DAILY" />
                <el-option label="到期派息" value="MATURITY" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="派息时间"><el-input v-model="form.dividendTime" maxlength="64" placeholder="例如 24 小时内" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="赠送金额"><el-input-number v-model="form.bonusAmount" :min="0" :precision="8" :step="1" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最大投资额"><el-input-number v-model="form.maxInvestAmount" :min="0" :precision="8" :step="10" /><span class="form-tip">0 表示不展示上限</span></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="已购进度"><el-input-number v-model="form.purchasedProgress" :min="0" :max="100" :precision="0" :step="1" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="产品类型" required>
              <el-select v-model="form.productType">
                <el-option label="投资项目" value="INVESTMENT" />
                <el-option label="任务商品" value="TASK" />
                <el-option label="活动推广" value="PROMOTION" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="立马派息"><el-switch v-model="form.immediateDividend" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="启用"><el-switch v-model="form.enabled" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序" required><el-input-number v-model="form.sortOrder" :min="0" :precision="0" :step="10" /></el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="项目摘要"><el-input v-model="form.description" type="textarea" :rows="3" maxlength="2000" /></el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="投资说明"><el-input v-model="form.investmentNote" type="textarea" :rows="4" maxlength="1000" /></el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveProduct">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { onMounted, reactive, ref } from 'vue'
import { api, type SaveTaskProductPayload, type TaskProductItem } from '../api'

const loading = ref(false)
const saving = ref(false)
const products = ref<TaskProductItem[]>([])
const dialogVisible = ref(false)
const editing = ref<TaskProductItem | null>(null)

const defaultForm = (): SaveTaskProductPayload => ({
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

const form = reactive<SaveTaskProductPayload>(defaultForm())

const money = (value: number) => Number(value).toFixed(8)

const dividendTypeText = (value: string) => ({ AFTER_REVIEW: '审核后', DAILY: '每日', MATURITY: '到期' })[value] ?? value

const salesStatusText = (value: string) => ({ ON_SALE: '销售中', SOLD_OUT: '已售罄', COMING_SOON: '预热中' })[value] ?? value

const salesTag = (value: string) => ({ ON_SALE: 'success', SOLD_OUT: 'info', COMING_SOON: 'warning' } as const)[value] ?? 'info'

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

const normalizePayload = (): SaveTaskProductPayload => ({
  ...form,
  name: form.name.trim(),
  description: form.description?.trim() || undefined,
  imageUrl: form.imageUrl?.trim() || undefined,
  dividendTime: form.dividendTime?.trim() || undefined,
  investmentNote: form.investmentNote?.trim() || undefined,
  price: Number(form.price),
  investmentDays: Number(form.investmentDays),
  dailyYieldRate: Number(form.dailyYieldRate),
  bonusAmount: Number(form.bonusAmount),
  maxInvestAmount: Number(form.maxInvestAmount),
  purchasedProgress: Number(form.purchasedProgress),
  originalPrice: Number(form.originalPrice),
  sortOrder: Number(form.sortOrder),
})

const loadProducts = async () => {
  try {
    loading.value = true
    products.value = await api.adminTaskCenterProducts()
  } finally {
    loading.value = false
  }
}

const openCreate = () => {
  editing.value = null
  Object.assign(form, defaultForm())
  dialogVisible.value = true
}

const openEdit = (product: TaskProductItem) => {
  editing.value = product
  Object.assign(form, productToPayload(product))
  dialogVisible.value = true
}

const saveProduct = async () => {
  if (!form.name.trim()) {
    ElMessage.warning('请输入项目名称')
    return
  }
  const payload = normalizePayload()
  try {
    saving.value = true
    if (editing.value) {
      await api.updateTaskCenterProduct(editing.value.id, payload)
      ElMessage.success('投资项目已更新')
    } else {
      await api.createTaskCenterProduct(payload)
      ElMessage.success('投资项目已创建')
    }
    dialogVisible.value = false
    await loadProducts()
  } finally {
    saving.value = false
  }
}

const toggleEnabled = async (product: TaskProductItem) => {
  await api.updateTaskCenterProduct(product.id, { ...productToPayload(product), enabled: !product.enabled })
  ElMessage.success(product.enabled ? '项目已停用' : '项目已启用')
  await loadProducts()
}

onMounted(loadProducts)
</script>
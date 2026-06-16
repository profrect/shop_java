<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>账单管理</span>
        <el-button type="primary" :loading="loading" @click="loadOrders">刷新</el-button>
      </div>
    </template>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="提现审核" name="withdraw">
        <el-table :data="withdrawOrders" border v-loading="loading">
          <el-table-column prop="orderNo" label="订单号" min-width="190" />
          <el-table-column prop="userId" label="会员ID" width="100" />
          <el-table-column label="金额" width="160">
            <template #default="{ row }">{{ money(row.amount) }} {{ row.currency }}</template>
          </el-table-column>
          <el-table-column prop="network" label="网络" width="100" />
          <el-table-column prop="address" label="地址" min-width="220" show-overflow-tooltip />
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <el-tag :type="statusTag(row.status)">{{ statusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建时间" min-width="180" />
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" :disabled="row.status !== 'PENDING'" @click="review('withdraw', row.id, 'approve')">通过</el-button>
              <el-button link type="danger" :disabled="row.status !== 'PENDING'" @click="review('withdraw', row.id, 'reject')">驳回</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="充值订单" name="recharge">
        <el-table :data="rechargeOrders" border v-loading="loading">
          <el-table-column prop="orderNo" label="订单号" min-width="190" />
          <el-table-column prop="userId" label="会员ID" width="100" />
          <el-table-column label="金额" width="160">
            <template #default="{ row }">{{ money(row.amount) }} {{ row.currency }}</template>
          </el-table-column>
          <el-table-column prop="network" label="网络" width="100" />
          <el-table-column prop="txHash" label="交易哈希" min-width="220" show-overflow-tooltip />
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <el-tag :type="statusTag(row.status)">{{ statusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建时间" min-width="180" />
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" :disabled="row.status !== 'PENDING'" @click="review('recharge', row.id, 'approve')">通过</el-button>
              <el-button link type="danger" :disabled="row.status !== 'PENDING'" @click="review('recharge', row.id, 'reject')">驳回</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </el-card>
</template>

<script setup lang="ts">
import { ElMessage, ElMessageBox } from 'element-plus'
import { onMounted, ref } from 'vue'
import { api, type RechargeOrder, type WalletOrderStatus, type WithdrawOrder } from '../api'

type OrderKind = 'recharge' | 'withdraw'
type ReviewAction = 'approve' | 'reject'

const activeTab = ref<OrderKind>('withdraw')
const loading = ref(false)
const rechargeOrders = ref<RechargeOrder[]>([])
const withdrawOrders = ref<WithdrawOrder[]>([])

// 统一展示账务精度，后台审核列表和用户侧金额展示保持一致。
const money = (value: number) => Number(value).toFixed(8)

// 将订单状态转换为后台操作员可读文案。
const statusText = (status: WalletOrderStatus) => {
  const map = {
    PENDING: '待审核',
    APPROVED: '已通过',
    REJECTED: '已驳回',
  }
  return map[status]
}

// 将订单状态转换为 Element Plus 标签样式，突出待审核和最终状态。
const statusTag = (status: WalletOrderStatus) => {
  const map = {
    PENDING: 'warning',
    APPROVED: 'success',
    REJECTED: 'danger',
  } as const
  return map[status]
}

// 并行加载充值和提现订单，保证后台审核入口看到同一时刻的账单概况。
const loadOrders = async () => {
  try {
    loading.value = true
    const [recharges, withdraws] = await Promise.all([
      api.adminRechargeOrders(),
      api.adminWithdrawOrders(),
    ])
    rechargeOrders.value = recharges
    withdrawOrders.value = withdraws
  } finally {
    loading.value = false
  }
}

// 审核动作统一入口，避免充值/提现、通过/驳回四条路径在页面层分散处理。
const review = async (kind: OrderKind, orderId: number, action: ReviewAction) => {
  const label = action === 'approve' ? '通过' : '驳回'
  const { value } = await ElMessageBox.prompt(`确认${label}该${kind === 'recharge' ? '充值' : '提现'}订单？`, '审核备注', {
    confirmButtonText: label,
    cancelButtonText: '取消',
    inputPlaceholder: '选填',
  })

  const payload = { remark: value || undefined }
  if (kind === 'recharge' && action === 'approve') {
    await api.approveRechargeOrder(orderId, payload)
  }
  if (kind === 'recharge' && action === 'reject') {
    await api.rejectRechargeOrder(orderId, payload)
  }
  if (kind === 'withdraw' && action === 'approve') {
    await api.approveWithdrawOrder(orderId, payload)
  }
  if (kind === 'withdraw' && action === 'reject') {
    await api.rejectWithdrawOrder(orderId, payload)
  }

  ElMessage.success(`订单已${label}`)
  await loadOrders()
}

// 进入账单页立即加载待审核数据，减少后台操作员额外点击。
onMounted(loadOrders)
</script>
<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>支付与归集</span>
        <div>
          <el-button :loading="loading" @click="reload">刷新</el-button>
          <el-button type="primary" @click="openCreateChannel">新增通道</el-button>
          <el-button type="success" @click="openCreatePaymentOrder">新增支付订单</el-button>
          <el-button type="warning" @click="openCreateCollectionOrder">新增归集订单</el-button>
        </div>
      </div>
    </template>

    <el-alert
      type="info"
      show-icon
      :closable="false"
      title="支付通道、支付订单和归集订单当前只做配置、状态和审计框架；站内转账才是真实账变，且由后端按固定钱包锁顺序和业务单号幂等写流水。"
    />

    <div class="payment-metric-grid section-card">
      <el-card shadow="never" class="metric-card">
        <span>支付通道</span>
        <strong>{{ channels.length }}</strong>
        <small>启用 {{ enabledChannelCount }} 个</small>
      </el-card>
      <el-card shadow="never" class="metric-card">
        <span>站内转账</span>
        <strong>{{ transfers.length }}</strong>
        <small>只读审计，不人工改账</small>
      </el-card>
      <el-card shadow="never" class="metric-card">
        <span>支付订单</span>
        <strong>{{ paymentOrders.length }}</strong>
        <small>状态框架，不触发钱包</small>
      </el-card>
      <el-card shadow="never" class="metric-card">
        <span>归集订单</span>
        <strong>{{ collectionOrders.length }}</strong>
        <small>链上适配边界预留</small>
      </el-card>
    </div>

    <el-tabs v-model="activeTab" class="section-card">
      <el-tab-pane label="支付通道配置" name="channels">
        <el-table :data="channels" border v-loading="loading">
          <el-table-column prop="channelCode" label="编码" min-width="170" />
          <el-table-column prop="name" label="名称" min-width="170" />
          <el-table-column label="币种/网络" width="130">
            <template #default="{ row }">{{ row.currency }} / {{ row.network }}</template>
          </el-table-column>
          <el-table-column prop="depositAddress" label="充值地址" min-width="220" show-overflow-tooltip />
          <el-table-column prop="collectionAddress" label="归集地址" min-width="220" show-overflow-tooltip />
          <el-table-column label="充值/提现" width="130">
            <template #default="{ row }">
              <el-tag :type="row.rechargeEnabled ? 'success' : 'info'">充 {{ boolText(row.rechargeEnabled) }}</el-tag>
              <el-tag class="tag-gap" :type="row.withdrawEnabled ? 'success' : 'info'">提 {{ boolText(row.withdrawEnabled) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="自动化" width="150">
            <template #default="{ row }">
              <el-tag :type="row.autoCallbackEnabled ? 'warning' : 'info'">回调 {{ boolText(row.autoCallbackEnabled) }}</el-tag>
              <el-tag class="tag-gap" :type="row.autoWithdrawEnabled ? 'warning' : 'info'">提现 {{ boolText(row.autoWithdrawEnabled) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="金额限制" min-width="210">
            <template #default="{ row }">
              充 ≥ {{ money(row.minRechargeAmount) }} / 提 ≥ {{ money(row.minWithdrawAmount) }} / 费 {{ money(row.withdrawFee) }}
            </template>
          </el-table-column>
          <el-table-column prop="sortOrder" label="排序" width="80" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openEditChannel(row)">编辑</el-button>
              <el-button link :type="row.enabled ? 'danger' : 'success'" @click="toggleChannel(row)">
                {{ row.enabled ? '停用' : '启用' }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="站内转账审计" name="transfers">
        <el-table :data="transfers" border v-loading="loading">
          <el-table-column prop="orderNo" label="订单号" min-width="210" />
          <el-table-column prop="fromUserId" label="转出会员" width="110" />
          <el-table-column prop="toUserId" label="转入会员" width="110" />
          <el-table-column label="金额" width="170">
            <template #default="{ row }">{{ money(row.amount) }} {{ row.currency }}</template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }"><el-tag type="success">{{ transferStatusText(row.status) }}</el-tag></template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="180" show-overflow-tooltip />
          <el-table-column prop="createdAt" label="创建时间" min-width="180">
            <template #default="{ row }">{{ dateTime(row.createdAt) }}</template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="支付订单框架" name="paymentOrders">
        <el-table :data="paymentOrders" border v-loading="loading">
          <el-table-column prop="orderNo" label="订单号" min-width="210" />
          <el-table-column prop="userId" label="会员ID" width="100" />
          <el-table-column label="类型" width="100">
            <template #default="{ row }">{{ orderTypeText(row.orderType) }}</template>
          </el-table-column>
          <el-table-column label="金额" width="170">
            <template #default="{ row }">{{ money(row.amount) }} {{ row.currency }}</template>
          </el-table-column>
          <el-table-column prop="network" label="网络" width="100" />
          <el-table-column prop="address" label="地址" min-width="220" show-overflow-tooltip />
          <el-table-column prop="txHash" label="交易哈希" min-width="220" show-overflow-tooltip />
          <el-table-column label="状态" width="120">
            <template #default="{ row }">
              <el-tag :type="statusTag(row.status)">{{ statusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="adapterStatus" label="适配器状态" min-width="150" show-overflow-tooltip />
          <el-table-column prop="createdAt" label="创建时间" min-width="180">
            <template #default="{ row }">{{ dateTime(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openPaymentStatusDialog(row)">更新状态</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="归集订单" name="collections">
        <el-table :data="collectionOrders" border v-loading="loading">
          <el-table-column prop="orderNo" label="订单号" min-width="210" />
          <el-table-column prop="channelId" label="通道ID" width="90" />
          <el-table-column prop="sourceAddress" label="来源地址" min-width="220" show-overflow-tooltip />
          <el-table-column prop="targetAddress" label="目标地址" min-width="220" show-overflow-tooltip />
          <el-table-column label="金额" width="170">
            <template #default="{ row }">{{ money(row.amount) }} {{ row.currency }}</template>
          </el-table-column>
          <el-table-column prop="network" label="网络" width="100" />
          <el-table-column prop="txHash" label="交易哈希" min-width="220" show-overflow-tooltip />
          <el-table-column label="状态" width="120">
            <template #default="{ row }">
              <el-tag :type="statusTag(row.status)">{{ statusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="adapterStatus" label="适配器状态" min-width="150" show-overflow-tooltip />
          <el-table-column prop="createdBy" label="创建管理员" width="110" />
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openCollectionStatusDialog(row)">更新状态</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="channelDialogVisible" :title="editingChannel ? '编辑支付通道' : '新增支付通道'" width="720px">
      <el-form :model="channelForm" label-width="120px">
        <el-form-item label="通道编码" required><el-input v-model="channelForm.channelCode" maxlength="64" /></el-form-item>
        <el-form-item label="通道名称" required><el-input v-model="channelForm.name" maxlength="128" /></el-form-item>
        <el-form-item label="币种" required><el-input v-model="channelForm.currency" maxlength="16" /></el-form-item>
        <el-form-item label="网络" required><el-input v-model="channelForm.network" maxlength="32" /></el-form-item>
        <el-form-item label="充值地址"><el-input v-model="channelForm.depositAddress" maxlength="192" /></el-form-item>
        <el-form-item label="归集地址"><el-input v-model="channelForm.collectionAddress" maxlength="192" /></el-form-item>
        <el-form-item label="最低充值" required><el-input-number v-model="channelForm.minRechargeAmount" :min="0" :precision="8" :step="1" /></el-form-item>
        <el-form-item label="最低提现" required><el-input-number v-model="channelForm.minWithdrawAmount" :min="0" :precision="8" :step="1" /></el-form-item>
        <el-form-item label="提现手续费" required><el-input-number v-model="channelForm.withdrawFee" :min="0" :precision="8" :step="1" /></el-form-item>
        <el-form-item label="排序" required><el-input-number v-model="channelForm.sortOrder" :min="0" :precision="0" :step="10" /></el-form-item>
        <el-form-item label="业务开关" required>
          <el-checkbox v-model="channelForm.rechargeEnabled">开启充值</el-checkbox>
          <el-checkbox v-model="channelForm.withdrawEnabled">开启提现</el-checkbox>
          <el-checkbox v-model="channelForm.enabled">通道启用</el-checkbox>
        </el-form-item>
        <el-form-item label="自动化边界" required>
          <el-checkbox v-model="channelForm.autoCallbackEnabled">预留自动回调</el-checkbox>
          <el-checkbox v-model="channelForm.autoWithdrawEnabled">预留自动提现</el-checkbox>
          <span class="form-tip">这里只保存开关，不保存第三方密钥。</span>
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="channelForm.remark" type="textarea" :rows="3" maxlength="500" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="channelDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveChannel">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="paymentOrderDialogVisible" title="新增支付订单框架" width="620px">
      <el-form :model="paymentOrderForm" label-width="120px">
        <el-form-item label="会员 ID" required><el-input-number v-model="paymentOrderForm.userId" :min="1" :precision="0" /></el-form-item>
        <el-form-item label="支付通道" required>
          <el-select v-model="paymentOrderForm.channelId" filterable placeholder="请选择通道">
            <el-option v-for="channel in channels" :key="channel.id" :label="`${channel.name} / ${channel.network}`" :value="channel.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="订单类型" required>
          <el-select v-model="paymentOrderForm.orderType">
            <el-option label="充值" value="RECHARGE" />
            <el-option label="提现" value="WITHDRAW" />
          </el-select>
        </el-form-item>
        <el-form-item label="金额" required><el-input-number v-model="paymentOrderForm.amount" :min="0.00000001" :precision="8" :step="1" /></el-form-item>
        <el-form-item label="地址"><el-input v-model="paymentOrderForm.address" maxlength="192" /></el-form-item>
        <el-form-item label="交易哈希"><el-input v-model="paymentOrderForm.txHash" maxlength="128" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="paymentOrderForm.remark" type="textarea" :rows="3" maxlength="500" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="paymentOrderDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="savePaymentOrder">创建</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="paymentStatusDialogVisible" title="更新支付订单状态" width="620px">
      <el-form :model="paymentStatusForm" label-width="120px">
        <el-form-item label="目标订单"><el-input :model-value="editingPaymentOrder?.orderNo ?? '-'" disabled /></el-form-item>
        <el-form-item label="状态" required>
          <el-select v-model="paymentStatusForm.status">
            <el-option label="待处理" value="PENDING" />
            <el-option label="处理中" value="PROCESSING" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="失败" value="FAILED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item label="适配器状态"><el-input v-model="paymentStatusForm.adapterStatus" maxlength="64" /></el-form-item>
        <el-form-item label="交易哈希"><el-input v-model="paymentStatusForm.txHash" maxlength="128" /></el-form-item>
        <el-form-item label="回调内容"><el-input v-model="paymentStatusForm.callbackPayload" type="textarea" :rows="4" maxlength="4000" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="paymentStatusForm.remark" type="textarea" :rows="3" maxlength="500" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="paymentStatusDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="savePaymentStatus">保存状态</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="collectionDialogVisible" title="新增归集订单" width="620px">
      <el-form :model="collectionForm" label-width="120px">
        <el-form-item label="支付通道" required>
          <el-select v-model="collectionForm.channelId" filterable placeholder="请选择通道">
            <el-option v-for="channel in channels" :key="channel.id" :label="`${channel.name} / ${channel.network}`" :value="channel.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="来源地址" required><el-input v-model="collectionForm.sourceAddress" maxlength="192" /></el-form-item>
        <el-form-item label="目标地址"><el-input v-model="collectionForm.targetAddress" maxlength="192" placeholder="不填则使用通道归集地址" /></el-form-item>
        <el-form-item label="金额" required><el-input-number v-model="collectionForm.amount" :min="0.00000001" :precision="8" :step="1" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="collectionForm.remark" type="textarea" :rows="3" maxlength="500" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="collectionDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveCollectionOrder">创建</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="collectionStatusDialogVisible" title="更新归集订单状态" width="620px">
      <el-form :model="collectionStatusForm" label-width="120px">
        <el-form-item label="目标订单"><el-input :model-value="editingCollectionOrder?.orderNo ?? '-'" disabled /></el-form-item>
        <el-form-item label="状态" required>
          <el-select v-model="collectionStatusForm.status">
            <el-option label="待处理" value="PENDING" />
            <el-option label="处理中" value="PROCESSING" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="失败" value="FAILED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item label="适配器状态"><el-input v-model="collectionStatusForm.adapterStatus" maxlength="64" /></el-form-item>
        <el-form-item label="交易哈希"><el-input v-model="collectionStatusForm.txHash" maxlength="128" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="collectionStatusForm.remark" type="textarea" :rows="3" maxlength="500" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="collectionStatusDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveCollectionStatus">保存状态</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  api,
  type CollectionOrderItem,
  type CreateCollectionOrderPayload,
  type CreatePaymentOrderPayload,
  type PaymentChannelItem,
  type PaymentOrderItem,
  type PaymentOrderStatus,
  type PaymentOrderType,
  type SavePaymentChannelPayload,
  type TransferOrderItem,
  type TransferOrderStatus,
  type UpdateCollectionOrderStatusPayload,
  type UpdatePaymentOrderStatusPayload,
} from '../api'

const activeTab = ref('channels')
const loading = ref(false)
const saving = ref(false)
const channelDialogVisible = ref(false)
const paymentOrderDialogVisible = ref(false)
const paymentStatusDialogVisible = ref(false)
const collectionDialogVisible = ref(false)
const collectionStatusDialogVisible = ref(false)
const editingChannel = ref<PaymentChannelItem | null>(null)
const editingPaymentOrder = ref<PaymentOrderItem | null>(null)
const editingCollectionOrder = ref<CollectionOrderItem | null>(null)
const channels = ref<PaymentChannelItem[]>([])
const transfers = ref<TransferOrderItem[]>([])
const paymentOrders = ref<PaymentOrderItem[]>([])
const collectionOrders = ref<CollectionOrderItem[]>([])

const channelForm = reactive<SavePaymentChannelPayload>({
  channelCode: '',
  name: '',
  currency: 'USDT',
  network: 'TRC20',
  depositAddress: '',
  collectionAddress: '',
  withdrawEnabled: true,
  rechargeEnabled: true,
  autoCallbackEnabled: false,
  autoWithdrawEnabled: false,
  minRechargeAmount: 1,
  minWithdrawAmount: 10,
  withdrawFee: 1,
  sortOrder: 0,
  enabled: true,
  remark: '',
})

const paymentOrderForm = reactive<CreatePaymentOrderPayload>({
  userId: 1,
  channelId: 0,
  orderType: 'RECHARGE',
  amount: 1,
  address: '',
  txHash: '',
  remark: '',
})

const paymentStatusForm = reactive<UpdatePaymentOrderStatusPayload>({
  status: 'PENDING',
  adapterStatus: '',
  txHash: '',
  callbackPayload: '',
  remark: '',
})

const collectionForm = reactive<CreateCollectionOrderPayload>({
  channelId: 0,
  sourceAddress: '',
  targetAddress: '',
  amount: 1,
  remark: '',
})

const collectionStatusForm = reactive<UpdateCollectionOrderStatusPayload>({
  status: 'PENDING',
  adapterStatus: '',
  txHash: '',
  remark: '',
})

// 统计启用通道数量，页面顶部用于快速判断前台是否有可展示通道。
const enabledChannelCount = computed(() => channels.value.filter(channel => channel.enabled).length)

// 统一展示金额精度，后台通道金额、订单金额和前台钱包账务保持同一口径。
const money = (value: number) => Number(value).toFixed(8)

// 统一格式化后台时间，空时间用短横线表示尚未处理完成。
const dateTime = (value?: string) => (value ? new Date(value).toLocaleString() : '-')

// 将布尔开关转换成运营人员可读文案。
const boolText = (value: boolean) => (value ? '开' : '关')

// 将站内转账状态转换成后台审计文案；当前转账只有完成态，资金变更在创建事务内完成。
const transferStatusText = (status: TransferOrderStatus) => ({ COMPLETED: '已完成' })[status]

// 将支付订单类型转换成财务可读文案，避免充值和提现框架订单混淆。
const orderTypeText = (type: PaymentOrderType) => ({ RECHARGE: '充值', WITHDRAW: '提现' })[type]

// 将支付和归集订单状态转换成后台可读文案。
const statusText = (status: PaymentOrderStatus) => ({
  PENDING: '待处理',
  PROCESSING: '处理中',
  COMPLETED: '已完成',
  FAILED: '失败',
  CANCELLED: '已取消',
})[status]

// 将状态转换成标签样式，突出待处理、成功和失败订单。
const statusTag = (status: PaymentOrderStatus) => {
  const map = {
    PENDING: 'warning',
    PROCESSING: 'primary',
    COMPLETED: 'success',
    FAILED: 'danger',
    CANCELLED: 'info',
  } as const
  return map[status]
}

// 同时刷新通道、转账、支付订单和归集订单，保证财务看到同一时间点的支付状态。
const reload = async () => {
  try {
    loading.value = true
    const [nextChannels, nextTransfers, nextPaymentOrders, nextCollectionOrders] = await Promise.all([
      api.adminPaymentChannels(),
      api.adminTransferOrders(),
      api.adminPaymentOrders(),
      api.adminCollectionOrders(),
    ])
    channels.value = nextChannels
    transfers.value = nextTransfers
    paymentOrders.value = nextPaymentOrders
    collectionOrders.value = nextCollectionOrders
  } finally {
    loading.value = false
  }
}

// 获取默认通道 ID，新建支付订单和归集订单时优先使用第一条通道，减少运营误填。
const defaultChannelId = () => channels.value[0]?.id ?? 0

// 重置通道表单，新增时避免复用上一次编辑的地址、开关和自动化边界。
const resetChannelForm = () => {
  Object.assign(channelForm, {
    channelCode: '',
    name: '',
    currency: 'USDT',
    network: 'TRC20',
    depositAddress: '',
    collectionAddress: '',
    withdrawEnabled: true,
    rechargeEnabled: true,
    autoCallbackEnabled: false,
    autoWithdrawEnabled: false,
    minRechargeAmount: 1,
    minWithdrawAmount: 10,
    withdrawFee: 1,
    sortOrder: 0,
    enabled: true,
    remark: '',
  })
}

// 打开新增通道弹窗，通道只维护公开配置和适配开关，不接收任何外部密钥。
const openCreateChannel = () => {
  editingChannel.value = null
  resetChannelForm()
  channelDialogVisible.value = true
}

// 打开编辑通道弹窗，复制当前通道快照，避免输入过程直接污染列表状态。
const openEditChannel = (channel: PaymentChannelItem) => {
  editingChannel.value = channel
  Object.assign(channelForm, paymentChannelPayload(channel))
  channelDialogVisible.value = true
}

// 组装通道保存载荷，切换启停时也复用同一口径避免字段遗漏。
const paymentChannelPayload = (channel: PaymentChannelItem): SavePaymentChannelPayload => ({
  channelCode: channel.channelCode,
  name: channel.name,
  currency: channel.currency,
  network: channel.network,
  depositAddress: channel.depositAddress,
  collectionAddress: channel.collectionAddress,
  withdrawEnabled: channel.withdrawEnabled,
  rechargeEnabled: channel.rechargeEnabled,
  autoCallbackEnabled: channel.autoCallbackEnabled,
  autoWithdrawEnabled: channel.autoWithdrawEnabled,
  minRechargeAmount: channel.minRechargeAmount,
  minWithdrawAmount: channel.minWithdrawAmount,
  withdrawFee: channel.withdrawFee,
  sortOrder: channel.sortOrder,
  enabled: channel.enabled,
  remark: channel.remark,
})

// 保存支付通道配置，配置变更只影响前台展示和后续订单，不改写历史订单。
const saveChannel = async () => {
  try {
    saving.value = true
    if (editingChannel.value) {
      await api.updatePaymentChannel(editingChannel.value.id, channelForm)
    } else {
      await api.createPaymentChannel(channelForm)
    }
    ElMessage.success('支付通道已保存')
    channelDialogVisible.value = false
    await reload()
  } finally {
    saving.value = false
  }
}

// 切换通道启停状态。停用后不会出现在前台通道列表，也不能再创建新订单。
const toggleChannel = async (channel: PaymentChannelItem) => {
  const nextEnabled = !channel.enabled
  await ElMessageBox.confirm(`确认${nextEnabled ? '启用' : '停用'}该支付通道？`, '支付通道状态', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
  })
  await api.updatePaymentChannel(channel.id, { ...paymentChannelPayload(channel), enabled: nextEnabled })
  ElMessage.success(`通道已${nextEnabled ? '启用' : '停用'}`)
  await reload()
}

// 打开新增支付订单弹窗，订单只记录自动化适配边界，不直接进行充值入账或提现扣减。
const openCreatePaymentOrder = () => {
  Object.assign(paymentOrderForm, {
    userId: 1,
    channelId: defaultChannelId(),
    orderType: 'RECHARGE',
    amount: 1,
    address: '',
    txHash: '',
    remark: '',
  })
  paymentOrderDialogVisible.value = true
}

// 创建支付订单框架。真实资金仍由充值和提现审核链路处理，避免支付适配状态绕过钱包规则。
const savePaymentOrder = async () => {
  if (!paymentOrderForm.channelId) {
    ElMessage.warning('请先选择支付通道')
    return
  }
  try {
    saving.value = true
    await api.createPaymentOrder(paymentOrderForm)
    ElMessage.success('支付订单已创建')
    paymentOrderDialogVisible.value = false
    activeTab.value = 'paymentOrders'
    await reload()
  } finally {
    saving.value = false
  }
}

// 打开支付订单状态弹窗，状态更新只保存审计信息，不触发钱包余额变动。
const openPaymentStatusDialog = (order: PaymentOrderItem) => {
  editingPaymentOrder.value = order
  Object.assign(paymentStatusForm, {
    status: order.status,
    adapterStatus: order.adapterStatus ?? '',
    txHash: order.txHash ?? '',
    callbackPayload: order.callbackPayload ?? '',
    remark: order.remark ?? '',
  })
  paymentStatusDialogVisible.value = true
}

// 保存支付订单状态。完成、失败和取消会由后端记录处理时间，但不会生成资金流水。
const savePaymentStatus = async () => {
  if (!editingPaymentOrder.value) {
    return
  }
  try {
    saving.value = true
    await api.updatePaymentOrderStatus(editingPaymentOrder.value.id, paymentStatusForm)
    ElMessage.success('支付订单状态已更新')
    paymentStatusDialogVisible.value = false
    await reload()
  } finally {
    saving.value = false
  }
}

// 打开新增归集订单弹窗，默认目标地址可由后端从通道归集地址兜底。
const openCreateCollectionOrder = () => {
  Object.assign(collectionForm, {
    channelId: defaultChannelId(),
    sourceAddress: '',
    targetAddress: '',
    amount: 1,
    remark: '',
  })
  collectionDialogVisible.value = true
}

// 创建归集订单。归集订单只记录链上处理计划和审计字段，不执行真实链上转账。
const saveCollectionOrder = async () => {
  if (!collectionForm.channelId) {
    ElMessage.warning('请先选择支付通道')
    return
  }
  try {
    saving.value = true
    await api.createCollectionOrder(collectionForm)
    ElMessage.success('归集订单已创建')
    collectionDialogVisible.value = false
    activeTab.value = 'collections'
    await reload()
  } finally {
    saving.value = false
  }
}

// 打开归集订单状态弹窗，状态变更只影响归集订单自身，不进入用户账务。
const openCollectionStatusDialog = (order: CollectionOrderItem) => {
  editingCollectionOrder.value = order
  Object.assign(collectionStatusForm, {
    status: order.status,
    adapterStatus: order.adapterStatus ?? '',
    txHash: order.txHash ?? '',
    remark: order.remark ?? '',
  })
  collectionStatusDialogVisible.value = true
}

// 保存归集订单状态。归集成功与否只用于链上处理审计，不改变会员钱包余额。
const saveCollectionStatus = async () => {
  if (!editingCollectionOrder.value) {
    return
  }
  try {
    saving.value = true
    await api.updateCollectionOrderStatus(editingCollectionOrder.value.id, collectionStatusForm)
    ElMessage.success('归集订单状态已更新')
    collectionStatusDialogVisible.value = false
    await reload()
  } finally {
    saving.value = false
  }
}

// 进入支付管理页立即加载配置和订单，避免财务基于旧通道状态操作。
onMounted(reload)
</script>

<style scoped>
.payment-metric-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.tag-gap {
  margin-left: 6px;
}
</style>
<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>抽奖管理</span>
        <div>
          <el-button :loading="loading" @click="reload">刷新</el-button>
          <el-button type="primary" :loading="savingConfig" @click="saveConfig">保存配置</el-button>
          <el-button type="success" @click="openCreatePrize">新增奖品</el-button>
          <el-button type="warning" @click="openDesignate">指定中奖</el-button>
        </div>
      </div>
    </template>

    <el-alert
      type="info"
      show-icon
      :closable="false"
      title="抽奖为每日免费次数；余额类奖品中奖后通过钱包服务入账并写流水，非余额奖品只保留中奖记录。指定中奖会在用户下一次抽奖时消费。"
    />

    <el-form :model="configForm" label-width="120px" class="section-card checkin-config-form">
      <el-form-item label="每日次数" required>
        <el-input-number v-model="configForm.dailyDrawLimit" :min="1" :precision="0" :step="1" />
        <span class="form-tip">同一用户按业务自然日统计免费抽奖次数</span>
      </el-form-item>
      <el-form-item label="抽奖入口" required>
        <el-switch v-model="configForm.enabled" active-text="启用" inactive-text="停用" />
      </el-form-item>
      <el-form-item label="配置说明">
        <el-input v-model="configForm.description" type="textarea" :rows="3" maxlength="500" show-word-limit />
      </el-form-item>
      <el-form-item v-if="config">
        <el-tag :type="config.enabled ? 'success' : 'info'">{{ config.enabled ? '当前启用' : '当前停用' }}</el-tag>
        <span class="form-tip">最近更新：{{ dateTime(config.updatedAt) }}</span>
      </el-form-item>
    </el-form>

    <el-tabs v-model="activeTab" class="section-card">
      <el-tab-pane label="奖品配置" name="prizes">
        <el-table :data="prizes" border v-loading="loading">
          <el-table-column prop="name" label="奖品名称" min-width="170" />
          <el-table-column prop="description" label="说明" min-width="220" show-overflow-tooltip />
          <el-table-column label="类型" width="120">
            <template #default="{ row }">
              <el-tag :type="prizeTag(row.prizeType)">{{ prizeTypeText(row.prizeType) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="金额" width="150">
            <template #default="{ row }">{{ row.prizeType === 'BALANCE' ? `${money(row.amount)} USDT` : '-' }}</template>
          </el-table-column>
          <el-table-column prop="weight" label="权重" width="100" />
          <el-table-column label="库存" width="120">
            <template #default="{ row }">{{ row.stock > 0 ? row.stock : '不限' }}</template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openEditPrize(row)">编辑</el-button>
              <el-button link :type="row.enabled ? 'danger' : 'success'" @click="togglePrize(row)">
                {{ row.enabled ? '停用' : '启用' }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="抽奖记录" name="records">
        <el-table :data="records" border v-loading="loading">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="account" label="账号" min-width="130">
            <template #default="{ row }">{{ row.account || `用户 #${row.userId}` }}</template>
          </el-table-column>
          <el-table-column prop="prizeName" label="奖品" min-width="170" />
          <el-table-column label="类型" width="120">
            <template #default="{ row }">
              <el-tag :type="prizeTag(row.prizeType)">{{ prizeTypeText(row.prizeType) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="金额" width="150">
            <template #default="{ row }">{{ row.prizeType === 'BALANCE' ? `${money(row.amount)} USDT` : '-' }}</template>
          </el-table-column>
          <el-table-column prop="bizNo" label="业务单号" min-width="190" />
          <el-table-column label="来源" width="110">
            <template #default="{ row }">
              <el-tag :type="row.specified ? 'warning' : 'primary'">{{ row.specified ? '指定' : '随机' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="抽奖时间" min-width="180">
            <template #default="{ row }">{{ dateTime(row.createdAt) }}</template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="指定中奖" name="designated">
        <el-table :data="designatedPrizes" border v-loading="loading">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="account" label="账号" min-width="130">
            <template #default="{ row }">{{ row.account || `用户 #${row.userId}` }}</template>
          </el-table-column>
          <el-table-column prop="prizeName" label="指定奖品" min-width="170">
            <template #default="{ row }">{{ row.prizeName || `奖品 #${row.prizeId}` }}</template>
          </el-table-column>
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <el-tag :type="row.used ? 'success' : 'warning'">{{ row.used ? '已消费' : '待消费' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="usedRecordId" label="抽奖记录" width="120" />
          <el-table-column prop="remark" label="备注" min-width="180" show-overflow-tooltip />
          <el-table-column prop="createdBy" label="创建管理员" width="120" />
          <el-table-column prop="usedAt" label="消费时间" min-width="180">
            <template #default="{ row }">{{ row.usedAt ? dateTime(row.usedAt) : '-' }}</template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建时间" min-width="180">
            <template #default="{ row }">{{ dateTime(row.createdAt) }}</template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="prizeDialogVisible" :title="editingPrize ? '编辑奖品' : '新增奖品'" width="580px">
      <el-form :model="prizeForm" label-width="110px">
        <el-form-item label="奖品名称" required>
          <el-input v-model="prizeForm.name" maxlength="128" />
        </el-form-item>
        <el-form-item label="奖品说明">
          <el-input v-model="prizeForm.description" type="textarea" :rows="3" maxlength="500" />
        </el-form-item>
        <el-form-item label="奖品类型" required>
          <el-select v-model="prizeForm.prizeType">
            <el-option label="余额奖励" value="BALANCE" />
            <el-option label="虚拟奖品" value="VIRTUAL" />
            <el-option label="谢谢参与" value="NONE" />
          </el-select>
        </el-form-item>
        <el-form-item label="奖励金额" required>
          <el-input-number v-model="prizeForm.amount" :min="0" :precision="8" :step="1" :disabled="prizeForm.prizeType !== 'BALANCE'" />
          <span class="form-tip">只有余额奖励会进入钱包流水</span>
        </el-form-item>
        <el-form-item label="中奖权重" required>
          <el-input-number v-model="prizeForm.weight" :min="1" :precision="0" :step="1" />
        </el-form-item>
        <el-form-item label="库存" required>
          <el-input-number v-model="prizeForm.stock" :min="0" :precision="0" :step="1" />
          <span class="form-tip">0 表示不限库存，正数会在抽中时扣减</span>
        </el-form-item>
        <el-form-item label="状态" required>
          <el-switch v-model="prizeForm.enabled" active-text="启用" inactive-text="停用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="prizeDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="savingPrize" @click="savePrize">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="designateDialogVisible" title="指定用户下一次中奖" width="520px">
      <el-form :model="designateForm" label-width="110px">
        <el-form-item label="用户 ID" required>
          <el-input-number v-model="designateForm.userId" :min="1" :precision="0" :step="1" />
        </el-form-item>
        <el-form-item label="指定奖品" required>
          <el-select v-model="designateForm.prizeId" filterable placeholder="请选择启用奖品">
            <el-option
              v-for="prize in enabledPrizes"
              :key="prize.id"
              :label="`${prize.name} · ${prizeTypeText(prize.prizeType)}`"
              :value="prize.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="designateForm.remark" type="textarea" :rows="3" maxlength="500" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="designateDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="savingDesignate" @click="saveDesignate">保存指定</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ElMessage, ElMessageBox } from 'element-plus'
import { computed, onMounted, reactive, ref } from 'vue'
import {
  api,
  type DesignateLotteryPrizePayload,
  type LotteryConfig,
  type LotteryDesignatedPrizeItem,
  type LotteryPrizeItem,
  type LotteryPrizeType,
  type LotteryRecordItem,
  type SaveLotteryConfigPayload,
  type SaveLotteryPrizePayload,
} from '../api'

const activeTab = ref('prizes')
const loading = ref(false)
const savingConfig = ref(false)
const savingPrize = ref(false)
const savingDesignate = ref(false)
const prizeDialogVisible = ref(false)
const designateDialogVisible = ref(false)
const editingPrize = ref<LotteryPrizeItem | null>(null)
const config = ref<LotteryConfig | null>(null)
const prizes = ref<LotteryPrizeItem[]>([])
const records = ref<LotteryRecordItem[]>([])
const designatedPrizes = ref<LotteryDesignatedPrizeItem[]>([])

const configForm = reactive<SaveLotteryConfigPayload>({
  dailyDrawLimit: 1,
  enabled: true,
  description: '',
})

const prizeForm = reactive<SaveLotteryPrizePayload>({
  name: '',
  description: '',
  prizeType: 'BALANCE',
  amount: 1,
  weight: 10,
  stock: 0,
  enabled: true,
})

const designateForm = reactive<DesignateLotteryPrizePayload>({
  userId: 1,
  prizeId: 0,
  remark: '',
})

// 指定中奖只能选择当前启用奖品，避免创建后用户抽奖时立即因奖品停用失败。
const enabledPrizes = computed(() => prizes.value.filter(prize => prize.enabled))

// 统一展示金额精度，后台奖品配置、中奖记录和钱包流水保持同一金额口径。
const money = (value: number) => Number(value).toFixed(8)

// 统一格式化后台时间，方便管理员核对抽奖、指定和配置更新时间。
const dateTime = (value: string) => new Date(value).toLocaleString()

// 将奖品类型转换成后台运营可读文案。
const prizeTypeText = (type: LotteryPrizeType) => {
  const map = {
    BALANCE: '余额奖励',
    VIRTUAL: '虚拟奖品',
    NONE: '谢谢参与',
  }
  return map[type]
}

// 将奖品类型映射成后台标签颜色，突出余额奖和非资金奖的资金差异。
const prizeTag = (type: LotteryPrizeType) => {
  const map = {
    BALANCE: 'success',
    VIRTUAL: 'warning',
    NONE: 'info',
  } as const
  return map[type]
}

// 将服务端配置复制到表单，避免输入过程直接污染当前配置快照。
const syncConfigForm = (nextConfig: LotteryConfig) => {
  config.value = nextConfig
  Object.assign(configForm, {
    dailyDrawLimit: nextConfig.dailyDrawLimit,
    enabled: nextConfig.enabled,
    description: nextConfig.description ?? '',
  })
}

// 同时加载抽奖配置、奖品、中奖记录和指定中奖记录，保证后台操作基于同一时间窗口数据。
const reload = async () => {
  try {
    loading.value = true
    const [nextConfig, nextPrizes, nextRecords, nextDesignatedPrizes] = await Promise.all([
      api.adminLotteryConfig(),
      api.adminLotteryPrizes(),
      api.adminLotteryRecords(),
      api.adminLotteryDesignatedPrizes(),
    ])
    syncConfigForm(nextConfig)
    prizes.value = nextPrizes
    records.value = nextRecords
    designatedPrizes.value = nextDesignatedPrizes
  } finally {
    loading.value = false
  }
}

// 保存抽奖配置。次数必须大于 0，配置只影响后续抽奖，不修改历史中奖记录。
const saveConfig = async () => {
  if (Number(configForm.dailyDrawLimit) <= 0) {
    ElMessage.warning('每日次数必须大于 0')
    return
  }

  try {
    savingConfig.value = true
    const saved = await api.saveLotteryConfig({
      dailyDrawLimit: Number(configForm.dailyDrawLimit),
      enabled: configForm.enabled,
      description: (configForm.description ?? '').trim() || undefined,
    })
    syncConfigForm(saved)
    ElMessage.success('抽奖配置已保存')
  } finally {
    savingConfig.value = false
  }
}

// 打开新增奖品弹窗时重置表单，避免复用上次编辑的库存或权重。
const openCreatePrize = () => {
  editingPrize.value = null
  Object.assign(prizeForm, {
    name: '',
    description: '',
    prizeType: 'BALANCE' as LotteryPrizeType,
    amount: 1,
    weight: 10,
    stock: 0,
    enabled: true,
  })
  prizeDialogVisible.value = true
}

// 打开奖品编辑弹窗时复制当前行，避免输入过程直接改动表格展示数据。
const openEditPrize = (prize: LotteryPrizeItem) => {
  editingPrize.value = prize
  Object.assign(prizeForm, {
    name: prize.name,
    description: prize.description ?? '',
    prizeType: prize.prizeType,
    amount: Number(prize.amount),
    weight: prize.weight,
    stock: prize.stock,
    enabled: prize.enabled,
  })
  prizeDialogVisible.value = true
}

// 保存奖品配置。余额奖必须配置正金额，非余额奖金额会由后端规整为 0。
const savePrize = async () => {
  if (!prizeForm.name.trim()) {
    ElMessage.warning('请输入奖品名称')
    return
  }
  if (prizeForm.prizeType === 'BALANCE' && Number(prizeForm.amount) <= 0) {
    ElMessage.warning('余额奖励金额必须大于 0')
    return
  }

  const payload: SaveLotteryPrizePayload = {
    name: prizeForm.name.trim(),
    description: (prizeForm.description ?? '').trim() || undefined,
    prizeType: prizeForm.prizeType,
    amount: prizeForm.prizeType === 'BALANCE' ? Number(prizeForm.amount) : 0,
    weight: Number(prizeForm.weight),
    stock: Number(prizeForm.stock),
    enabled: prizeForm.enabled,
  }

  try {
    savingPrize.value = true
    if (editingPrize.value) {
      await api.updateLotteryPrize(editingPrize.value.id, payload)
      ElMessage.success('奖品已更新')
    } else {
      await api.createLotteryPrize(payload)
      ElMessage.success('奖品已创建')
    }
    prizeDialogVisible.value = false
    await reload()
  } finally {
    savingPrize.value = false
  }
}

// 启停奖品只影响后续抽奖，历史中奖记录保留当时奖品快照和入账业务号。
const togglePrize = async (prize: LotteryPrizeItem) => {
  await api.updateLotteryPrize(prize.id, {
    name: prize.name,
    description: prize.description,
    prizeType: prize.prizeType,
    amount: Number(prize.amount),
    weight: prize.weight,
    stock: prize.stock,
    enabled: !prize.enabled,
  })
  ElMessage.success(prize.enabled ? '奖品已停用' : '奖品已启用')
  await reload()
}

// 打开指定中奖弹窗。默认选中首个启用奖品，减少管理员空提交。
const openDesignate = () => {
  if (!enabledPrizes.value.length) {
    ElMessage.warning('请先启用至少一个奖品')
    return
  }
  Object.assign(designateForm, {
    userId: 1,
    prizeId: enabledPrizes.value[0].id,
    remark: '',
  })
  designateDialogVisible.value = true
}

// 保存指定中奖前二次确认，因为这是后台强干预，会影响用户下一次抽奖结果。
const saveDesignate = async () => {
  if (!designateForm.userId || !designateForm.prizeId) {
    ElMessage.warning('请选择用户和奖品')
    return
  }

  await ElMessageBox.confirm('指定中奖会在该用户下一次抽奖时优先生效，确认继续？', '确认指定中奖', {
    type: 'warning',
  })

  try {
    savingDesignate.value = true
    await api.designateLotteryPrize({
      userId: Number(designateForm.userId),
      prizeId: Number(designateForm.prizeId),
      remark: (designateForm.remark ?? '').trim() || undefined,
    })
    ElMessage.success('指定中奖已保存')
    designateDialogVisible.value = false
    await reload()
  } finally {
    savingDesignate.value = false
  }
}

// 进入抽奖管理页立即读取配置、奖品、记录和指定中奖状态，避免管理员基于旧奖池操作。
onMounted(reload)
</script>
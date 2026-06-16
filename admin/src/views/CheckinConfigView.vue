<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>签到管理</span>
        <div>
          <el-button :loading="loading" @click="reload">刷新</el-button>
          <el-button type="primary" :loading="saving" @click="saveConfig">保存配置</el-button>
        </div>
      </div>
    </template>

    <el-alert
      type="info"
      show-icon
      :closable="false"
      title="签到奖励属于运营发放类余额入账，保存配置只影响后续签到；历史签到记录保留当时奖励金额和钱包入账业务号。"
    />

    <el-form :model="form" label-width="110px" class="section-card checkin-config-form">
      <el-form-item label="每日奖励" required>
        <el-input-number v-model="form.rewardAmount" :min="0.01" :precision="8" :step="0.5" />
        <span class="form-tip">签到成功后直接进入用户可用余额，并写入钱包流水</span>
      </el-form-item>
      <el-form-item label="签到入口" required>
        <el-switch v-model="form.enabled" active-text="启用" inactive-text="停用" />
      </el-form-item>
      <el-form-item label="配置说明">
        <el-input v-model="form.description" type="textarea" :rows="3" maxlength="255" show-word-limit />
      </el-form-item>
      <el-form-item v-if="config">
        <el-tag :type="config.enabled ? 'success' : 'info'">{{ config.enabled ? '当前启用' : '当前停用' }}</el-tag>
        <span class="form-tip">最近更新：{{ dateTime(config.updatedAt) }}</span>
      </el-form-item>
    </el-form>

    <el-table :data="records" border v-loading="loading" class="section-card">
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column prop="account" label="账号" min-width="140">
        <template #default="{ row }">{{ row.account || `用户 #${row.userId}` }}</template>
      </el-table-column>
      <el-table-column prop="checkinDate" label="签到日期" width="140" />
      <el-table-column label="奖励金额" width="160">
        <template #default="{ row }">{{ money(row.rewardAmount) }} USDT</template>
      </el-table-column>
      <el-table-column prop="bizNo" label="业务单号" min-width="180" />
      <el-table-column prop="createdAt" label="签到时间" min-width="180">
        <template #default="{ row }">{{ dateTime(row.createdAt) }}</template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { onMounted, reactive, ref } from 'vue'
import { api, type CheckinConfig, type CheckinRecord, type SaveCheckinConfigPayload } from '../api'

const loading = ref(false)
const saving = ref(false)
const config = ref<CheckinConfig | null>(null)
const records = ref<CheckinRecord[]>([])

const form = reactive<SaveCheckinConfigPayload>({
  rewardAmount: 0.5,
  enabled: true,
  description: '',
})

// 统一展示签到奖励精度，后台配置、记录和钱包流水保持同一金额口径。
const money = (value: number) => Number(value).toFixed(8)

// 统一格式化后台时间，方便管理员核对配置更新时间和用户签到时间。
const dateTime = (value: string) => new Date(value).toLocaleString()

// 将服务端配置复制到表单，避免表单输入直接污染当前配置快照。
const syncForm = (nextConfig: CheckinConfig) => {
  config.value = nextConfig
  Object.assign(form, {
    rewardAmount: Number(nextConfig.rewardAmount),
    enabled: nextConfig.enabled,
    description: nextConfig.description ?? '',
  })
}

// 拉取签到配置和记录。后台记录用于核对奖励发放，配置用于运营调整后续签到入口。
const reload = async () => {
  try {
    loading.value = true
    const [nextConfig, nextRecords] = await Promise.all([
      api.adminCheckinConfig(),
      api.adminCheckinRecords(),
    ])
    syncForm(nextConfig)
    records.value = nextRecords
  } finally {
    loading.value = false
  }
}

// 保存签到配置。金额必须大于 0，配置变更不会修改已有签到和钱包流水。
const saveConfig = async () => {
  if (Number(form.rewardAmount) <= 0) {
    ElMessage.warning('每日奖励必须大于 0')
    return
  }

  try {
    saving.value = true
    const saved = await api.saveCheckinConfig({
      rewardAmount: Number(form.rewardAmount),
      enabled: form.enabled,
      description: (form.description ?? '').trim() || undefined,
    })
    syncForm(saved)
    ElMessage.success('签到配置已保存')
  } finally {
    saving.value = false
  }
}

// 进入签到管理页立即读取配置和记录，避免管理员基于旧奖励状态操作。
onMounted(reload)
</script>
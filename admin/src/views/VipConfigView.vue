<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>VIP 等级配置</span>
        <div>
          <el-button :loading="loading" @click="loadLevels">刷新</el-button>
          <el-button type="primary" @click="openCreate">新增等级</el-button>
        </div>
      </div>
    </template>

    <el-alert
      class="section-card"
      type="warning"
      show-icon
      :closable="false"
      title="VIP 配置会影响购买价格、每日任务额度和邀请返佣比例；调整后会立即影响后续购买、领取和结算。"
    />

    <el-table :data="levels" border v-loading="loading" class="section-card">
      <el-table-column label="等级" width="100">
        <template #default="{ row }">VIP{{ row.levelNo }}</template>
      </el-table-column>
      <el-table-column prop="name" label="名称" min-width="140" />
      <el-table-column label="升级价格" width="180">
        <template #default="{ row }">{{ money(row.price) }} USDT</template>
      </el-table-column>
      <el-table-column prop="dailyTaskLimit" label="每日任务额度" width="140" />
      <el-table-column label="收益系数" width="140">
        <template #default="{ row }">{{ rate(row.commissionRate) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" min-width="180" />
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link :type="row.enabled ? 'danger' : 'success'" @click="toggleEnabled(row)">
            {{ row.enabled ? '停用' : '启用' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editingLevel ? '编辑 VIP 等级' : '新增 VIP 等级'" width="560px">
      <el-form :model="form" label-width="112px">
        <el-form-item label="等级编号" required>
          <el-input-number v-model="form.levelNo" :min="0" :precision="0" :step="1" :disabled="Boolean(editingLevel)" />
        </el-form-item>
        <el-form-item label="等级名称" required>
          <el-input v-model="form.name" maxlength="64" />
        </el-form-item>
        <el-form-item label="升级价格" required>
          <el-input-number v-model="form.price" :min="0" :precision="8" :step="10" />
        </el-form-item>
        <el-form-item label="每日任务额度" required>
          <el-input-number v-model="form.dailyTaskLimit" :min="0" :precision="0" :step="1" />
        </el-form-item>
        <el-form-item label="收益系数" required>
          <el-input-number v-model="form.commissionRate" :min="0" :precision="6" :step="0.01" />
        </el-form-item>
        <el-form-item label="状态" required>
          <el-switch v-model="form.enabled" active-text="启用" inactive-text="停用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveLevel">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { onMounted, reactive, ref } from 'vue'
import { api, type SaveVipLevelPayload, type VipLevel } from '../api'

const levels = ref<VipLevel[]>([])
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const editingLevel = ref<VipLevel | null>(null)

const form = reactive<SaveVipLevelPayload>({
  levelNo: 0,
  name: '',
  price: 0,
  dailyTaskLimit: 0,
  commissionRate: 0,
  enabled: true,
})

// 统一展示 VIP 价格精度，避免后台配置页和用户钱包金额口径不一致。
const money = (value: number) => Number(value).toFixed(8)

// 收益系数直接展示平台结算倍率，方便运营按任务收益比例判断返佣影响。
const rate = (value: number) => Number(value).toFixed(6)

// 读取全部 VIP 等级配置，包含停用等级，保证运营能恢复历史配置。
const loadLevels = async () => {
  try {
    loading.value = true
    levels.value = await api.adminVipLevels()
  } finally {
    loading.value = false
  }
}

// 打开新增弹窗时预填下一个等级编号，减少重复配置同一 VIP 等级的概率。
const openCreate = () => {
  const maxLevelNo = levels.value.reduce((max, level) => Math.max(max, level.levelNo), -1)
  editingLevel.value = null
  Object.assign(form, {
    levelNo: maxLevelNo + 1,
    name: '',
    price: 0,
    dailyTaskLimit: 0,
    commissionRate: 0,
    enabled: true,
  })
  dialogVisible.value = true
}

// 打开编辑弹窗时复制当前配置，避免输入过程直接污染表格行数据。
const openEdit = (level: VipLevel) => {
  editingLevel.value = level
  Object.assign(form, {
    levelNo: level.levelNo,
    name: level.name,
    price: Number(level.price),
    dailyTaskLimit: level.dailyTaskLimit,
    commissionRate: Number(level.commissionRate),
    enabled: level.enabled,
  })
  dialogVisible.value = true
}

// 生成保存请求，统一做前端轻校验；最终合法性仍由后端校验，防止绕过页面直接写入异常配置。
const buildPayload = (): SaveVipLevelPayload | null => {
  if (!form.name.trim()) {
    ElMessage.warning('请输入等级名称')
    return null
  }
  if (Number(form.price) < 0 || Number(form.dailyTaskLimit) < 0 || Number(form.commissionRate) < 0) {
    ElMessage.warning('价格、额度和收益系数不能小于 0')
    return null
  }
  return {
    levelNo: Number(form.levelNo),
    name: form.name.trim(),
    price: Number(form.price),
    dailyTaskLimit: Number(form.dailyTaskLimit),
    commissionRate: Number(form.commissionRate),
    enabled: form.enabled,
  }
}

// 保存 VIP 等级配置。后端按 levelNo 幂等更新，避免同等级重复创建导致用户权益口径分裂。
const saveLevel = async () => {
  const payload = buildPayload()
  if (!payload) {
    return
  }

  try {
    saving.value = true
    await api.saveVipLevel(payload)
    ElMessage.success(editingLevel.value ? 'VIP 等级已更新' : 'VIP 等级已创建')
    dialogVisible.value = false
    await loadLevels()
  } finally {
    saving.value = false
  }
}

// 启停等级不会删除配置，避免历史用户等级、账变和收益记录失去可追溯口径。
const toggleEnabled = async (level: VipLevel) => {
  await api.saveVipLevel({
    levelNo: level.levelNo,
    name: level.name,
    price: Number(level.price),
    dailyTaskLimit: level.dailyTaskLimit,
    commissionRate: Number(level.commissionRate),
    enabled: !level.enabled,
  })
  ElMessage.success(level.enabled ? 'VIP 等级已停用' : 'VIP 等级已启用')
  await loadLevels()
}

// 进入 VIP 配置页立即读取真实配置，避免运营基于种子数据或旧缓存做调整。
onMounted(loadLevels)
</script>
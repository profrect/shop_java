<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>任务配置</span>
        <div>
          <el-button :loading="loading" @click="loadTasks">刷新</el-button>
          <el-button type="primary" @click="openCreate">新增任务</el-button>
        </div>
      </div>
    </template>

    <el-table :data="tasks" border v-loading="loading">
      <el-table-column prop="title" label="任务名称" min-width="180" />
      <el-table-column prop="description" label="说明" min-width="240" show-overflow-tooltip />
      <el-table-column label="基础奖励" width="160">
        <template #default="{ row }">{{ money(row.reward) }} USDT</template>
      </el-table-column>
      <el-table-column label="收益模式" width="130">
        <template #default="{ row }">{{ rewardModeText(row.rewardMode) }}</template>
      </el-table-column>
      <el-table-column label="最低等级" width="120">
        <template #default="{ row }">VIP{{ row.requiredVipLevel }}</template>
      </el-table-column>
      <el-table-column label="每日额度" width="120">
        <template #default="{ row }">{{ row.dailyClaimLimit > 0 ? row.dailyClaimLimit : '不限' }}</template>
      </el-table-column>
      <el-table-column label="余额门槛" width="160">
        <template #default="{ row }">{{ money(row.minAvailableBalance) }} USDT</template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="row.status === 'ENABLED' ? 'success' : 'info'">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" min-width="180" />
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link :type="row.status === 'ENABLED' ? 'danger' : 'success'" @click="toggleStatus(row)">
            {{ row.status === 'ENABLED' ? '下架' : '上架' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editingTask ? '编辑任务' : '新增任务'" width="560px">
      <el-form :model="form" label-width="96px">
        <el-form-item label="任务名称" required>
          <el-input v-model="form.title" maxlength="128" />
        </el-form-item>
        <el-form-item label="任务说明">
          <el-input v-model="form.description" type="textarea" :rows="3" maxlength="2000" />
        </el-form-item>
        <el-form-item label="基础奖励" required>
          <el-input-number v-model="form.reward" :min="0.00000001" :precision="8" :step="1" />
        </el-form-item>
        <el-form-item label="收益模式" required>
          <el-select v-model="form.rewardMode">
            <el-option label="固定收益" value="FIXED" />
            <el-option label="VIP 加成" value="VIP_BONUS" />
          </el-select>
        </el-form-item>
        <el-form-item label="最低等级" required>
          <el-input-number v-model="form.requiredVipLevel" :min="0" :precision="0" :step="1" />
        </el-form-item>
        <el-form-item label="每日额度" required>
          <el-input-number v-model="form.dailyClaimLimit" :min="0" :precision="0" :step="1" />
          <span class="form-tip">0 表示不限制该任务每日领取总量</span>
        </el-form-item>
        <el-form-item label="余额门槛" required>
          <el-input-number v-model="form.minAvailableBalance" :min="0" :precision="8" :step="10" />
          <span class="form-tip">领取时只校验可用余额，不冻结或扣款</span>
        </el-form-item>
        <el-form-item label="状态" required>
          <el-select v-model="form.status">
            <el-option label="启用" value="ENABLED" />
            <el-option label="停用" value="DISABLED" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveTask">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { onMounted, reactive, ref } from 'vue'
import { api, type SaveTaskPayload, type TaskItem, type TaskRewardMode, type TaskStatus } from '../api'

const tasks = ref<TaskItem[]>([])
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const editingTask = ref<TaskItem | null>(null)

const form = reactive<SaveTaskPayload>({
  title: '',
  description: '',
  reward: 1,
  rewardMode: 'FIXED',
  requiredVipLevel: 0,
  dailyClaimLimit: 0,
  minAvailableBalance: 0,
  status: 'ENABLED',
})

// 统一展示任务奖励精度，避免后台配置和前台收益展示不一致。
const money = (value: number) => Number(value).toFixed(8)

// 将任务状态枚举转换成后台操作员可读文案。
const statusText = (status: TaskStatus) => {
  const map = {
    ENABLED: '启用',
    DISABLED: '停用',
  }
  return map[status]
}

// 将任务收益模式转换成运营可读文案，便于区分固定奖励和 VIP 加成奖励。
const rewardModeText = (mode: TaskRewardMode) => {
  const map = {
    FIXED: '固定收益',
    VIP_BONUS: 'VIP 加成',
  }
  return map[mode]
}

// 加载后台任务配置，包含已下架任务，方便运营人员恢复上架。
const loadTasks = async () => {
  try {
    loading.value = true
    tasks.value = await api.adminTasks()
  } finally {
    loading.value = false
  }
}

// 打开新增弹窗时重置表单，避免复用上一次编辑残留数据。
const openCreate = () => {
  editingTask.value = null
  Object.assign(form, {
    title: '',
    description: '',
    reward: 1,
    rewardMode: 'FIXED' as TaskRewardMode,
    requiredVipLevel: 0,
    dailyClaimLimit: 0,
    minAvailableBalance: 0,
    status: 'ENABLED' as TaskStatus,
  })
  dialogVisible.value = true
}

// 打开编辑弹窗时复制当前行数据，避免表格行被表单输入实时污染。
const openEdit = (task: TaskItem) => {
  editingTask.value = task
  Object.assign(form, {
    title: task.title,
    description: task.description ?? '',
    reward: Number(task.reward),
    rewardMode: task.rewardMode,
    requiredVipLevel: task.requiredVipLevel,
    dailyClaimLimit: task.dailyClaimLimit,
    minAvailableBalance: Number(task.minAvailableBalance),
    status: task.status,
  })
  dialogVisible.value = true
}

// 保存任务配置。新增影响新任务曝光，编辑只影响后续领取，不回改已领取记录。
const saveTask = async () => {
  if (!form.title.trim()) {
    ElMessage.warning('请输入任务名称')
    return
  }

  if (Number(form.reward) <= 0) {
    ElMessage.warning('基础奖励必须大于 0')
    return
  }
  if (Number(form.requiredVipLevel) < 0 || Number(form.dailyClaimLimit) < 0 || Number(form.minAvailableBalance) < 0) {
    ElMessage.warning('等级、每日额度和余额门槛不能小于 0')
    return
  }

  const payload: SaveTaskPayload = {
    title: form.title.trim(),
    description: (form.description ?? '').trim() || undefined,
    reward: Number(form.reward),
    rewardMode: form.rewardMode,
    requiredVipLevel: Number(form.requiredVipLevel),
    dailyClaimLimit: Number(form.dailyClaimLimit),
    minAvailableBalance: Number(form.minAvailableBalance),
    status: form.status,
  }

  try {
    saving.value = true
    if (editingTask.value) {
      await api.updateTask(editingTask.value.id, payload)
      ElMessage.success('任务已更新')
    } else {
      await api.createTask(payload)
      ElMessage.success('任务已创建')
    }
    dialogVisible.value = false
    await loadTasks()
  } finally {
    saving.value = false
  }
}

// 上下架只是切换任务开放状态，不删除历史记录，确保账务和任务记录可追溯。
const toggleStatus = async (task: TaskItem) => {
  const nextStatus: TaskStatus = task.status === 'ENABLED' ? 'DISABLED' : 'ENABLED'
  const payload: SaveTaskPayload = {
    title: task.title,
    description: task.description || undefined,
    reward: Number(task.reward),
    rewardMode: task.rewardMode,
    requiredVipLevel: task.requiredVipLevel,
    dailyClaimLimit: task.dailyClaimLimit,
    minAvailableBalance: Number(task.minAvailableBalance),
    status: nextStatus,
  }
  await api.updateTask(task.id, payload)
  ElMessage.success(nextStatus === 'ENABLED' ? '任务已上架' : '任务已下架')
  await loadTasks()
}

// 进入配置页立即读取最新任务，避免运营基于旧状态操作。
onMounted(loadTasks)
</script>
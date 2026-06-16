<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>分享任务</span>
        <div>
          <el-button :loading="loading" @click="reload">刷新</el-button>
          <el-button type="primary" @click="openCreate">新增分享任务</el-button>
        </div>
      </div>
    </template>

    <el-alert
      type="info"
      show-icon
      :closable="false"
      title="分享任务奖励必须等待后台审核通过后才入账；驳回不会改变余额，审核操作会进入后台审计日志。"
    />

    <el-tabs v-model="activeTab" class="section-card">
      <el-tab-pane label="任务配置" name="tasks">
        <el-table :data="tasks" border v-loading="loading">
          <el-table-column prop="title" label="任务名称" min-width="180" />
          <el-table-column prop="description" label="说明" min-width="220" show-overflow-tooltip />
          <el-table-column label="奖励" width="150">
            <template #default="{ row }">{{ money(row.reward) }} USDT</template>
          </el-table-column>
          <el-table-column label="最低等级" width="110">
            <template #default="{ row }">VIP{{ row.requiredVipLevel }}</template>
          </el-table-column>
          <el-table-column label="每日额度" width="110">
            <template #default="{ row }">{{ row.dailyClaimLimit > 0 ? row.dailyClaimLimit : '不限' }}</template>
          </el-table-column>
          <el-table-column prop="proofRequirement" label="凭证要求" min-width="220" show-overflow-tooltip />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 'ENABLED' ? 'success' : 'info'">{{ taskStatusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="190" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button link :type="row.status === 'ENABLED' ? 'danger' : 'success'" @click="toggleStatus(row)">
                {{ row.status === 'ENABLED' ? '停用' : '启用' }}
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
          <el-table-column prop="shareTaskTitle" label="任务" min-width="180" />
          <el-table-column label="奖励" width="150">
            <template #default="{ row }">{{ money(row.reward) }} USDT</template>
          </el-table-column>
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <el-tag :type="recordTag(row.status)">{{ recordStatusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="proofText" label="文字凭证" min-width="220" show-overflow-tooltip />
          <el-table-column prop="proofImageUrl" label="截图地址" min-width="220" show-overflow-tooltip />
          <el-table-column prop="reviewRemark" label="审核备注" min-width="180" show-overflow-tooltip />
          <el-table-column prop="createdAt" label="领取时间" min-width="180" />
          <el-table-column prop="submittedAt" label="提交时间" min-width="180" />
          <el-table-column label="操作" width="190" fixed="right">
            <template #default="{ row }">
              <el-button link type="success" :disabled="row.status !== 'SUBMITTED'" @click="review(row, 'approve')">通过</el-button>
              <el-button link type="danger" :disabled="row.status !== 'SUBMITTED'" @click="review(row, 'reject')">驳回</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="taskDialogVisible" :title="editingTask ? '编辑分享任务' : '新增分享任务'" width="580px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="任务名称" required>
          <el-input v-model="form.title" maxlength="128" />
        </el-form-item>
        <el-form-item label="任务说明">
          <el-input v-model="form.description" type="textarea" :rows="3" maxlength="2000" />
        </el-form-item>
        <el-form-item label="奖励金额" required>
          <el-input-number v-model="form.reward" :min="0.00000001" :precision="8" :step="1" />
        </el-form-item>
        <el-form-item label="最低等级" required>
          <el-input-number v-model="form.requiredVipLevel" :min="0" :precision="0" :step="1" />
        </el-form-item>
        <el-form-item label="每日额度" required>
          <el-input-number v-model="form.dailyClaimLimit" :min="0" :precision="0" :step="1" />
          <span class="form-tip">0 表示不限制该任务每日领取总量</span>
        </el-form-item>
        <el-form-item label="凭证要求">
          <el-input v-model="form.proofRequirement" type="textarea" :rows="3" maxlength="500" />
        </el-form-item>
        <el-form-item label="状态" required>
          <el-select v-model="form.status">
            <el-option label="启用" value="ENABLED" />
            <el-option label="停用" value="DISABLED" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="taskDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveTask">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ElMessage, ElMessageBox } from 'element-plus'
import { onMounted, reactive, ref } from 'vue'
import { api, type SaveShareTaskPayload, type ShareTaskItem, type ShareTaskRecordItem, type ShareTaskRecordStatus, type ShareTaskStatus } from '../api'

const activeTab = ref('tasks')
const loading = ref(false)
const saving = ref(false)
const taskDialogVisible = ref(false)
const editingTask = ref<ShareTaskItem | null>(null)
const tasks = ref<ShareTaskItem[]>([])
const records = ref<ShareTaskRecordItem[]>([])

const form = reactive<SaveShareTaskPayload>({
  title: '',
  description: '',
  reward: 1,
  requiredVipLevel: 0,
  dailyClaimLimit: 0,
  proofRequirement: '',
  status: 'ENABLED',
})

// 统一展示分享任务奖励精度，后台配置、审核记录和钱包流水保持同一口径。
const money = (value: number) => Number(value).toFixed(8)

// 将分享任务配置状态转换成运营可读文案。
const taskStatusText = (status: ShareTaskStatus) => {
  const map = {
    ENABLED: '启用',
    DISABLED: '停用',
  }
  return map[status]
}

// 将分享任务记录状态转换成审核人员可读文案。
const recordStatusText = (status: ShareTaskRecordStatus) => {
  const map = {
    CLAIMED: '待提交',
    SUBMITTED: '待审核',
    APPROVED: '已通过',
    REJECTED: '已驳回',
  }
  return map[status]
}

// 将审核状态映射成后台标签颜色，方便快速识别待审核和终态记录。
const recordTag = (status: ShareTaskRecordStatus) => {
  const map = {
    CLAIMED: 'info',
    SUBMITTED: 'warning',
    APPROVED: 'success',
    REJECTED: 'danger',
  } as const
  return map[status]
}

// 同时加载分享任务配置和提交记录，避免审核页和配置页基于不同时间点数据操作。
const reload = async () => {
  try {
    loading.value = true
    const [nextTasks, nextRecords] = await Promise.all([
      api.adminShareTasks(),
      api.adminShareTaskRecords(),
    ])
    tasks.value = nextTasks
    records.value = nextRecords
  } finally {
    loading.value = false
  }
}

// 打开新增弹窗时重置表单，避免复用上次编辑任务的奖励或门槛。
const openCreate = () => {
  editingTask.value = null
  Object.assign(form, {
    title: '',
    description: '',
    reward: 1,
    requiredVipLevel: 0,
    dailyClaimLimit: 0,
    proofRequirement: '',
    status: 'ENABLED' as ShareTaskStatus,
  })
  taskDialogVisible.value = true
}

// 打开编辑弹窗时复制当前行数据，避免表格行被输入过程实时污染。
const openEdit = (task: ShareTaskItem) => {
  editingTask.value = task
  Object.assign(form, {
    title: task.title,
    description: task.description ?? '',
    reward: Number(task.reward),
    requiredVipLevel: task.requiredVipLevel,
    dailyClaimLimit: task.dailyClaimLimit,
    proofRequirement: task.proofRequirement ?? '',
    status: task.status,
  })
  taskDialogVisible.value = true
}

// 保存分享任务配置。配置只影响后续领取，已领取记录继续按快照奖励审核发放。
const saveTask = async () => {
  if (!form.title.trim()) {
    ElMessage.warning('请输入任务名称')
    return
  }
  if (Number(form.reward) <= 0) {
    ElMessage.warning('奖励金额必须大于 0')
    return
  }

  const payload: SaveShareTaskPayload = {
    title: form.title.trim(),
    description: (form.description ?? '').trim() || undefined,
    reward: Number(form.reward),
    requiredVipLevel: Number(form.requiredVipLevel),
    dailyClaimLimit: Number(form.dailyClaimLimit),
    proofRequirement: (form.proofRequirement ?? '').trim() || undefined,
    status: form.status,
  }

  try {
    saving.value = true
    if (editingTask.value) {
      await api.updateShareTask(editingTask.value.id, payload)
      ElMessage.success('分享任务已更新')
    } else {
      await api.createShareTask(payload)
      ElMessage.success('分享任务已创建')
    }
    taskDialogVisible.value = false
    await reload()
  } finally {
    saving.value = false
  }
}

// 启停分享任务只影响后续展示和领取，不删除历史记录，确保审核和资金流水可追溯。
const toggleStatus = async (task: ShareTaskItem) => {
  const nextStatus: ShareTaskStatus = task.status === 'ENABLED' ? 'DISABLED' : 'ENABLED'
  await api.updateShareTask(task.id, {
    title: task.title,
    description: task.description || undefined,
    reward: Number(task.reward),
    requiredVipLevel: task.requiredVipLevel,
    dailyClaimLimit: task.dailyClaimLimit,
    proofRequirement: task.proofRequirement || undefined,
    status: nextStatus,
  })
  ElMessage.success(nextStatus === 'ENABLED' ? '分享任务已启用' : '分享任务已停用')
  await reload()
}

// 审核分享任务会触发状态终态变化；通过会入账，驳回不改余额，因此必须二次确认。
const review = async (record: ShareTaskRecordItem, action: 'approve' | 'reject') => {
  const label = action === 'approve' ? '通过' : '驳回'
  const remark = await ElMessageBox.prompt(`请输入${label}备注`, `确认${label}分享任务`, {
    confirmButtonText: label,
    cancelButtonText: '取消',
    inputPlaceholder: '可选，填写审核备注',
    inputType: 'textarea',
  }).then(result => result.value).catch(() => undefined)
  if (remark === undefined) {
    return
  }

  if (action === 'approve') {
    await api.approveShareTaskRecord(record.id, { remark: remark || undefined })
    ElMessage.success('分享任务已通过，奖励已入账')
  } else {
    await api.rejectShareTaskRecord(record.id, { remark: remark || undefined })
    ElMessage.success('分享任务已驳回')
  }
  await reload()
}

// 进入分享任务管理页立即加载配置和记录，避免运营基于旧状态审核发奖。
onMounted(reload)
</script>
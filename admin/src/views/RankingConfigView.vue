<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>排行榜管理</span>
        <div>
          <el-button :loading="loading" @click="reload">刷新</el-button>
          <el-button type="primary" @click="openCreate">新增运营数据</el-button>
        </div>
      </div>
    </template>

    <el-alert
      type="info"
      show-icon
      :closable="false"
      title="真实榜单来自钱包、充值和任务记录只读聚合；运营展示数据独立维护，只参与前台混排和首页滚动名单，不会进入资金账务。"
    />

    <el-tabs v-model="activeTab" class="section-card">
      <el-tab-pane label="榜单预览" name="preview">
        <div class="ranking-preview-grid">
          <el-card v-for="group in previewGroups" :key="group.title" shadow="never" class="ranking-preview-card">
            <template #header>{{ group.title }}</template>
            <div v-if="group.items.length" class="ranking-preview-list">
              <div v-for="item in group.items" :key="`${item.source}-${item.displayName}-${item.rankNo}`" class="ranking-preview-row">
                <span>#{{ item.rankNo ?? '-' }}</span>
                <strong>{{ item.displayName }}</strong>
                <small>{{ money(item.amount) }} USDT</small>
                <el-tag size="small" :type="item.source === 'REAL' ? 'success' : 'warning'">
                  {{ item.source === 'REAL' ? '真实' : '运营' }}
                </el-tag>
              </div>
            </div>
            <el-empty v-else description="暂无数据" />
          </el-card>
        </div>
      </el-tab-pane>

      <el-tab-pane label="运营展示数据" name="entries">
        <el-table :data="entries" border v-loading="loading">
          <el-table-column label="榜单类型" width="150">
            <template #default="{ row }">
              <el-tag>{{ rankingTypeText(row.rankingType) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="displayName" label="展示名称" min-width="160" />
          <el-table-column label="展示金额" width="180">
            <template #default="{ row }">{{ money(row.amount) }} USDT</template>
          </el-table-column>
          <el-table-column prop="sortOrder" label="排序" width="90" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="220" show-overflow-tooltip />
          <el-table-column prop="updatedAt" label="更新时间" min-width="180">
            <template #default="{ row }">{{ dateTime(row.updatedAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="210" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button link :type="row.enabled ? 'warning' : 'success'" @click="toggleEntry(row)">
                {{ row.enabled ? '停用' : '启用' }}
              </el-button>
              <el-button link type="danger" @click="removeEntry(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="dialogVisible" :title="editingEntry ? '编辑运营榜单数据' : '新增运营榜单数据'" width="560px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="榜单类型" required>
          <el-select v-model="form.rankingType">
            <el-option label="综合收益榜" value="EARNING" />
            <el-option label="充值榜" value="RECHARGE" />
            <el-option label="任务收益榜" value="TASK_REWARD" />
            <el-option label="首页收益滚动" value="HOME_EARNING_FEED" />
          </el-select>
        </el-form-item>
        <el-form-item label="展示名称" required>
          <el-input v-model="form.displayName" maxlength="128" placeholder="例如 Sofia***88" />
        </el-form-item>
        <el-form-item label="展示金额" required>
          <el-input-number v-model="form.amount" :min="0" :precision="8" :step="1" />
          <span class="form-tip">只用于展示，不入账</span>
        </el-form-item>
        <el-form-item label="排序" required>
          <el-input-number v-model="form.sortOrder" :min="0" :precision="0" :step="10" />
        </el-form-item>
        <el-form-item label="状态" required>
          <el-switch v-model="form.enabled" active-text="启用" inactive-text="停用" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveEntry">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ElMessage, ElMessageBox } from 'element-plus'
import { computed, onMounted, reactive, ref } from 'vue'
import {
  api,
  type OperationRankingEntryItem,
  type RankingItem,
  type RankingOverview,
  type RankingType,
  type SaveOperationRankingEntryPayload,
} from '../api'

const activeTab = ref('preview')
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const editingEntry = ref<OperationRankingEntryItem | null>(null)
const overview = ref<RankingOverview | null>(null)
const entries = ref<OperationRankingEntryItem[]>([])

const form = reactive<SaveOperationRankingEntryPayload>({
  rankingType: 'EARNING',
  displayName: '',
  amount: 0,
  sortOrder: 0,
  enabled: true,
  remark: '',
})

// 榜单预览按前台响应分组展示，便于管理员同时核对真实聚合和运营展示混排效果。
const previewGroups = computed(() => [
  { title: '综合收益榜', items: overview.value?.earningRanking ?? [] },
  { title: '充值榜', items: overview.value?.rechargeRanking ?? [] },
  { title: '任务收益榜', items: overview.value?.taskRewardRanking ?? [] },
  { title: '首页收益滚动', items: overview.value?.homeEarningFeed ?? [] },
] as Array<{ title: string; items: RankingItem[] }>)

// 统一展示 8 位金额精度，后台展示金额和前台排行榜金额保持一致。
const money = (value: number) => Number(value).toFixed(8)

// 统一格式化后台时间，方便运营核对最近配置变更。
const dateTime = (value: string) => new Date(value).toLocaleString()

// 将排行榜类型转换成后台运营可读文案。
const rankingTypeText = (type: RankingType) => {
  const map = {
    EARNING: '综合收益榜',
    RECHARGE: '充值榜',
    TASK_REWARD: '任务收益榜',
    HOME_EARNING_FEED: '首页收益滚动',
  }
  return map[type]
}

// 同时加载榜单预览和运营展示配置，避免管理员基于旧预览调整展示数据。
const reload = async () => {
  try {
    loading.value = true
    const [nextOverview, nextEntries] = await Promise.all([
      api.rankingOverview(),
      api.adminOperationRankingEntries(),
    ])
    overview.value = nextOverview
    entries.value = nextEntries
  } finally {
    loading.value = false
  }
}

// 打开新增弹窗时重置表单，避免复用上一次编辑的金额或榜单类型。
const openCreate = () => {
  editingEntry.value = null
  Object.assign(form, {
    rankingType: 'EARNING' as RankingType,
    displayName: '',
    amount: 0,
    sortOrder: 0,
    enabled: true,
    remark: '',
  })
  dialogVisible.value = true
}

// 打开编辑弹窗时复制当前行数据，避免输入过程直接污染表格展示快照。
const openEdit = (entry: OperationRankingEntryItem) => {
  editingEntry.value = entry
  Object.assign(form, {
    rankingType: entry.rankingType,
    displayName: entry.displayName,
    amount: Number(entry.amount),
    sortOrder: entry.sortOrder,
    enabled: entry.enabled,
    remark: entry.remark ?? '',
  })
  dialogVisible.value = true
}

// 保存运营展示数据。该数据只写展示表，后端不会产生钱包流水或真实报表变动。
const saveEntry = async () => {
  if (!form.displayName.trim()) {
    ElMessage.warning('请输入展示名称')
    return
  }
  if (Number(form.amount) < 0) {
    ElMessage.warning('展示金额不能为负数')
    return
  }

  const payload: SaveOperationRankingEntryPayload = {
    rankingType: form.rankingType,
    displayName: form.displayName.trim(),
    amount: Number(form.amount),
    sortOrder: Number(form.sortOrder),
    enabled: form.enabled,
    remark: (form.remark ?? '').trim() || undefined,
  }

  try {
    saving.value = true
    if (editingEntry.value) {
      await api.updateOperationRankingEntry(editingEntry.value.id, payload)
      ElMessage.success('运营榜单数据已更新')
    } else {
      await api.createOperationRankingEntry(payload)
      ElMessage.success('运营榜单数据已创建')
    }
    dialogVisible.value = false
    await reload()
  } finally {
    saving.value = false
  }
}

// 启停运营展示数据只影响前台展示，不删除历史配置，也不触碰真实资金统计。
const toggleEntry = async (entry: OperationRankingEntryItem) => {
  await api.updateOperationRankingEntry(entry.id, {
    rankingType: entry.rankingType,
    displayName: entry.displayName,
    amount: Number(entry.amount),
    sortOrder: entry.sortOrder,
    enabled: !entry.enabled,
    remark: entry.remark,
  })
  ElMessage.success(entry.enabled ? '运营数据已停用' : '运营数据已启用')
  await reload()
}

// 删除前提示管理员，删除只影响展示表，但仍会改变前台榜单氛围。
const removeEntry = async (entry: OperationRankingEntryItem) => {
  await ElMessageBox.confirm(`确认删除 ${entry.displayName} 的运营展示数据？`, '删除确认', {
    type: 'warning',
  })
  await api.deleteOperationRankingEntry(entry.id)
  ElMessage.success('运营榜单数据已删除')
  await reload()
}

// 进入排行榜管理页立即读取榜单预览和运营配置，保证页面展示与后台当前配置一致。
onMounted(reload)
</script>
<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>消息通知</span>
        <div>
          <el-button :loading="loading" @click="reload">刷新</el-button>
          <el-button type="primary" @click="openPopupCreate">新增弹窗</el-button>
          <el-button type="success" @click="openMessageDialog">发送站内信</el-button>
        </div>
      </div>
    </template>

    <el-alert
      type="info"
      show-icon
      :closable="false"
      title="站内信和公告弹窗只保存通知状态；后台提醒实时统计待审充值/提现订单，不创建重复提醒数据，也不触碰钱包流水。"
    />

    <div class="notification-metric-grid section-card">
      <el-card shadow="never" class="metric-card">
        <span>待审充值</span>
        <strong>{{ overview?.pendingRechargeOrders ?? 0 }}</strong>
        <small>来自充值订单 PENDING 状态</small>
      </el-card>
      <el-card shadow="never" class="metric-card">
        <span>待审提现</span>
        <strong>{{ overview?.pendingWithdrawOrders ?? 0 }}</strong>
        <small>来自提现订单 PENDING 状态</small>
      </el-card>
      <el-card shadow="never" class="metric-card">
        <span>全部待处理</span>
        <strong>{{ overview?.totalPendingOrders ?? 0 }}</strong>
        <small>实时聚合，不落提醒表</small>
      </el-card>
    </div>

    <el-tabs v-model="activeTab" class="section-card">
      <el-tab-pane label="公告弹窗" name="popups">
        <el-table :data="popups" border v-loading="loading">
          <el-table-column prop="title" label="标题" min-width="180" />
          <el-table-column prop="content" label="内容" min-width="260" show-overflow-tooltip />
          <el-table-column prop="sortOrder" label="排序" width="90" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="有效期" min-width="260">
            <template #default="{ row }">
              {{ dateTime(row.startAt) }} 至 {{ dateTime(row.endAt) }}
            </template>
          </el-table-column>
          <el-table-column prop="updatedAt" label="更新时间" min-width="180">
            <template #default="{ row }">{{ dateTime(row.updatedAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openPopupEdit(row)">编辑</el-button>
              <el-button link :type="row.enabled ? 'warning' : 'success'" @click="togglePopup(row)">
                {{ row.enabled ? '停用' : '启用' }}
              </el-button>
              <el-button link type="danger" @click="removePopup(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="站内信" name="messages">
        <el-table :data="messages" border v-loading="loading">
          <el-table-column label="目标" width="160">
            <template #default="{ row }">
              <el-tag>{{ targetText(row) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="title" label="标题" min-width="180" />
          <el-table-column prop="content" label="内容" min-width="260" show-overflow-tooltip />
          <el-table-column label="收件人" width="160">
            <template #default="{ row }">{{ row.recipientAccount || '-' }}</template>
          </el-table-column>
          <el-table-column label="发送管理员" width="160">
            <template #default="{ row }">{{ row.createdByAccount || `#${row.createdBy}` }}</template>
          </el-table-column>
          <el-table-column prop="createdAt" label="发送时间" min-width="180">
            <template #default="{ row }">{{ dateTime(row.createdAt) }}</template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="popupDialogVisible" :title="editingPopup ? '编辑公告弹窗' : '新增公告弹窗'" width="620px">
      <el-form :model="popupForm" label-width="100px">
        <el-form-item label="标题" required>
          <el-input v-model="popupForm.title" maxlength="128" />
        </el-form-item>
        <el-form-item label="内容" required>
          <el-input v-model="popupForm.content" type="textarea" :rows="5" maxlength="4000" show-word-limit />
        </el-form-item>
        <el-form-item label="排序" required>
          <el-input-number v-model="popupForm.sortOrder" :min="0" :precision="0" :step="10" />
        </el-form-item>
        <el-form-item label="状态" required>
          <el-switch v-model="popupForm.enabled" active-text="启用" inactive-text="停用" />
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker v-model="popupForm.startAt" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss[Z]" placeholder="不填表示立即生效" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker v-model="popupForm.endAt" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss[Z]" placeholder="不填表示长期有效" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="popupDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="savePopup">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="messageDialogVisible" title="发送站内信" width="620px">
      <el-form :model="messageForm" label-width="100px">
        <el-form-item label="发送范围" required>
          <el-select v-model="messageForm.targetType">
            <el-option label="全体用户" value="ALL" />
            <el-option label="指定会员" value="USER" />
            <el-option label="VIP 等级及以上" value="VIP" />
            <el-option label="指定角色" value="ROLE" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="messageForm.targetType === 'USER'" label="会员 ID" required>
          <el-input-number v-model="messageForm.recipientUserId" :min="1" :precision="0" />
        </el-form-item>
        <el-form-item v-if="messageForm.targetType === 'VIP'" label="VIP 等级" required>
          <el-input-number v-model="messageForm.targetVipLevel" :min="0" :precision="0" />
        </el-form-item>
        <el-form-item v-if="messageForm.targetType === 'ROLE'" label="目标角色" required>
          <el-select v-model="messageForm.targetRole">
            <el-option label="会员" value="MEMBER" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题" required>
          <el-input v-model="messageForm.title" maxlength="128" />
        </el-form-item>
        <el-form-item label="内容" required>
          <el-input v-model="messageForm.content" type="textarea" :rows="6" maxlength="4000" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="messageDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="sendMessage">发送</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ElMessage, ElMessageBox } from 'element-plus'
import { onMounted, reactive, ref } from 'vue'
import {
  api,
  type AdminNotificationOverview,
  type NotificationPopupItem,
  type SaveNotificationPopupPayload,
  type SendStationMessagePayload,
  type StationMessageItem,
  type StationMessageTargetType,
} from '../api'

const activeTab = ref('popups')
const loading = ref(false)
const saving = ref(false)
const popupDialogVisible = ref(false)
const messageDialogVisible = ref(false)
const editingPopup = ref<NotificationPopupItem | null>(null)
const overview = ref<AdminNotificationOverview | null>(null)
const popups = ref<NotificationPopupItem[]>([])
const messages = ref<StationMessageItem[]>([])

const popupForm = reactive<SaveNotificationPopupPayload>({
  title: '',
  content: '',
  sortOrder: 0,
  enabled: true,
  startAt: undefined,
  endAt: undefined,
})

const messageForm = reactive<SendStationMessagePayload>({
  targetType: 'ALL',
  recipientUserId: undefined,
  targetVipLevel: undefined,
  targetRole: undefined,
  title: '',
  content: '',
})

// 后台时间统一格式化；空时间代表立即生效或长期有效，避免运营误以为配置缺失。
const dateTime = (value?: string) => (value ? new Date(value).toLocaleString() : '不限')

// 将站内信目标范围转换成后台可读文案，便于管理员核对实际投递边界。
const targetText = (message: StationMessageItem) => {
  if (message.targetType === 'ALL') {
    return '全体用户'
  }
  if (message.targetType === 'USER') {
    return `会员 #${message.recipientUserId ?? '-'}`
  }
  if (message.targetType === 'VIP') {
    return `VIP${message.targetVipLevel ?? 0}+`
  }
  return message.targetRole === 'ADMIN' ? '管理员' : '会员'
}

// 同时刷新提醒、弹窗和站内信，保证通知管理页看到同一时刻的运营状态。
const reload = async () => {
  try {
    loading.value = true
    const [nextOverview, nextPopups, nextMessages] = await Promise.all([
      api.adminNotificationOverview(),
      api.adminNotificationPopups(),
      api.adminStationMessages(),
    ])
    overview.value = nextOverview
    popups.value = nextPopups
    messages.value = nextMessages
  } finally {
    loading.value = false
  }
}

// 打开新增弹窗时重置表单，避免复用上一次编辑的启停或时间窗口。
const openPopupCreate = () => {
  editingPopup.value = null
  Object.assign(popupForm, {
    title: '',
    content: '',
    sortOrder: 0,
    enabled: true,
    startAt: undefined,
    endAt: undefined,
  })
  popupDialogVisible.value = true
}

// 打开编辑弹窗时复制当前配置快照，输入过程不直接污染列表展示。
const openPopupEdit = (popup: NotificationPopupItem) => {
  editingPopup.value = popup
  Object.assign(popupForm, {
    title: popup.title,
    content: popup.content,
    sortOrder: popup.sortOrder,
    enabled: popup.enabled,
    startAt: popup.startAt,
    endAt: popup.endAt,
  })
  popupDialogVisible.value = true
}

// 保存弹窗配置。弹窗只影响前台展示，不会创建站内信或任何用户业务状态。
const savePopup = async () => {
  if (!popupForm.title.trim() || !popupForm.content.trim()) {
    ElMessage.warning('请填写弹窗标题和内容')
    return
  }
  const payload: SaveNotificationPopupPayload = {
    title: popupForm.title.trim(),
    content: popupForm.content.trim(),
    sortOrder: Number(popupForm.sortOrder),
    enabled: popupForm.enabled,
    startAt: popupForm.startAt || undefined,
    endAt: popupForm.endAt || undefined,
  }
  try {
    saving.value = true
    if (editingPopup.value) {
      await api.updateNotificationPopup(editingPopup.value.id, payload)
      ElMessage.success('弹窗已更新')
    } else {
      await api.createNotificationPopup(payload)
      ElMessage.success('弹窗已创建')
    }
    popupDialogVisible.value = false
    await reload()
  } finally {
    saving.value = false
  }
}

// 启停弹窗只改变前台可见性，不删除配置，方便运营恢复历史公告。
const togglePopup = async (popup: NotificationPopupItem) => {
  await api.updateNotificationPopup(popup.id, {
    title: popup.title,
    content: popup.content,
    sortOrder: popup.sortOrder,
    enabled: !popup.enabled,
    startAt: popup.startAt,
    endAt: popup.endAt,
  })
  ElMessage.success(popup.enabled ? '弹窗已停用' : '弹窗已启用')
  await reload()
}

// 删除弹窗前要求确认；删除只影响公告展示配置，不影响站内信和业务数据。
const removePopup = async (popup: NotificationPopupItem) => {
  await ElMessageBox.confirm(`确认删除公告弹窗「${popup.title}」？`, '删除确认', { type: 'warning' })
  await api.deleteNotificationPopup(popup.id)
  ElMessage.success('弹窗已删除')
  await reload()
}

// 打开发送站内信弹窗时重置目标范围和正文，避免误用上一条定向条件。
const openMessageDialog = () => {
  Object.assign(messageForm, {
    targetType: 'ALL' as StationMessageTargetType,
    recipientUserId: undefined,
    targetVipLevel: undefined,
    targetRole: undefined,
    title: '',
    content: '',
  })
  messageDialogVisible.value = true
}

// 发送站内信只写通知记录；具体可见范围由后端按当前用户、VIP 和角色统一判断。
const sendMessage = async () => {
  if (!messageForm.title.trim() || !messageForm.content.trim()) {
    ElMessage.warning('请填写站内信标题和内容')
    return
  }
  if (messageForm.targetType === 'USER' && !messageForm.recipientUserId) {
    ElMessage.warning('请填写会员 ID')
    return
  }
  if (messageForm.targetType === 'VIP' && messageForm.targetVipLevel === undefined) {
    ElMessage.warning('请填写 VIP 等级')
    return
  }
  if (messageForm.targetType === 'ROLE' && !messageForm.targetRole) {
    ElMessage.warning('请选择目标角色')
    return
  }

  try {
    saving.value = true
    await api.sendStationMessage({
      targetType: messageForm.targetType,
      recipientUserId: messageForm.targetType === 'USER' ? messageForm.recipientUserId : undefined,
      targetVipLevel: messageForm.targetType === 'VIP' ? Number(messageForm.targetVipLevel) : undefined,
      targetRole: messageForm.targetType === 'ROLE' ? messageForm.targetRole : undefined,
      title: messageForm.title.trim(),
      content: messageForm.content.trim(),
    })
    ElMessage.success('站内信已发送')
    messageDialogVisible.value = false
    activeTab.value = 'messages'
    await reload()
  } finally {
    saving.value = false
  }
}

// 进入通知管理页立即加载配置和提醒，控制台之外也能查看待审订单提醒。
onMounted(reload)
</script>
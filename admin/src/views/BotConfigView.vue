<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>机器人配置</span>
        <div>
          <el-button :loading="loading" @click="loadAll">刷新</el-button>
          <el-button type="primary" @click="openBotCreate">新增机器人</el-button>
          <el-button type="success" @click="openReplyCreate">新增自动回复</el-button>
        </div>
      </div>
    </template>

    <el-alert
      type="info"
      show-icon
      :closable="false"
      title="当前模块只维护机器人资料和自动回复规则，不直接调用外部 Telegram Bot API。Token 只展示脱敏值。"
    />

    <el-tabs v-model="activeTab" class="section-card">
      <el-tab-pane label="机器人列表" name="bots">
        <el-table :data="bots" border v-loading="loading">
          <el-table-column prop="name" label="名称" min-width="150" />
          <el-table-column prop="username" label="用户名" min-width="150" show-overflow-tooltip />
          <el-table-column label="Token" min-width="160">
            <template #default="{ row }">
              <el-tag :type="row.tokenConfigured ? 'success' : 'info'">{{ row.tokenMasked || '未配置' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="webhookUrl" label="Webhook" min-width="220" show-overflow-tooltip />
          <el-table-column prop="description" label="简介" min-width="220" show-overflow-tooltip />
          <el-table-column prop="remark" label="备注" min-width="180" show-overflow-tooltip />
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建时间" min-width="180" />
          <el-table-column label="操作" width="220" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openBotEdit(row)">编辑</el-button>
              <el-button link :type="row.enabled ? 'warning' : 'success'" @click="toggleBot(row)">
                {{ row.enabled ? '停用' : '启用' }}
              </el-button>
              <el-button link type="danger" @click="deleteBot(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="自动回复" name="replies">
        <el-table :data="replies" border v-loading="loading">
          <el-table-column prop="keyword" label="关键词" min-width="160" />
          <el-table-column prop="botName" label="机器人" min-width="150" />
          <el-table-column prop="imageUrl" label="图片地址" min-width="220" show-overflow-tooltip />
          <el-table-column prop="replyContent" label="回复内容" min-width="260" show-overflow-tooltip />
          <el-table-column prop="sortOrder" label="排序" width="100" />
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建时间" min-width="180" />
          <el-table-column label="操作" width="220" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openReplyEdit(row)">编辑</el-button>
              <el-button link :type="row.enabled ? 'warning' : 'success'" @click="toggleReply(row)">
                {{ row.enabled ? '停用' : '启用' }}
              </el-button>
              <el-button link type="danger" @click="deleteReply(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="botDialogVisible" :title="editingBot ? '编辑机器人' : '新增机器人'" width="680px">
      <el-form :model="botForm" label-width="110px">
        <el-form-item label="名称" required>
          <el-input v-model="botForm.name" maxlength="128" />
        </el-form-item>
        <el-form-item label="用户名">
          <el-input v-model="botForm.username" maxlength="128" placeholder="例如 @task_bot" />
        </el-form-item>
        <el-form-item :label="editingBot ? '替换 Token' : 'Token'" :required="!editingBot">
          <el-input v-model="botForm.token" maxlength="512" show-password placeholder="编辑时留空表示保留原 Token" />
        </el-form-item>
        <el-form-item label="Webhook">
          <el-input v-model="botForm.webhookUrl" maxlength="512" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="botForm.description" type="textarea" :rows="4" maxlength="2000" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="botForm.remark" maxlength="500" />
        </el-form-item>
        <el-form-item label="状态" required>
          <el-switch v-model="botForm.enabled" active-text="启用" inactive-text="停用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="botDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveBot">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="replyDialogVisible" :title="editingReply ? '编辑自动回复' : '新增自动回复'" width="680px">
      <el-form :model="replyForm" label-width="110px">
        <el-form-item label="关键词" required>
          <el-input v-model="replyForm.keyword" maxlength="128" />
        </el-form-item>
        <el-form-item label="机器人">
          <el-select v-model="replyForm.botId" placeholder="全部机器人" clearable filterable>
            <el-option v-for="bot in bots" :key="bot.id" :label="bot.name" :value="bot.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="图片地址">
          <el-input v-model="replyForm.imageUrl" maxlength="512" />
        </el-form-item>
        <el-form-item label="回复内容">
          <el-input v-model="replyForm.replyContent" type="textarea" :rows="5" maxlength="4000" />
        </el-form-item>
        <el-form-item label="排序" required>
          <el-input-number v-model="replyForm.sortOrder" :min="0" :precision="0" :step="10" />
        </el-form-item>
        <el-form-item label="状态" required>
          <el-switch v-model="replyForm.enabled" active-text="启用" inactive-text="停用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="replyDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveReply">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ElMessage, ElMessageBox } from 'element-plus'
import { onMounted, reactive, ref } from 'vue'
import { api, type BotAutoReply, type BotConfig, type SaveBotAutoReplyPayload, type SaveBotConfigPayload } from '../api'

const activeTab = ref('bots')
const loading = ref(false)
const saving = ref(false)
const bots = ref<BotConfig[]>([])
const replies = ref<BotAutoReply[]>([])
const botDialogVisible = ref(false)
const replyDialogVisible = ref(false)
const editingBot = ref<BotConfig | null>(null)
const editingReply = ref<BotAutoReply | null>(null)

const botForm = reactive<SaveBotConfigPayload>({
  name: '',
  username: '',
  token: '',
  webhookUrl: '',
  description: '',
  remark: '',
  enabled: true,
})

const replyForm = reactive<SaveBotAutoReplyPayload>({
  botId: undefined,
  keyword: '',
  imageUrl: '',
  replyContent: '',
  sortOrder: 0,
  enabled: true,
})

const optionalText = (value?: string) => value?.trim() || undefined

const loadAll = async () => {
  try {
    loading.value = true
    const [botRows, replyRows] = await Promise.all([
      api.adminBotConfigs(),
      api.adminBotAutoReplies(),
    ])
    bots.value = botRows
    replies.value = replyRows
  } finally {
    loading.value = false
  }
}

const openBotCreate = () => {
  editingBot.value = null
  Object.assign(botForm, {
    name: '',
    username: '',
    token: '',
    webhookUrl: '',
    description: '',
    remark: '',
    enabled: true,
  })
  botDialogVisible.value = true
}

const openBotEdit = (bot: BotConfig) => {
  editingBot.value = bot
  Object.assign(botForm, {
    name: bot.name,
    username: bot.username ?? '',
    token: '',
    webhookUrl: bot.webhookUrl ?? '',
    description: bot.description ?? '',
    remark: bot.remark ?? '',
    enabled: bot.enabled,
  })
  botDialogVisible.value = true
}

const buildBotPayload = (): SaveBotConfigPayload | null => {
  if (!botForm.name.trim()) {
    ElMessage.warning('请输入机器人名称')
    return null
  }
  if (!editingBot.value && !botForm.token?.trim()) {
    ElMessage.warning('新增机器人必须填写 Token')
    return null
  }
  return {
    name: botForm.name.trim(),
    username: optionalText(botForm.username),
    token: optionalText(botForm.token),
    webhookUrl: optionalText(botForm.webhookUrl),
    description: optionalText(botForm.description),
    remark: optionalText(botForm.remark),
    enabled: botForm.enabled,
  }
}

const saveBot = async () => {
  const payload = buildBotPayload()
  if (!payload) {
    return
  }
  try {
    saving.value = true
    if (editingBot.value) {
      await api.updateBotConfig(editingBot.value.id, payload)
      ElMessage.success('机器人已更新')
    } else {
      await api.createBotConfig(payload)
      ElMessage.success('机器人已创建')
    }
    botDialogVisible.value = false
    await loadAll()
  } finally {
    saving.value = false
  }
}

const toggleBot = async (bot: BotConfig) => {
  await api.updateBotConfig(bot.id, {
    name: bot.name,
    username: bot.username,
    webhookUrl: bot.webhookUrl,
    description: bot.description,
    remark: bot.remark,
    enabled: !bot.enabled,
  })
  ElMessage.success(bot.enabled ? '机器人已停用' : '机器人已启用')
  await loadAll()
}

const deleteBot = async (bot: BotConfig) => {
  await ElMessageBox.confirm(`确认删除机器人 ${bot.name}？关联自动回复规则会一并删除。`, '删除确认', {
    confirmButtonText: '删除',
    cancelButtonText: '取消',
    type: 'warning',
  })
  await api.deleteBotConfig(bot.id)
  ElMessage.success('机器人已删除')
  await loadAll()
}

const openReplyCreate = () => {
  editingReply.value = null
  const maxSort = replies.value.reduce((max, reply) => Math.max(max, reply.sortOrder), 0)
  Object.assign(replyForm, {
    botId: undefined,
    keyword: '',
    imageUrl: '',
    replyContent: '',
    sortOrder: maxSort + 10,
    enabled: true,
  })
  activeTab.value = 'replies'
  replyDialogVisible.value = true
}

const openReplyEdit = (reply: BotAutoReply) => {
  editingReply.value = reply
  Object.assign(replyForm, {
    botId: reply.botId,
    keyword: reply.keyword,
    imageUrl: reply.imageUrl ?? '',
    replyContent: reply.replyContent ?? '',
    sortOrder: reply.sortOrder,
    enabled: reply.enabled,
  })
  replyDialogVisible.value = true
}

const buildReplyPayload = (): SaveBotAutoReplyPayload | null => {
  if (!replyForm.keyword.trim()) {
    ElMessage.warning('请输入关键词')
    return null
  }
  if (!replyForm.replyContent?.trim() && !replyForm.imageUrl?.trim()) {
    ElMessage.warning('回复内容和图片地址至少填写一项')
    return null
  }
  return {
    botId: replyForm.botId,
    keyword: replyForm.keyword.trim(),
    imageUrl: optionalText(replyForm.imageUrl),
    replyContent: optionalText(replyForm.replyContent),
    sortOrder: Number(replyForm.sortOrder),
    enabled: replyForm.enabled,
  }
}

const saveReply = async () => {
  const payload = buildReplyPayload()
  if (!payload) {
    return
  }
  try {
    saving.value = true
    if (editingReply.value) {
      await api.updateBotAutoReply(editingReply.value.id, payload)
      ElMessage.success('自动回复已更新')
    } else {
      await api.createBotAutoReply(payload)
      ElMessage.success('自动回复已创建')
    }
    replyDialogVisible.value = false
    await loadAll()
  } finally {
    saving.value = false
  }
}

const toggleReply = async (reply: BotAutoReply) => {
  await api.updateBotAutoReply(reply.id, {
    botId: reply.botId,
    keyword: reply.keyword,
    imageUrl: reply.imageUrl,
    replyContent: reply.replyContent,
    sortOrder: reply.sortOrder,
    enabled: !reply.enabled,
  })
  ElMessage.success(reply.enabled ? '自动回复已停用' : '自动回复已启用')
  await loadAll()
}

const deleteReply = async (reply: BotAutoReply) => {
  await ElMessageBox.confirm(`确认删除关键词 ${reply.keyword}？`, '删除确认', {
    confirmButtonText: '删除',
    cancelButtonText: '取消',
    type: 'warning',
  })
  await api.deleteBotAutoReply(reply.id)
  ElMessage.success('自动回复已删除')
  await loadAll()
}

onMounted(loadAll)
</script>
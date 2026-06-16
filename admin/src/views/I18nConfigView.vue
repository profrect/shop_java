<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>多语言管理</span>
        <div>
          <el-button :loading="loading" @click="loadAll">刷新</el-button>
          <el-button type="primary" @click="openLanguageCreate">新增语言</el-button>
          <el-button type="success" @click="openMessageCreate">新增文案</el-button>
        </div>
      </div>
    </template>

    <el-alert
      type="info"
      show-icon
      :closable="false"
      title="多语言只维护前台固定文案和内容语言配置，不触碰钱包、奖励、审核或真实财务统计；默认语言用于前台缺失内容和缺失文案时回落。"
    />

    <el-tabs v-model="activeTab" class="section-card">
      <el-tab-pane label="语言配置" name="languages">
        <el-table :data="languages" border v-loading="loading">
          <el-table-column prop="code" label="语言编码" width="130" />
          <el-table-column prop="name" label="英文名称" min-width="160" />
          <el-table-column prop="nativeName" label="本地名称" min-width="160" />
          <el-table-column prop="sortOrder" label="排序" width="90" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="默认" width="100">
            <template #default="{ row }">
              <el-tag :type="row.defaultLanguage ? 'warning' : 'info'">{{ row.defaultLanguage ? '默认' : '否' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="updatedAt" label="更新时间" min-width="180" />
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openLanguageEdit(row)">编辑</el-button>
              <el-button link :type="row.enabled ? 'warning' : 'success'" @click="toggleLanguage(row)">
                {{ row.enabled ? '停用' : '启用' }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="文案资源" name="messages">
        <div class="card-header section-toolbar">
          <span>固定入口文案按 languageCode + messageKey 唯一维护，前台加载资源包时合并默认语言兜底。</span>
          <el-select v-model="messageLanguageFilter" placeholder="全部语言" clearable filterable>
            <el-option label="全部语言" value="" />
            <el-option v-for="language in languages" :key="language.code" :label="languageLabel(language.code)" :value="language.code" />
          </el-select>
        </div>
        <el-table :data="filteredMessages" border v-loading="loading">
          <el-table-column label="语言" width="150">
            <template #default="{ row }">{{ languageLabel(row.languageCode) }}</template>
          </el-table-column>
          <el-table-column prop="messageKey" label="文案键" min-width="220" />
          <el-table-column prop="messageValue" label="文案值" min-width="300" show-overflow-tooltip />
          <el-table-column prop="description" label="说明" min-width="220" show-overflow-tooltip />
          <el-table-column prop="updatedAt" label="更新时间" min-width="180" />
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openMessageEdit(row)">编辑</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="languageDialogVisible" :title="editingLanguage ? '编辑语言' : '新增语言'" width="560px">
      <el-form :model="languageForm" label-width="100px">
        <el-form-item label="语言编码" required>
          <el-input v-model="languageForm.code" maxlength="16" placeholder="例如 en-US" />
        </el-form-item>
        <el-form-item label="英文名称" required>
          <el-input v-model="languageForm.name" maxlength="64" />
        </el-form-item>
        <el-form-item label="本地名称" required>
          <el-input v-model="languageForm.nativeName" maxlength="64" />
        </el-form-item>
        <el-form-item label="排序" required>
          <el-input-number v-model="languageForm.sortOrder" :min="0" :precision="0" :step="10" />
        </el-form-item>
        <el-form-item label="启用" required>
          <el-switch v-model="languageForm.enabled" active-text="启用" inactive-text="停用" />
        </el-form-item>
        <el-form-item label="默认语言" required>
          <el-switch v-model="languageForm.defaultLanguage" active-text="是" inactive-text="否" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="languageDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveLanguage">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="messageDialogVisible" :title="editingMessage ? '编辑文案' : '新增文案'" width="680px">
      <el-form :model="messageForm" label-width="100px">
        <el-form-item label="语言" required>
          <el-select v-model="messageForm.languageCode" filterable>
            <el-option v-for="language in languages" :key="language.code" :label="languageLabel(language.code)" :value="language.code" />
          </el-select>
        </el-form-item>
        <el-form-item label="文案键" required>
          <el-input v-model="messageForm.messageKey" maxlength="128" placeholder="例如 home.enterTasks" />
        </el-form-item>
        <el-form-item label="文案值" required>
          <el-input v-model="messageForm.messageValue" type="textarea" :rows="5" maxlength="10000" show-word-limit />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="messageForm.description" maxlength="255" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="messageDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveMessage">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { computed, onMounted, reactive, ref } from 'vue'
import {
  api,
  type I18nLanguage,
  type I18nMessage,
  type SaveI18nLanguagePayload,
  type SaveI18nMessagePayload,
} from '../api'

const activeTab = ref('languages')
const loading = ref(false)
const saving = ref(false)
const languages = ref<I18nLanguage[]>([])
const messages = ref<I18nMessage[]>([])
const messageLanguageFilter = ref('')
const languageDialogVisible = ref(false)
const messageDialogVisible = ref(false)
const editingLanguage = ref<I18nLanguage | null>(null)
const editingMessage = ref<I18nMessage | null>(null)

const languageForm = reactive<SaveI18nLanguagePayload>({
  code: '',
  name: '',
  nativeName: '',
  enabled: true,
  defaultLanguage: false,
  sortOrder: 0,
})

const messageForm = reactive<SaveI18nMessagePayload>({
  languageCode: 'zh-CN',
  messageKey: '',
  messageValue: '',
  description: '',
})

const filteredMessages = computed(() => {
  if (!messageLanguageFilter.value) {
    return messages.value
  }
  return messages.value.filter((message) => message.languageCode === messageLanguageFilter.value)
})

// 语言标签同时展示本地名称和编码，避免运营维护文案时选错语言。
const languageLabel = (code?: string) => {
  if (!code) {
    return '未设置'
  }
  const language = languages.value.find((item) => item.code === code)
  return language ? `${language.nativeName}（${language.code}）` : code
}

// 新增文案默认使用当前筛选语言，没有筛选时使用默认语言，降低批量维护同语言文案的操作成本。
const defaultMessageLanguage = () => messageLanguageFilter.value || languages.value.find((language) => language.defaultLanguage)?.code || languages.value[0]?.code || 'zh-CN'

// 读取语言和文案配置，后台需要同时看到停用语言和全部文案，以便恢复和修正配置。
const loadAll = async () => {
  try {
    loading.value = true
    const [languageRows, messageRows] = await Promise.all([
      api.adminI18nLanguages(),
      api.adminI18nMessages(),
    ])
    languages.value = languageRows
    messages.value = messageRows
  } finally {
    loading.value = false
  }
}

// 打开新增语言弹窗时预填排序，保证语言切换器展示顺序稳定可控。
const openLanguageCreate = () => {
  const maxSort = languages.value.reduce((max, language) => Math.max(max, language.sortOrder), 0)
  editingLanguage.value = null
  Object.assign(languageForm, {
    code: '',
    name: '',
    nativeName: '',
    enabled: true,
    defaultLanguage: false,
    sortOrder: maxSort + 10,
  })
  languageDialogVisible.value = true
}

// 打开语言编辑弹窗时复制当前行，避免输入过程直接污染列表展示。
const openLanguageEdit = (language: I18nLanguage) => {
  editingLanguage.value = language
  Object.assign(languageForm, {
    code: language.code,
    name: language.name,
    nativeName: language.nativeName,
    enabled: language.enabled,
    defaultLanguage: language.defaultLanguage,
    sortOrder: language.sortOrder,
  })
  languageDialogVisible.value = true
}

// 构建语言保存请求，默认语言可以停用但仍会被后端兜底校正，前端只做基础格式提醒。
const buildLanguagePayload = (): SaveI18nLanguagePayload | null => {
  if (!languageForm.code.trim() || !languageForm.name.trim() || !languageForm.nativeName.trim()) {
    ElMessage.warning('请输入语言编码、英文名称和本地名称')
    return null
  }
  return {
    code: languageForm.code.trim(),
    name: languageForm.name.trim(),
    nativeName: languageForm.nativeName.trim(),
    enabled: languageForm.enabled,
    defaultLanguage: languageForm.defaultLanguage,
    sortOrder: Number(languageForm.sortOrder),
  }
}

// 保存语言配置。默认语言切换会影响前台内容和文案回落，后端会保证默认语言唯一。
const saveLanguage = async () => {
  const payload = buildLanguagePayload()
  if (!payload) {
    return
  }
  try {
    saving.value = true
    if (editingLanguage.value) {
      await api.updateI18nLanguage(editingLanguage.value.id, payload)
      ElMessage.success('语言已更新')
    } else {
      await api.createI18nLanguage(payload)
      ElMessage.success('语言已创建')
    }
    languageDialogVisible.value = false
    await loadAll()
  } finally {
    saving.value = false
  }
}

// 启停语言只影响前台是否可切换，不删除语言和文案资源，便于后续恢复。
const toggleLanguage = async (language: I18nLanguage) => {
  await api.updateI18nLanguage(language.id, {
    code: language.code,
    name: language.name,
    nativeName: language.nativeName,
    enabled: !language.enabled,
    defaultLanguage: language.defaultLanguage,
    sortOrder: language.sortOrder,
  })
  ElMessage.success(language.enabled ? '语言已停用' : '语言已启用')
  await loadAll()
}

// 打开新增文案弹窗时默认使用当前语言筛选，便于连续维护同一语言下的多个文案键。
const openMessageCreate = () => {
  editingMessage.value = null
  Object.assign(messageForm, {
    languageCode: defaultMessageLanguage(),
    messageKey: '',
    messageValue: '',
    description: '',
  })
  messageDialogVisible.value = true
}

// 打开编辑文案弹窗时复制当前文案，保存前不会污染表格原始数据。
const openMessageEdit = (message: I18nMessage) => {
  editingMessage.value = message
  Object.assign(messageForm, {
    languageCode: message.languageCode,
    messageKey: message.messageKey,
    messageValue: message.messageValue,
    description: message.description ?? '',
  })
  messageDialogVisible.value = true
}

// 构建文案保存请求。文案键保持稳定，文案值按语言分别维护。
const buildMessagePayload = (): SaveI18nMessagePayload | null => {
  if (!messageForm.languageCode || !messageForm.messageKey.trim() || !messageForm.messageValue.trim()) {
    ElMessage.warning('请选择语言并填写文案键和值')
    return null
  }
  return {
    languageCode: messageForm.languageCode,
    messageKey: messageForm.messageKey.trim(),
    messageValue: messageForm.messageValue.trim(),
    description: messageForm.description?.trim() || undefined,
  }
}

// 保存文案资源。新增时相同 languageCode + messageKey 会由后端按唯一键覆盖，避免重复文案分叉。
const saveMessage = async () => {
  const payload = buildMessagePayload()
  if (!payload) {
    return
  }
  try {
    saving.value = true
    if (editingMessage.value) {
      await api.updateI18nMessage(editingMessage.value.id, payload)
      ElMessage.success('文案已更新')
    } else {
      await api.createI18nMessage(payload)
      ElMessage.success('文案已保存')
    }
    messageDialogVisible.value = false
    await loadAll()
  } finally {
    saving.value = false
  }
}

// 进入页面立即读取配置，避免运营基于旧语言或旧文案进行维护。
onMounted(loadAll)
</script>
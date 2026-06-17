<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>内容管理</span>
        <el-button :loading="loading" @click="loadAll">刷新</el-button>
      </div>
    </template>

    <el-alert
      type="info"
      show-icon
      :closable="false"
      title="内容配置会直接影响前台首页、公告通知和帮助协议入口；停用后前台立即不再展示。"
    />

        <div class="content-filter section-toolbar">
          <span>内容语言会影响前台首页轮播、公告和文章展示；未配置目标语言内容时前台会回落默认语言。</span>
          <el-select v-model="selectedLanguage" placeholder="全部语言" clearable filterable @change="loadAll">
            <el-option label="全部语言" value="" />
            <el-option v-for="language in languages" :key="language.code" :label="languageLabel(language.code)" :value="language.code" />
          </el-select>
        </div>

    <el-tabs v-model="activeTab" class="section-card">
      <el-tab-pane label="轮播设置" name="banners">
        <div class="card-header section-toolbar">
          <span>首页主推入口</span>
          <el-button type="primary" @click="openBannerCreate">新增轮播</el-button>
        </div>
        <el-table :data="banners" border v-loading="loading">
          <el-table-column label="语言" width="130">
            <template #default="{ row }">{{ languageLabel(row.languageCode) }}</template>
          </el-table-column>
          <el-table-column prop="title" label="标题" min-width="160" />
          <el-table-column prop="subtitle" label="副标题" min-width="220" show-overflow-tooltip />
          <el-table-column prop="linkUrl" label="跳转" min-width="160" show-overflow-tooltip />
          <el-table-column prop="sortOrder" label="排序" width="100" />
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建时间" min-width="180" />
          <el-table-column label="操作" width="220" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openBannerEdit(row)">编辑</el-button>
              <el-button link :type="row.enabled ? 'danger' : 'success'" @click="toggleBanner(row)">
                {{ row.enabled ? '停用' : '启用' }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="公告" name="announcements">
        <div class="card-header section-toolbar">
          <span>首页滚动通知</span>
          <el-button type="primary" @click="openAnnouncementCreate">新增公告</el-button>
        </div>
        <el-table :data="announcements" border v-loading="loading">
          <el-table-column label="语言" width="130">
            <template #default="{ row }">{{ languageLabel(row.languageCode) }}</template>
          </el-table-column>
          <el-table-column prop="title" label="标题" min-width="180" />
          <el-table-column prop="content" label="内容" min-width="320" show-overflow-tooltip />
          <el-table-column prop="sortOrder" label="排序" width="100" />
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建时间" min-width="180" />
          <el-table-column label="操作" width="220" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openAnnouncementEdit(row)">编辑</el-button>
              <el-button link :type="row.enabled ? 'danger' : 'success'" @click="toggleAnnouncement(row)">
                {{ row.enabled ? '停用' : '启用' }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="文章/帮助" name="articles">
        <div class="card-header section-toolbar">
          <span>帮助、协议、隐私和公司介绍</span>
          <el-button type="primary" @click="openArticleCreate">新增文章</el-button>
        </div>
        <el-table :data="articles" border v-loading="loading">
          <el-table-column label="语言" width="130">
            <template #default="{ row }">{{ languageLabel(row.languageCode) }}</template>
          </el-table-column>
          <el-table-column prop="title" label="标题" min-width="180" />
          <el-table-column label="分类" width="120">
            <template #default="{ row }">{{ categoryText(row.category) }}</template>
          </el-table-column>
          <el-table-column prop="summary" label="摘要" min-width="220" show-overflow-tooltip />
          <el-table-column prop="sortOrder" label="排序" width="100" />
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建时间" min-width="180" />
          <el-table-column label="操作" width="220" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openArticleEdit(row)">编辑</el-button>
              <el-button link :type="row.enabled ? 'danger' : 'success'" @click="toggleArticle(row)">
                {{ row.enabled ? '停用' : '启用' }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="系统配置" name="systemConfigs">
        <div class="card-header section-toolbar">
          <span>站点名称、客服入口、公司信息和协议入口</span>
          <el-button type="primary" :loading="saving" @click="saveAllSystemConfigs">保存全部配置</el-button>
        </div>
        <el-table :data="systemConfigs" border v-loading="loading">
          <el-table-column prop="description" label="配置项" min-width="180" />
          <el-table-column prop="configKey" label="配置键" min-width="180" />
          <el-table-column label="配置值" min-width="360">
            <template #default="{ row }">
              <el-radio-group v-if="systemPlayModeConfig(row.configKey)" v-model="row.configValue">
                <el-radio-button label="VIP_TASK">升级 VIP 做任务</el-radio-button>
                <el-radio-button label="INVESTMENT_PROJECT">投资项目</el-radio-button>
              </el-radio-group>
              <el-switch
                v-else-if="booleanConfig(row.configKey)"
                v-model="row.configValue"
                active-value="true"
                inactive-value="false"
                active-text="开启"
                inactive-text="关闭"
              />
              <el-select v-else-if="row.configKey === 'investment_yield_display_type'" v-model="row.configValue">
                <el-option label="每日收益率" value="DAILY_RATE" />
                <el-option label="总收益率" value="TOTAL_RATE" />
                <el-option label="固定收益" value="FIXED" />
              </el-select>
              <el-select v-else-if="row.configKey === 'investment_dividend_display_type'" v-model="row.configValue">
                <el-option label="审核后展示" value="AFTER_REVIEW" />
                <el-option label="每日派息" value="DAILY" />
                <el-option label="到期派息" value="MATURITY" />
              </el-select>
              <el-select v-else-if="row.configKey === 'announcement_frequency'" v-model="row.configValue">
                <el-option label="每天一次" value="once_per_day" />
                <el-option label="每次访问" value="every_visit" />
                <el-option label="只弹一次" value="once" />
              </el-select>
              <el-input
                v-else
                v-model="row.configValue"
                :type="longTextConfig(row.configKey) ? 'textarea' : 'text'"
                :rows="longTextConfig(row.configKey) ? 3 : undefined"
                maxlength="10000"
                clearable
              />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" :loading="saving" @click="saveSystemConfig(row)">保存</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="监管机构" name="regulators">
        <div class="card-header section-toolbar">
          <span>合规、监管和资金安全展示</span>
          <el-button type="primary" @click="openRegulatoryAgencyCreate">新增机构</el-button>
        </div>
        <el-table :data="regulatoryAgencies" border v-loading="loading">
          <el-table-column prop="name" label="名称" min-width="180" />
          <el-table-column prop="description" label="说明" min-width="260" show-overflow-tooltip />
          <el-table-column prop="websiteUrl" label="链接" min-width="220" show-overflow-tooltip />
          <el-table-column prop="sortOrder" label="排序" width="100" />
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建时间" min-width="180" />
          <el-table-column label="操作" width="220" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openRegulatoryAgencyEdit(row)">编辑</el-button>
              <el-button link :type="row.enabled ? 'danger' : 'success'" @click="toggleRegulatoryAgency(row)">
                {{ row.enabled ? '停用' : '启用' }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="bannerDialogVisible" :title="editingBanner ? '编辑轮播' : '新增轮播'" width="620px">
      <el-form :model="bannerForm" label-width="100px">
        <el-form-item label="语言" required>
          <el-select v-model="bannerForm.languageCode" filterable>
            <el-option v-for="language in languages" :key="language.code" :label="languageLabel(language.code)" :value="language.code" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题" required>
          <el-input v-model="bannerForm.title" maxlength="128" />
        </el-form-item>
        <el-form-item label="副标题">
          <el-input v-model="bannerForm.subtitle" maxlength="255" />
        </el-form-item>
        <el-form-item label="图片地址">
          <el-input v-model="bannerForm.imageUrl" maxlength="512" />
        </el-form-item>
        <el-form-item label="跳转地址">
          <el-input v-model="bannerForm.linkUrl" maxlength="512" />
        </el-form-item>
        <el-form-item label="排序" required>
          <el-input-number v-model="bannerForm.sortOrder" :min="0" :precision="0" :step="10" />
        </el-form-item>
        <el-form-item label="状态" required>
          <el-switch v-model="bannerForm.enabled" active-text="启用" inactive-text="停用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="bannerDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveBanner">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="announcementDialogVisible" :title="editingAnnouncement ? '编辑公告' : '新增公告'" width="620px">
      <el-form :model="announcementForm" label-width="100px">
        <el-form-item label="语言" required>
          <el-select v-model="announcementForm.languageCode" filterable>
            <el-option v-for="language in languages" :key="language.code" :label="languageLabel(language.code)" :value="language.code" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题" required>
          <el-input v-model="announcementForm.title" maxlength="128" />
        </el-form-item>
        <el-form-item label="内容" required>
          <el-input v-model="announcementForm.content" type="textarea" :rows="5" maxlength="4000" />
        </el-form-item>
        <el-form-item label="排序" required>
          <el-input-number v-model="announcementForm.sortOrder" :min="0" :precision="0" :step="10" />
        </el-form-item>
        <el-form-item label="状态" required>
          <el-switch v-model="announcementForm.enabled" active-text="启用" inactive-text="停用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="announcementDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveAnnouncement">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="articleDialogVisible" :title="editingArticle ? '编辑文章' : '新增文章'" width="720px">
      <el-form :model="articleForm" label-width="100px">
        <el-form-item label="语言" required>
          <el-select v-model="articleForm.languageCode" filterable>
            <el-option v-for="language in languages" :key="language.code" :label="languageLabel(language.code)" :value="language.code" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题" required>
          <el-input v-model="articleForm.title" maxlength="128" />
        </el-form-item>
        <el-form-item label="分类" required>
          <el-select v-model="articleForm.category">
            <el-option label="帮助中心" value="HELP" />
            <el-option label="用户协议" value="AGREEMENT" />
            <el-option label="隐私协议" value="PRIVACY" />
            <el-option label="公司简介" value="ABOUT" />
          </el-select>
        </el-form-item>
        <el-form-item label="摘要">
          <el-input v-model="articleForm.summary" maxlength="255" />
        </el-form-item>
        <el-form-item label="正文" required>
          <el-input v-model="articleForm.content" type="textarea" :rows="8" maxlength="10000" />
        </el-form-item>
        <el-form-item label="排序" required>
          <el-input-number v-model="articleForm.sortOrder" :min="0" :precision="0" :step="10" />
        </el-form-item>
        <el-form-item label="状态" required>
          <el-switch v-model="articleForm.enabled" active-text="启用" inactive-text="停用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="articleDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveArticle">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="regulatoryAgencyDialogVisible" :title="editingRegulatoryAgency ? '编辑监管机构' : '新增监管机构'" width="680px">
      <el-form :model="regulatoryAgencyForm" label-width="110px">
        <el-form-item label="名称" required>
          <el-input v-model="regulatoryAgencyForm.name" maxlength="128" />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="regulatoryAgencyForm.description" type="textarea" :rows="4" maxlength="500" />
        </el-form-item>
        <el-form-item label="Logo 地址">
          <el-input v-model="regulatoryAgencyForm.logoUrl" maxlength="512" />
        </el-form-item>
        <el-form-item label="官网/链接">
          <el-input v-model="regulatoryAgencyForm.websiteUrl" maxlength="512" />
        </el-form-item>
        <el-form-item label="排序" required>
          <el-input-number v-model="regulatoryAgencyForm.sortOrder" :min="0" :precision="0" :step="10" />
        </el-form-item>
        <el-form-item label="状态" required>
          <el-switch v-model="regulatoryAgencyForm.enabled" active-text="启用" inactive-text="停用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="regulatoryAgencyDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveRegulatoryAgency">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { onMounted, reactive, ref } from 'vue'
import {
  api,
  type ContentAnnouncement,
  type ContentArticle,
  type ContentArticleCategory,
  type ContentBanner,
  type I18nLanguage,
  type RegulatoryAgency,
  type SaveAnnouncementPayload,
  type SaveArticlePayload,
  type SaveBannerPayload,
  type SaveRegulatoryAgencyPayload,
  type SystemConfig,
} from '../api'

const activeTab = ref('banners')
const selectedLanguage = ref('')
const loading = ref(false)
const saving = ref(false)
const languages = ref<I18nLanguage[]>([])
const banners = ref<ContentBanner[]>([])
const announcements = ref<ContentAnnouncement[]>([])
const articles = ref<ContentArticle[]>([])
const systemConfigs = ref<SystemConfig[]>([])
const regulatoryAgencies = ref<RegulatoryAgency[]>([])
const bannerDialogVisible = ref(false)
const announcementDialogVisible = ref(false)
const articleDialogVisible = ref(false)
const regulatoryAgencyDialogVisible = ref(false)
const editingBanner = ref<ContentBanner | null>(null)
const editingAnnouncement = ref<ContentAnnouncement | null>(null)
const editingArticle = ref<ContentArticle | null>(null)
const editingRegulatoryAgency = ref<RegulatoryAgency | null>(null)

const bannerForm = reactive<SaveBannerPayload>({
  languageCode: 'zh-CN',
  title: '',
  subtitle: '',
  imageUrl: '',
  linkUrl: '',
  sortOrder: 0,
  enabled: true,
})

const announcementForm = reactive<SaveAnnouncementPayload>({
  languageCode: 'zh-CN',
  title: '',
  content: '',
  sortOrder: 0,
  enabled: true,
})

const articleForm = reactive<SaveArticlePayload>({
  languageCode: 'zh-CN',
  title: '',
  summary: '',
  content: '',
  category: 'HELP',
  sortOrder: 0,
  enabled: true,
})

const regulatoryAgencyForm = reactive<SaveRegulatoryAgencyPayload>({
  name: '',
  description: '',
  logoUrl: '',
  websiteUrl: '',
  sortOrder: 0,
  enabled: true,
})

// 将文章分类枚举转换成后台可读文案，减少运营误判内容入口位置。
const categoryText = (category: ContentArticleCategory) => {
  const map = {
    HELP: '帮助中心',
    AGREEMENT: '用户协议',
    PRIVACY: '隐私协议',
    ABOUT: '公司简介',
  }
  return map[category]
}

// 语言标签同时展示本地名称和编码，避免后台维护多语言内容时选错目标语言。
const languageLabel = (code?: string) => {
  if (!code) {
    return '未设置'
  }
  const language = languages.value.find((item) => item.code === code)
  return language ? `${language.nativeName}（${language.code}）` : code
}

// 新增内容默认使用当前筛选语言，没有筛选时优先使用后台配置的默认语言。
const defaultContentLanguage = () => selectedLanguage.value || languages.value.find((language) => language.defaultLanguage)?.code || languages.value[0]?.code || 'zh-CN'

// 内容语言筛选只用于轮播、公告和文章，系统配置与监管机构仍按全局配置读取。
const contentLanguageParam = () => selectedLanguage.value || undefined

// 读取全部内容配置，后台需要同时看到启用和停用资源，避免隐藏配置无法恢复。
const loadAll = async () => {
  try {
    loading.value = true
    const [languageRows, bannerRows, announcementRows, articleRows, configRows, agencyRows] = await Promise.all([
      api.adminI18nLanguages(),
      api.adminBanners(contentLanguageParam()),
      api.adminAnnouncements(contentLanguageParam()),
      api.adminArticles(contentLanguageParam()),
      api.adminSystemConfigs(),
      api.adminRegulatoryAgencies(),
    ])
    languages.value = languageRows
    banners.value = bannerRows
    announcements.value = announcementRows
    articles.value = articleRows
    systemConfigs.value = configRows.map((config) => ({ ...config, configValue: config.configValue ?? '' }))
    regulatoryAgencies.value = agencyRows
  } finally {
    loading.value = false
  }
}

// 统一清理可选文本字段，避免把空字符串提交成前台可见的无效内容。
const optionalText = (value?: string) => value?.trim() || undefined

// 长文本配置用多行输入，避免公司简介等内容在单行中难以维护。
const longTextConfig = (key: string) => ['company_intro', 'withdraw_account_address'].includes(key)

// 布尔开关配置用开关控件维护，避免运营手输 true/false 出错。
const booleanConfig = (key: string) => [
  'home_login_required',
  'home_proxy_button_enabled',
  'home_invite_button_enabled',
  'home_force_notice_enabled',
  'home_video_enabled',
  'download_page_enabled',
  'withdraw_enabled',
  'auto_withdraw_enabled',
  'recharge_bonus_enabled',
  'register_message_enabled',
].includes(key)

// 系统玩法配置只能在固定模式中选择，避免手输值导致前台展示口径分裂。
const systemPlayModeConfig = (key: string) => key === 'system_play_mode'

// 保存系统玩法时提供默认值，保证旧配置为空时也会回到 VIP 任务模式。
const systemConfigValue = (config: SystemConfig) => {
  if (systemPlayModeConfig(config.configKey)) {
    return config.configValue || 'VIP_TASK'
  }
  return optionalText(config.configValue)
}

// 保存单个系统配置。配置键由后端白名单校验，前端只负责提交当前行值。
const saveSystemConfig = async (config: SystemConfig) => {
  try {
    saving.value = true
    await api.saveSystemConfig({
      configKey: config.configKey,
      configValue: systemConfigValue(config),
    })
    ElMessage.success('配置已保存')
    await loadAll()
  } finally {
    saving.value = false
  }
}

// 批量保存系统配置，用于站点信息和协议入口整体调整后一次性落库。
const saveAllSystemConfigs = async () => {
  try {
    saving.value = true
    await Promise.all(systemConfigs.value.map((config) => api.saveSystemConfig({
      configKey: config.configKey,
      configValue: systemConfigValue(config),
    })))
    ElMessage.success('系统配置已保存')
    await loadAll()
  } finally {
    saving.value = false
  }
}

// 打开新增轮播弹窗时预填排序，降低新内容插入后顺序混乱的概率。
const openBannerCreate = () => {
  const maxSort = banners.value.reduce((max, banner) => Math.max(max, banner.sortOrder), 0)
  editingBanner.value = null
  Object.assign(bannerForm, {
    languageCode: defaultContentLanguage(),
    title: '',
    subtitle: '',
    imageUrl: '',
    linkUrl: '',
    sortOrder: maxSort + 10,
    enabled: true,
  })
  bannerDialogVisible.value = true
}

// 打开编辑轮播弹窗时复制当前行，避免输入过程直接污染列表数据。
const openBannerEdit = (banner: ContentBanner) => {
  editingBanner.value = banner
  Object.assign(bannerForm, {
    languageCode: banner.languageCode,
    title: banner.title,
    subtitle: banner.subtitle ?? '',
    imageUrl: banner.imageUrl ?? '',
    linkUrl: banner.linkUrl ?? '',
    sortOrder: banner.sortOrder,
    enabled: banner.enabled,
  })
  bannerDialogVisible.value = true
}

// 构建轮播保存请求，前端做基础校验，最终边界仍由后端校验保证。
const buildBannerPayload = (): SaveBannerPayload | null => {
  if (!bannerForm.title.trim()) {
    ElMessage.warning('请输入轮播标题')
    return null
  }
  return {
    languageCode: bannerForm.languageCode,
    title: bannerForm.title.trim(),
    subtitle: optionalText(bannerForm.subtitle),
    imageUrl: optionalText(bannerForm.imageUrl),
    linkUrl: optionalText(bannerForm.linkUrl),
    sortOrder: Number(bannerForm.sortOrder),
    enabled: bannerForm.enabled,
  }
}

// 保存轮播配置。启用状态决定是否进入前台首页轮播位，停用不会删除历史配置。
const saveBanner = async () => {
  const payload = buildBannerPayload()
  if (!payload) {
    return
  }

  try {
    saving.value = true
    if (editingBanner.value) {
      await api.updateBanner(editingBanner.value.id, payload)
      ElMessage.success('轮播已更新')
    } else {
      await api.createBanner(payload)
      ElMessage.success('轮播已创建')
    }
    bannerDialogVisible.value = false
    await loadAll()
  } finally {
    saving.value = false
  }
}

// 启停轮播只改变曝光状态，不删除配置，保证运营可恢复历史首页入口。
const toggleBanner = async (banner: ContentBanner) => {
  await api.updateBanner(banner.id, {
    languageCode: banner.languageCode,
    title: banner.title,
    subtitle: banner.subtitle,
    imageUrl: banner.imageUrl,
    linkUrl: banner.linkUrl,
    sortOrder: banner.sortOrder,
    enabled: !banner.enabled,
  })
  ElMessage.success(banner.enabled ? '轮播已停用' : '轮播已启用')
  await loadAll()
}

// 打开新增公告弹窗时预填排序，保证通知栏新增内容有明确展示顺序。
const openAnnouncementCreate = () => {
  const maxSort = announcements.value.reduce((max, announcement) => Math.max(max, announcement.sortOrder), 0)
  editingAnnouncement.value = null
  Object.assign(announcementForm, {
    languageCode: defaultContentLanguage(),
    title: '',
    content: '',
    sortOrder: maxSort + 10,
    enabled: true,
  })
  announcementDialogVisible.value = true
}

// 打开编辑公告弹窗时复制当前行，避免表格数据被表单输入实时污染。
const openAnnouncementEdit = (announcement: ContentAnnouncement) => {
  editingAnnouncement.value = announcement
  Object.assign(announcementForm, {
    languageCode: announcement.languageCode,
    title: announcement.title,
    content: announcement.content,
    sortOrder: announcement.sortOrder,
    enabled: announcement.enabled,
  })
  announcementDialogVisible.value = true
}

// 构建公告保存请求，公告标题和正文必须同时存在，避免前台通知出现空内容。
const buildAnnouncementPayload = (): SaveAnnouncementPayload | null => {
  if (!announcementForm.title.trim()) {
    ElMessage.warning('请输入公告标题')
    return null
  }
  if (!announcementForm.content.trim()) {
    ElMessage.warning('请输入公告内容')
    return null
  }
  return {
    languageCode: announcementForm.languageCode,
    title: announcementForm.title.trim(),
    content: announcementForm.content.trim(),
    sortOrder: Number(announcementForm.sortOrder),
    enabled: announcementForm.enabled,
  }
}

// 保存公告配置。启用公告会进入前台通知栏，停用公告保留在后台以便追溯。
const saveAnnouncement = async () => {
  const payload = buildAnnouncementPayload()
  if (!payload) {
    return
  }

  try {
    saving.value = true
    if (editingAnnouncement.value) {
      await api.updateAnnouncement(editingAnnouncement.value.id, payload)
      ElMessage.success('公告已更新')
    } else {
      await api.createAnnouncement(payload)
      ElMessage.success('公告已创建')
    }
    announcementDialogVisible.value = false
    await loadAll()
  } finally {
    saving.value = false
  }
}

// 启停公告只改变前台曝光状态，避免删除后无法追溯历史运营通知。
const toggleAnnouncement = async (announcement: ContentAnnouncement) => {
  await api.updateAnnouncement(announcement.id, {
    languageCode: announcement.languageCode,
    title: announcement.title,
    content: announcement.content,
    sortOrder: announcement.sortOrder,
    enabled: !announcement.enabled,
  })
  ElMessage.success(announcement.enabled ? '公告已停用' : '公告已启用')
  await loadAll()
}

// 打开新增文章弹窗时预填排序和默认帮助分类，降低内容入口配置成本。
const openArticleCreate = () => {
  const maxSort = articles.value.reduce((max, article) => Math.max(max, article.sortOrder), 0)
  editingArticle.value = null
  Object.assign(articleForm, {
    languageCode: defaultContentLanguage(),
    title: '',
    summary: '',
    content: '',
    category: 'HELP' as ContentArticleCategory,
    sortOrder: maxSort + 10,
    enabled: true,
  })
  articleDialogVisible.value = true
}

// 打开编辑文章弹窗时复制当前内容，避免未保存输入直接改变列表展示。
const openArticleEdit = (article: ContentArticle) => {
  editingArticle.value = article
  Object.assign(articleForm, {
    languageCode: article.languageCode,
    title: article.title,
    summary: article.summary ?? '',
    content: article.content,
    category: article.category,
    sortOrder: article.sortOrder,
    enabled: article.enabled,
  })
  articleDialogVisible.value = true
}

// 构建文章保存请求，分类决定前台入口位置，正文为空会导致内容页无效。
const buildArticlePayload = (): SaveArticlePayload | null => {
  if (!articleForm.title.trim()) {
    ElMessage.warning('请输入文章标题')
    return null
  }
  if (!articleForm.content.trim()) {
    ElMessage.warning('请输入文章正文')
    return null
  }
  return {
    languageCode: articleForm.languageCode,
    title: articleForm.title.trim(),
    summary: optionalText(articleForm.summary),
    content: articleForm.content.trim(),
    category: articleForm.category,
    sortOrder: Number(articleForm.sortOrder),
    enabled: articleForm.enabled,
  }
}

// 保存文章配置。帮助、协议和公司介绍入口都从同一套文章配置中读取。
const saveArticle = async () => {
  const payload = buildArticlePayload()
  if (!payload) {
    return
  }

  try {
    saving.value = true
    if (editingArticle.value) {
      await api.updateArticle(editingArticle.value.id, payload)
      ElMessage.success('文章已更新')
    } else {
      await api.createArticle(payload)
      ElMessage.success('文章已创建')
    }
    articleDialogVisible.value = false
    await loadAll()
  } finally {
    saving.value = false
  }
}

// 启停文章只改变前台开放状态，历史协议和帮助内容仍保留在后台可追溯。
const toggleArticle = async (article: ContentArticle) => {
  await api.updateArticle(article.id, {
    languageCode: article.languageCode,
    title: article.title,
    summary: article.summary,
    content: article.content,
    category: article.category,
    sortOrder: article.sortOrder,
    enabled: !article.enabled,
  })
  ElMessage.success(article.enabled ? '文章已停用' : '文章已启用')
  await loadAll()
}

// 打开新增监管机构弹窗时预填排序，保证新增合规信息有明确展示优先级。
const openRegulatoryAgencyCreate = () => {
  const maxSort = regulatoryAgencies.value.reduce((max, agency) => Math.max(max, agency.sortOrder), 0)
  editingRegulatoryAgency.value = null
  Object.assign(regulatoryAgencyForm, {
    name: '',
    description: '',
    logoUrl: '',
    websiteUrl: '',
    sortOrder: maxSort + 10,
    enabled: true,
  })
  regulatoryAgencyDialogVisible.value = true
}

// 打开编辑监管机构弹窗时复制当前行，避免未保存输入直接污染列表展示。
const openRegulatoryAgencyEdit = (agency: RegulatoryAgency) => {
  editingRegulatoryAgency.value = agency
  Object.assign(regulatoryAgencyForm, {
    name: agency.name,
    description: agency.description ?? '',
    logoUrl: agency.logoUrl ?? '',
    websiteUrl: agency.websiteUrl ?? '',
    sortOrder: agency.sortOrder,
    enabled: agency.enabled,
  })
  regulatoryAgencyDialogVisible.value = true
}

// 构建监管机构保存请求，名称是前台合规卡片的主展示内容，不能留空。
const buildRegulatoryAgencyPayload = (): SaveRegulatoryAgencyPayload | null => {
  if (!regulatoryAgencyForm.name.trim()) {
    ElMessage.warning('请输入监管机构名称')
    return null
  }
  return {
    name: regulatoryAgencyForm.name.trim(),
    description: optionalText(regulatoryAgencyForm.description),
    logoUrl: optionalText(regulatoryAgencyForm.logoUrl),
    websiteUrl: optionalText(regulatoryAgencyForm.websiteUrl),
    sortOrder: Number(regulatoryAgencyForm.sortOrder),
    enabled: regulatoryAgencyForm.enabled,
  }
}

// 保存监管机构配置。启用状态决定是否进入前台合规展示区域，停用保留历史配置。
const saveRegulatoryAgency = async () => {
  const payload = buildRegulatoryAgencyPayload()
  if (!payload) {
    return
  }

  try {
    saving.value = true
    if (editingRegulatoryAgency.value) {
      await api.updateRegulatoryAgency(editingRegulatoryAgency.value.id, payload)
      ElMessage.success('监管机构已更新')
    } else {
      await api.createRegulatoryAgency(payload)
      ElMessage.success('监管机构已创建')
    }
    regulatoryAgencyDialogVisible.value = false
    await loadAll()
  } finally {
    saving.value = false
  }
}

// 启停监管机构只改变前台展示状态，避免删除后无法追溯历史合规说明。
const toggleRegulatoryAgency = async (agency: RegulatoryAgency) => {
  await api.updateRegulatoryAgency(agency.id, {
    name: agency.name,
    description: agency.description,
    logoUrl: agency.logoUrl,
    websiteUrl: agency.websiteUrl,
    sortOrder: agency.sortOrder,
    enabled: !agency.enabled,
  })
  ElMessage.success(agency.enabled ? '监管机构已停用' : '监管机构已启用')
  await loadAll()
}

// 进入页面立即读取配置，避免运营基于旧内容执行启停或编辑操作。
onMounted(loadAll)
</script>
<template>
  <main class="app-shell with-nav">
    <section class="hero-card">
      <div class="hero-toolbar">
        <span>{{ t('appName') }}</span>
        <select v-model="selectedLanguage" class="language-select" @change="changeLanguage">
          <option v-for="language in languages" :key="language.code" :value="language.code">
            {{ language.nativeName }}
          </option>
        </select>
      </div>
      <van-swipe v-if="banners.length" class="hero-swipe" :autoplay="3500" indicator-color="white">
        <van-swipe-item v-for="banner in banners" :key="banner.id" @click="openBanner(banner)">
          <div class="hero-slide">
            <p class="eyebrow">{{ siteConfig.companyName || 'Task Mall' }}</p>
            <h1>{{ banner.title }}</h1>
            <p>{{ banner.subtitle || t('home.defaultIntro') }}</p>
          </div>
        </van-swipe-item>
      </van-swipe>
      <div v-else>
        <p class="eyebrow">{{ siteConfig.companyName || 'Task Mall' }}</p>
        <h1>{{ siteConfig.siteName || t('appName') }}</h1>
        <p>{{ siteConfig.companyIntro || t('home.defaultIntro') }}</p>
      </div>
      <van-button type="primary" round :to="homePrimaryRoute">{{ homePrimaryText }}</van-button>
    </section>

    <van-notice-bar
      left-icon="volume-o"
      :text="noticeText"
      @click="announcementVisible = announcements.length > 0"
    />

    <section class="quick-grid">
      <RouterLink to="/wallet" class="quick-card">
        <span>{{ t('home.quick.recharge') }}</span>
        <strong>Recharge</strong>
      </RouterLink>
      <RouterLink to="/wallet" class="quick-card">
        <span>{{ t('home.quick.withdraw') }}</span>
        <strong>Withdraw</strong>
      </RouterLink>
      <RouterLink to="/tasks" class="quick-card">
        <span>{{ t('home.quick.tasks') }}</span>
        <strong>Tasks</strong>
      </RouterLink>
      <RouterLink :to="taskCenterRoute" class="quick-card">
        <span>{{ taskCenterTitle }}</span>
        <strong>{{ taskCenterStrong }}</strong>
      </RouterLink>
      <RouterLink to="/share-tasks" class="quick-card">
        <span>{{ t('home.quick.share') }}</span>
        <strong>Share</strong>
      </RouterLink>
      <RouterLink to="/lottery" class="quick-card">
        <span>{{ t('home.quick.lottery') }}</span>
        <strong>Lottery</strong>
      </RouterLink>
      <RouterLink to="/rankings" class="quick-card">
        <span>{{ t('home.quick.ranking') }}</span>
        <strong>Ranking</strong>
      </RouterLink>
      <RouterLink to="/messages" class="quick-card">
        <span>{{ t('nav.messages') }}</span>
        <strong>{{ unreadMessageCount ? `${unreadMessageCount} ${t('home.unreadSuffix')}` : 'Message' }}</strong>
      </RouterLink>
      <RouterLink :to="siteConfig.homeInviteButtonEnabled === false ? '/account' : '/invite'" class="quick-card">
        <span>{{ t('home.quick.invite') }}</span>
        <strong>Invite</strong>
      </RouterLink>
      <RouterLink v-if="siteConfig.homeProxyButtonEnabled !== false" to="/proxy" class="quick-card">
        <span>代理合作</span>
        <strong>Agency</strong>
      </RouterLink>
      <RouterLink v-if="siteConfig.whitepaperUrl" to="/whitepaper" class="quick-card">
        <span>白皮书</span>
        <strong>Whitepaper</strong>
      </RouterLink>
      <RouterLink v-if="siteConfig.downloadPageEnabled" to="/download" class="quick-card">
        <span>下载中心</span>
        <strong>Download</strong>
      </RouterLink>
      <RouterLink to="/content" class="quick-card">
        <span>帮助公告</span>
        <strong>Content</strong>
      </RouterLink>
    </section>

    <section class="panel">
      <h2>{{ t('home.modules') }}</h2>
      <div class="module-list">
        <van-tag type="primary">VIP 等级</van-tag>
        <van-tag type="success">钱包流水</van-tag>
        <van-tag type="warning">任务大厅</van-tag>
        <van-tag type="danger">邀请返佣</van-tag>
      </div>
    </section>

    <section v-if="siteConfig.homeVideoEnabled && siteConfig.homeVideoUrl" class="panel content-panel">
      <div class="section-heading">
        <h2>平台视频</h2>
        <span>VIDEO</span>
      </div>
      <video class="home-video" controls playsinline :src="siteConfig.homeVideoUrl" />
    </section>

    <section v-if="siteConfig.companyIntro || siteConfig.customerServiceUrl" class="panel content-panel">
      <div class="section-heading">
        <h2>{{ siteConfig.companyName || siteConfig.siteName || t('home.companyProfile') }}</h2>
        <span>{{ t('home.systemConfig') }}</span>
      </div>
      <p class="plain-text">{{ siteConfig.companyIntro }}</p>
      <div class="article-list compact-list">
        <button v-if="siteConfig.customerServiceUrl" type="button" class="article-card" @click="openExternal(siteConfig.customerServiceUrl)">
          <span>{{ t('home.customerService') }}</span>
          <strong>{{ t('home.onlineService') }}</strong>
          <small>{{ t('home.customerServiceHint') }}</small>
        </button>
        <button v-if="agreementArticle" type="button" class="article-card" @click="openArticle(agreementArticle)">
          <span>协议</span>
          <strong>{{ agreementArticle.title }}</strong>
          <small>{{ agreementArticle.summary || t('category.agreement') }}</small>
        </button>
        <button v-if="privacyArticle" type="button" class="article-card" @click="openArticle(privacyArticle)">
          <span>隐私</span>
          <strong>{{ privacyArticle.title }}</strong>
          <small>{{ privacyArticle.summary || t('category.privacy') }}</small>
        </button>
        <button v-if="aboutArticle" type="button" class="article-card" @click="openArticle(aboutArticle)">
          <span>简介</span>
          <strong>{{ aboutArticle.title }}</strong>
          <small>{{ aboutArticle.summary || t('category.about') }}</small>
        </button>
      </div>
    </section>

    <section v-if="regulatoryAgencies.length" class="panel content-panel">
      <div class="section-heading">
        <h2>{{ t('home.regulatory') }}</h2>
        <span>{{ t('home.regulatoryConfig') }}</span>
      </div>
      <div class="article-list compact-list">
        <button
          v-for="agency in regulatoryAgencies"
          :key="agency.id"
          type="button"
          class="article-card"
          @click="openAgency(agency)"
        >
          <span>{{ t('home.compliance') }}</span>
          <strong>{{ agency.name }}</strong>
          <small>{{ agency.description || t('home.regulatoryFallback') }}</small>
        </button>
      </div>
    </section>

    <section v-if="articles.length" class="panel content-panel">
      <div class="section-heading">
        <h2>{{ t('home.helpAndNotice') }}</h2>
        <span>{{ t('home.contentConfig') }}</span>
      </div>
      <div class="article-list">
        <button v-for="article in articles" :key="article.id" type="button" class="article-card" @click="openArticle(article)">
          <span>{{ categoryText(article.category) }}</span>
          <strong>{{ article.title }}</strong>
          <small>{{ article.summary || article.content }}</small>
        </button>
      </div>
    </section>

    <van-popup v-model:show="notificationPopupVisible" round class="notice-popup">
      <section v-if="currentNotificationPopup" class="popup-body">
        <span>{{ t('home.platformNotice') }}</span>
        <h2>{{ currentNotificationPopup.title }}</h2>
        <p>{{ currentNotificationPopup.content }}</p>
        <van-button round block type="primary" @click="showNextNotificationPopup">
          {{ t('home.acknowledge') }}
        </van-button>
      </section>
    </van-popup>

    <van-popup v-model:show="announcementVisible" round position="bottom" class="content-popup">
      <section class="popup-body">
        <h2>{{ t('home.announcements') }}</h2>
        <article v-for="announcement in announcements" :key="announcement.id" class="popup-article">
          <h3>{{ announcement.title }}</h3>
          <p>{{ announcement.content }}</p>
        </article>
      </section>
    </van-popup>

    <van-popup v-model:show="articleVisible" round position="bottom" class="content-popup">
      <section v-if="selectedArticle" class="popup-body">
        <span>{{ categoryText(selectedArticle.category) }}</span>
        <h2>{{ selectedArticle.title }}</h2>
        <p>{{ selectedArticle.content }}</p>
      </section>
    </van-popup>

    <a v-if="floatingServiceUrl" class="floating-service" :href="floatingServiceUrl" target="_blank" rel="noopener noreferrer">
      <img v-if="siteConfig.floatingServiceIconUrl" :src="siteConfig.floatingServiceIconUrl" alt="service" />
      <span v-else>客服</span>
    </a>

    <BottomNav />
  </main>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { showToast } from 'vant'
import { api, type ContentAnnouncement, type ContentArticle, type ContentArticleCategory, type ContentBanner, type I18nLanguage, type NotificationPopupItem, type RegulatoryAgency, type SiteConfig } from '../api'
import { currentLocale, loadLocaleBundle } from '../locales'
import BottomNav from '../components/BottomNav.vue'

const router = useRouter()
const { t } = useI18n()
const languages = ref<I18nLanguage[]>([])
const selectedLanguage = ref(currentLocale())
const banners = ref<ContentBanner[]>([])
const announcements = ref<ContentAnnouncement[]>([])
const articles = ref<ContentArticle[]>([])
const regulatoryAgencies = ref<RegulatoryAgency[]>([])
const siteConfig = ref<SiteConfig>({
  siteName: '任务商城',
  companyName: 'Task Mall',
  companyIntro: t('home.defaultIntro'),
})
const notificationPopups = ref<NotificationPopupItem[]>([])
const notificationPopupIndex = ref(0)
const unreadMessageCount = ref(0)
const notificationPopupVisible = ref(false)
const announcementVisible = ref(false)
const articleVisible = ref(false)
const selectedArticle = ref<ContentArticle | null>(null)

const investmentMode = computed(() => siteConfig.value.systemPlayMode === 'INVESTMENT_PROJECT')
const homePrimaryRoute = computed(() => investmentMode.value ? '/investments' : '/tasks')
const homePrimaryText = computed(() => investmentMode.value ? '进入投资项目' : t('home.enterTasks'))
const taskCenterRoute = computed(() => investmentMode.value ? '/investments' : '/task-center')
const taskCenterTitle = computed(() => investmentMode.value ? '投资项目' : '任务中心')
const taskCenterStrong = computed(() => investmentMode.value ? 'Invest' : 'Center')
const floatingServiceUrl = computed(() => siteConfig.value.salesmartlySrcUrl || siteConfig.value.customerServiceUrl || '')

// 当前公告弹窗按后台排序依次展示，用户关闭后再展示下一条，避免多个弹窗同时堆叠。
const currentNotificationPopup = computed(() => notificationPopups.value[notificationPopupIndex.value] ?? null)

// 公告栏优先展示后台配置的首条启用公告，没有配置时保留默认业务提示，避免首页空白。
const noticeText = computed(() => {
  const firstAnnouncement = announcements.value[0]
  return firstAnnouncement ? `${firstAnnouncement.title}：${firstAnnouncement.content}` : t('home.noticeFallback')
})

// 用户协议优先使用系统配置指定文章，没有指定时回落到启用的协议分类首篇。
const agreementArticle = computed(() => configuredArticle(siteConfig.value.agreementArticleId, 'AGREEMENT'))

// 隐私协议优先使用系统配置指定文章，没有指定时回落到启用的隐私分类首篇。
const privacyArticle = computed(() => configuredArticle(siteConfig.value.privacyArticleId, 'PRIVACY'))

// 公司简介优先使用系统配置指定文章，没有指定时回落到启用的简介分类首篇。
const aboutArticle = computed(() => configuredArticle(siteConfig.value.aboutArticleId, 'ABOUT'))

// 将文章分类转换成前台用户可理解的入口文案，文案从当前语言资源读取。
const categoryText = (category: ContentArticleCategory) => {
  const map = {
    HELP: t('category.help'),
    AGREEMENT: t('category.agreement'),
    PRIVACY: t('category.privacy'),
    ABOUT: t('category.about'),
  }
  return map[category]
}

// 根据系统配置文章 ID 或分类查找内容入口，保证协议、隐私和公司简介可以被后台精确指定。
const configuredArticle = (articleId: number | undefined, category: ContentArticleCategory) => {
  if (articleId) {
    return articles.value.find((article) => article.id === articleId) ?? null
  }
  return articles.value.find((article) => article.category === category) ?? null
}

// 打开外部链接时使用新窗口和 noopener，避免第三方页面影响当前前台页面状态。
const openExternal = (url?: string) => {
  if (!url) {
    return
  }
  if (url.startsWith('/')) {
    router.push(url)
    return
  }
  window.open(url, '_blank', 'noopener,noreferrer')
}

// 打开轮播跳转。站内路径走路由，外部地址交给浏览器打开，避免误把外链塞进前台路由。
const openBanner = (banner: ContentBanner) => {
  openExternal(banner.linkUrl)
}

// 打开文章详情弹窗，首页只做轻量内容展示，后续可扩展独立内容详情页。
const openArticle = (article: ContentArticle) => {
  selectedArticle.value = article
  articleVisible.value = true
}

// 打开监管机构链接。未配置链接时只保留卡片展示，不做无效跳转。
const openAgency = (agency: RegulatoryAgency) => {
  openExternal(agency.websiteUrl)
}

// 读取首页内容配置，失败时保留静态基础入口，避免内容接口异常阻断任务和钱包入口。
const loadHomeContent = async () => {
  try {
    const content = await api.homeContent(selectedLanguage.value)
    banners.value = content.banners
    announcements.value = content.announcements
    articles.value = content.articles
    siteConfig.value = content.siteConfig
    regulatoryAgencies.value = content.regulatoryAgencies
  } catch (error) {
    showToast(error instanceof Error ? error.message : '首页内容加载失败')
  }
}

// 初始化语言资源。服务端不可用时保留本地中文，避免语言接口影响首页核心入口。
const loadLanguages = async () => {
  const bundle = await loadLocaleBundle(selectedLanguage.value)
  selectedLanguage.value = bundle.current
  languages.value = bundle.languages.length
    ? bundle.languages
    : [{ id: 0, code: bundle.current, name: 'Chinese Simplified', nativeName: '简体中文', enabled: true, defaultLanguage: true, sortOrder: 0, createdAt: '', updatedAt: '' }]
}

// 切换语言后先加载文案资源，再重新读取首页运营内容，确保固定文案和后台内容使用同一个语言口径。
const changeLanguage = async () => {
  try {
    const bundle = await loadLocaleBundle(selectedLanguage.value)
    selectedLanguage.value = bundle.current
    languages.value = bundle.languages.length ? bundle.languages : languages.value
    await loadHomeContent()
  } catch (error) {
    showToast(error instanceof Error ? error.message : '语言切换失败')
  }
}

// 读取通知概览和有效弹窗。失败时不阻断首页内容，通知属于旁路展示能力。
const loadNotifications = async () => {
  const token = localStorage.getItem('task_mall_token')
  try {
    const [overview, popups] = await Promise.all([
      token ? api.notificationOverview().catch(() => null) : Promise.resolve(null),
      api.notificationPopups(),
    ])
    unreadMessageCount.value = overview?.unreadMessageCount ?? 0
    notificationPopups.value = popups
    notificationPopupIndex.value = 0
    notificationPopupVisible.value = popups.length > 0
  } catch (error) {
    showToast(error instanceof Error ? error.message : '通知加载失败')
  }
}

// 关闭当前弹窗后展示下一条，直到当前有效弹窗全部确认完毕。
const showNextNotificationPopup = () => {
  if (notificationPopupIndex.value + 1 >= notificationPopups.value.length) {
    notificationPopupVisible.value = false
    return
  }
  notificationPopupIndex.value += 1
}

// 首页挂载后先加载语言资源，再读取后台启用内容和通知配置，让首页内容和固定入口保持同一语言。
onMounted(async () => {
  await loadLanguages()
  await Promise.all([loadHomeContent(), loadNotifications()]).catch(() => undefined)
})
</script>
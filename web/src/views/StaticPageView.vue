<template>
  <main class="app-shell with-nav">
    <van-nav-bar :title="page.title" fixed placeholder left-arrow @click-left="router.back()" />

    <section class="hero-card static-hero">
      <p class="eyebrow">{{ page.eyebrow }}</p>
      <h1>{{ page.title }}</h1>
      <p>{{ page.description }}</p>
      <van-button v-if="page.actionText" round type="primary" @click="handleAction">{{ page.actionText }}</van-button>
    </section>

    <section class="panel content-panel">
      <div class="section-heading">
        <h2>{{ page.sectionTitle }}</h2>
        <span>INFO</span>
      </div>
      <div class="module-list">
        <van-tag v-for="item in page.tags" :key="item" type="primary">{{ item }}</van-tag>
      </div>
      <p class="plain-text static-text">{{ page.body }}</p>
    </section>

    <BottomNav />
  </main>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import { api, type SiteConfig } from '../api'
import BottomNav from '../components/BottomNav.vue'

const route = useRoute()
const router = useRouter()
const siteConfig = ref<SiteConfig | null>(null)
const pageType = computed(() => String(route.meta.pageType ?? 'download'))

const page = computed(() => {
  const config = siteConfig.value
  const pages = {
    whitepaper: {
      title: '白皮书',
      eyebrow: 'WHITEPAPER',
      description: '查看平台介绍、任务规则、会员权益和运营说明。',
      sectionTitle: '白皮书入口',
      body: config?.whitepaperUrl ? '已配置白皮书链接，点击按钮可打开。' : '后台暂未配置白皮书链接，可在内容配置里维护 whitepaper_url。',
      actionText: config?.whitepaperUrl ? '打开白皮书' : '',
      tags: ['平台介绍', '会员权益', '任务规则'],
    },
    download: {
      title: '下载中心',
      eyebrow: 'DOWNLOAD',
      description: '下载页入口由后台配置开关控制，可用于承载 App、桌面端或教程下载。',
      sectionTitle: '下载说明',
      body: '当前版本提供可访问入口，具体下载地址可通过轮播、公告、文章或客服配置维护。',
      actionText: config?.customerServiceUrl ? '联系客服获取' : '',
      tags: ['App 下载', '教程', '客服'],
    },
    proxy: {
      title: '代理合作',
      eyebrow: 'AGENCY',
      description: '代理合作入口复用邀请、团队和返佣体系，不新增独立资金规则。',
      sectionTitle: '合作方式',
      body: '用户可通过邀请链接发展直属成员，团队统计和返佣记录在我的页面查看。',
      actionText: '查看邀请信息',
      tags: ['邀请', '团队', '返佣'],
    },
    invite: {
      title: '邀请朋友',
      eyebrow: 'INVITE',
      description: '邀请朋友注册后会绑定团队关系，相关收益由后端返佣规则结算。',
      sectionTitle: '邀请入口',
      body: '进入我的页面可查看邀请码、直属团队和邀请返佣记录。',
      actionText: '前往我的',
      tags: ['邀请码', '团队列表', '返佣记录'],
    },
  }
  return pages[pageType.value as keyof typeof pages] ?? pages.download
})

const openExternal = (url?: string) => {
  if (!url) {
    return
  }
  window.open(url, '_blank', 'noopener,noreferrer')
}

const handleAction = () => {
  if (pageType.value === 'whitepaper') {
    openExternal(siteConfig.value?.whitepaperUrl)
    return
  }
  if (pageType.value === 'download') {
    openExternal(siteConfig.value?.customerServiceUrl)
    return
  }
  if (pageType.value === 'proxy' || pageType.value === 'invite') {
    router.push('/account')
    return
  }
  showToast('暂未配置入口')
}

onMounted(async () => {
  siteConfig.value = await api.homeContent().then((content) => content.siteConfig).catch(() => null)
})
</script>
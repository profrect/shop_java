<template>
  <main class="app-shell with-nav">
    <van-nav-bar :title="title" fixed placeholder left-arrow @click-left="router.back()" />

    <section class="panel content-panel">
      <div class="section-heading">
        <h2>{{ title }}</h2>
        <span>CONTENT</span>
      </div>
      <van-tabs v-if="!lockedCategory" v-model:active="activeCategory" shrink @change="loadArticles">
        <van-tab title="全部" name="" />
        <van-tab title="帮助" name="HELP" />
        <van-tab title="协议" name="AGREEMENT" />
        <van-tab title="隐私" name="PRIVACY" />
        <van-tab title="简介" name="ABOUT" />
      </van-tabs>
    </section>

    <van-pull-refresh v-model="refreshing" @refresh="loadArticles">
      <section class="article-list content-panel">
        <RouterLink v-for="article in articles" :key="article.id" :to="`/articles/${article.id}`" class="article-card">
          <span>{{ categoryText(article.category) }}</span>
          <strong>{{ article.title }}</strong>
          <small>{{ article.summary || article.content }}</small>
        </RouterLink>
      </section>
      <van-empty v-if="!articles.length" description="暂无内容" />
    </van-pull-refresh>

    <BottomNav />
  </main>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showFailToast } from 'vant'
import { api, type ContentArticle, type ContentArticleCategory } from '../api'
import { currentLocale } from '../locales'
import BottomNav from '../components/BottomNav.vue'

const props = defineProps<{ category?: ContentArticleCategory }>()
const router = useRouter()
const articles = ref<ContentArticle[]>([])
const refreshing = ref(false)
const activeCategory = ref<ContentArticleCategory | ''>(props.category ?? '')
const lockedCategory = computed(() => Boolean(props.category))
const effectiveCategory = computed(() => props.category ?? (activeCategory.value || undefined))
const title = computed(() => props.category ? `${categoryText(props.category)}中心` : '帮助与公告')

const categoryText = (category: ContentArticleCategory) => ({
  HELP: '帮助',
  AGREEMENT: '协议',
  PRIVACY: '隐私',
  ABOUT: '简介',
})[category]

const loadArticles = async () => {
  try {
    articles.value = await api.articles(effectiveCategory.value, currentLocale())
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '内容加载失败')
  } finally {
    refreshing.value = false
  }
}

onMounted(loadArticles)
</script>
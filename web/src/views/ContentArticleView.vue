<template>
  <main class="app-shell with-nav">
    <van-nav-bar title="文章详情" fixed placeholder left-arrow @click-left="router.back()" />

    <section v-if="article" class="panel article-detail">
      <span>{{ categoryText(article.category) }}</span>
      <h1>{{ article.title }}</h1>
      <p v-if="article.summary">{{ article.summary }}</p>
      <article>{{ article.content }}</article>
    </section>
    <van-empty v-else description="内容不存在或已停用" />

    <BottomNav />
  </main>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showFailToast } from 'vant'
import { api, type ContentArticle, type ContentArticleCategory } from '../api'
import { currentLocale } from '../locales'
import BottomNav from '../components/BottomNav.vue'

const route = useRoute()
const router = useRouter()
const article = ref<ContentArticle | null>(null)

const categoryText = (category: ContentArticleCategory) => ({
  HELP: '帮助',
  AGREEMENT: '协议',
  PRIVACY: '隐私',
  ABOUT: '简介',
})[category]

const loadArticle = async () => {
  try {
    const articleId = Number(route.params.id)
    const articles = await api.articles(undefined, currentLocale())
    article.value = articles.find((item) => item.id === articleId) ?? null
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '文章加载失败')
  }
}

onMounted(loadArticle)
</script>
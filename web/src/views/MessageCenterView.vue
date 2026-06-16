<template>
  <main class="app-shell with-nav">
    <van-nav-bar title="消息中心" fixed placeholder />

    <section class="message-hero">
      <p class="eyebrow">Notification</p>
      <h1>站内消息</h1>
      <p>平台公告、定向通知和 VIP 消息都会在这里展示，已读状态只影响消息中心，不改变资金或任务状态。</p>
      <div class="message-summary-card">
        <span>未读消息</span>
        <strong>{{ unreadCount }}</strong>
      </div>
    </section>

    <section class="panel message-list-panel">
      <div class="section-heading">
        <h2>收件箱</h2>
        <van-button size="small" round type="primary" :loading="loading" @click="loadMessages">刷新</van-button>
      </div>

      <div v-if="messages.length" class="message-list">
        <article v-for="message in messages" :key="message.id" :class="['message-card', { unread: !message.read }]">
          <div class="message-card-title">
            <div>
              <van-tag :type="message.read ? 'default' : 'primary'">{{ message.read ? '已读' : '未读' }}</van-tag>
              <van-tag plain>{{ targetText(message) }}</van-tag>
            </div>
            <small>{{ dateTime(message.createdAt) }}</small>
          </div>
          <h3>{{ message.title }}</h3>
          <p>{{ message.content }}</p>
          <van-button v-if="!message.read" size="small" round type="primary" :loading="readingId === message.id" @click="markRead(message)">
            标记已读
          </van-button>
          <small v-else-if="message.readAt">已读时间：{{ dateTime(message.readAt) }}</small>
        </article>
      </div>
      <van-empty v-else description="暂无站内消息" />
    </section>

    <BottomNav />
  </main>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { showFailToast, showSuccessToast } from 'vant'
import { api, type StationMessageItem } from '../api'
import BottomNav from '../components/BottomNav.vue'

const loading = ref(false)
const readingId = ref<number | null>(null)
const messages = ref<StationMessageItem[]>([])

// 未读数量直接由当前列表计算，标记已读后页面立即反馈，不等待下一次轮询。
const unreadCount = computed(() => messages.value.filter((message) => !message.read).length)

// 统一展示消息时间，降低 ISO 原始时间对移动端阅读的干扰。
const dateTime = (value: string) => new Date(value).toLocaleString()

// 将站内信目标范围转换成用户可读说明，避免前台直接暴露后端枚举。
const targetText = (message: StationMessageItem) => {
  if (message.targetType === 'ALL') {
    return '全体用户'
  }
  if (message.targetType === 'USER') {
    return '我的消息'
  }
  if (message.targetType === 'VIP') {
    return `VIP${message.targetVipLevel ?? 0}+`
  }
  return message.targetRole === 'ADMIN' ? '管理员' : '会员'
}

// 读取收件箱。后端已经按当前用户、VIP 和角色过滤，前台只展示服务端返回结果。
const loadMessages = async () => {
  try {
    loading.value = true
    messages.value = await api.stationMessages()
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '消息加载失败')
  } finally {
    loading.value = false
  }
}

// 标记已读只写消息状态，不触碰钱包、任务或审核状态；重复点击由后端幂等兜底。
const markRead = async (message: StationMessageItem) => {
  try {
    readingId.value = message.id
    const updated = await api.markStationMessageRead(message.id)
    messages.value = messages.value.map((item) => (item.id === updated.id ? updated : item))
    showSuccessToast('已标记为已读')
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '标记失败')
  } finally {
    readingId.value = null
  }
}

// 进入消息中心时立即加载收件箱，确保底部导航或首页入口跳转后直接看到最新消息。
onMounted(loadMessages)
</script>
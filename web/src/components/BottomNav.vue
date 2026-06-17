<template>
  <van-tabbar route safe-area-inset-bottom>
    <van-tabbar-item to="/" icon="wap-home-o">{{ t('nav.home') }}</van-tabbar-item>
    <van-tabbar-item to="/tasks" icon="todo-list-o">{{ t('nav.tasks') }}</van-tabbar-item>
    <van-tabbar-item to="/investments" icon="gold-coin-o">投资</van-tabbar-item>
    <van-tabbar-item to="/rankings" icon="bar-chart-o">{{ t('nav.ranking') }}</van-tabbar-item>
    <van-tabbar-item to="/messages" icon="comment-o">{{ t('nav.messages') }}</van-tabbar-item>
    <van-tabbar-item to="/checkins" icon="gift-o">{{ t('nav.checkins') }}</van-tabbar-item>
    <van-tabbar-item to="/wallet" icon="balance-o">{{ t('nav.wallet') }}</van-tabbar-item>
    <van-tabbar-item to="/account" icon="user-o">{{ t('nav.account') }}</van-tabbar-item>
  </van-tabbar>
</template>

<script setup lang="ts">
import { useI18n } from 'vue-i18n'

const { t } = useI18n()
</script>
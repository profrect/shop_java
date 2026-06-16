<template>
  <main class="app-shell auth-shell">
    <section class="auth-card">
      <p class="eyebrow">Task Mall</p>
      <h1>注册账号</h1>
      <p>注册后系统会自动初始化会员资料和 USDT 钱包。</p>

      <van-form @submit="onSubmit">
        <van-cell-group inset>
          <van-field v-model="form.account" name="account" label="账号" placeholder="4-64 位账号" :rules="[{ required: true, message: '请输入账号' }]" />
          <van-field v-model="form.password" type="password" name="password" label="密码" placeholder="至少 6 位密码" :rules="[{ required: true, message: '请输入密码' }]" />
          <van-field v-model="form.inviteCode" name="inviteCode" label="邀请码" placeholder="选填" />
        </van-cell-group>

        <div class="form-actions">
          <van-button round block type="primary" native-type="submit" :loading="loading">注册并登录</van-button>
          <van-button round block plain type="primary" to="/login">已有账号，去登录</van-button>
        </div>
      </van-form>
    </section>
  </main>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { showToast } from 'vant'
import { useRoute, useRouter } from 'vue-router'
import { useSessionStore } from '../stores/session'

const route = useRoute()
const router = useRouter()
const session = useSessionStore()
const loading = ref(false)
const form = reactive({ account: '', password: '', inviteCode: '' })

// 提交注册时带上邀请码，后端会校验邀请码有效性并绑定直属上级。
const onSubmit = async () => {
  loading.value = true
  try {
    await session.register({
      account: form.account,
      password: form.password,
      inviteCode: form.inviteCode || undefined,
    })
    showToast('注册成功')
    await router.replace('/account')
  } catch (error) {
    showToast(error instanceof Error ? error.message : '注册失败')
  } finally {
    loading.value = false
  }
}

// 邀请链接进入注册页时自动回填邀请码，减少用户手动复制导致的绑定失败。
onMounted(() => {
  var inviteCode = route.query.inviteCode
  if (typeof inviteCode === 'string') {
    form.inviteCode = inviteCode
  }
})
</script>
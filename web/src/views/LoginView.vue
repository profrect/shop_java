<template>
  <main class="app-shell auth-shell">
    <section class="auth-card">
      <p class="eyebrow">Task Mall</p>
      <h1>登录账号</h1>
      <p>登录后可查看钱包、领取任务和管理邀请关系。</p>

      <van-form @submit="onSubmit">
        <van-cell-group inset>
          <van-field v-model="form.account" name="account" label="账号" placeholder="请输入账号" :rules="[{ required: true, message: '请输入账号' }]" />
          <van-field v-model="form.password" type="password" name="password" label="密码" placeholder="请输入密码" :rules="[{ required: true, message: '请输入密码' }]" />
        </van-cell-group>

        <div class="form-actions">
          <van-button round block type="primary" native-type="submit" :loading="loading">登录</van-button>
          <van-button round block plain type="primary" to="/register">注册新账号</van-button>
          <van-button round block plain type="default" @click="showResetDialog = true">申请找回密码</van-button>
        </div>
      </van-form>
    </section>

    <van-popup v-model:show="showResetDialog" round position="bottom">
      <section class="wallet-form">
        <h2>申请找回密码</h2>
        <p>找回申请会进入后台人工审核，审核通过前不会改变当前登录密码。</p>
        <van-form @submit="submitPasswordReset">
          <van-field v-model="resetForm.account" name="account" label="账号" placeholder="请输入要找回的账号" :rules="[{ required: true, message: '请输入账号' }]" />
          <van-field v-model="resetForm.newPassword" name="newPassword" label="新密码" type="password" placeholder="请输入新密码" :rules="[{ required: true, message: '请输入新密码' }]" />
          <van-field v-model="resetForm.contact" name="contact" label="联系方式" placeholder="请输入手机号 / 邮箱 / Telegram" :rules="[{ required: true, message: '请输入联系方式' }]" />
          <van-field v-model="resetForm.remark" name="remark" label="说明" placeholder="选填，说明找回原因" />
          <van-button block round type="primary" native-type="submit" :loading="submittingReset">提交申请</van-button>
        </van-form>
      </section>
    </van-popup>
  </main>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { showToast } from 'vant'
import { useRoute, useRouter } from 'vue-router'
import { api } from '../api'
import { useSessionStore } from '../stores/session'

const route = useRoute()
const router = useRouter()
const session = useSessionStore()
const loading = ref(false)
const showResetDialog = ref(false)
const submittingReset = ref(false)
const form = reactive({ account: '', password: '' })
const resetForm = reactive({ account: '', newPassword: '', contact: '', remark: '' })

const onSubmit = async () => {
  loading.value = true
  try {
    await session.login(form)
    showToast('登录成功')
    await router.replace(String(route.query.redirect ?? '/account'))
  } catch (error) {
    showToast(error instanceof Error ? error.message : '登录失败')
  } finally {
    loading.value = false
  }
}

// 提交找回密码申请只进入后台审核，不在前台直接替换用户登录密码。
const submitPasswordReset = async () => {
  try {
    submittingReset.value = true
    await api.requestPasswordReset({
      account: resetForm.account.trim(),
      newPassword: resetForm.newPassword,
      contact: resetForm.contact.trim(),
      remark: resetForm.remark.trim() || undefined,
    })
    showToast('找回申请已提交，请等待后台审核')
    showResetDialog.value = false
    resetForm.account = ''
    resetForm.newPassword = ''
    resetForm.contact = ''
    resetForm.remark = ''
  } catch (error) {
    showToast(error instanceof Error ? error.message : '提交失败')
  } finally {
    submittingReset.value = false
  }
}
</script>
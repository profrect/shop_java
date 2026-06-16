<template>
  <main class="login-shell">
    <el-card class="login-card" shadow="never">
      <p class="eyebrow">Task Mall Admin</p>
      <h1>后台登录</h1>
      <p>请使用后台管理员账号登录。普通会员账号不能访问审核、资金、任务和运营配置。</p>

      <el-form :model="form" label-position="top" @submit.prevent="onSubmit">
        <el-form-item label="账号">
          <el-input v-model="form.account" placeholder="请输入账号" size="large" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" size="large" show-password />
        </el-form-item>
        <el-button type="primary" size="large" :loading="loading" class="login-button" @click="onSubmit">登录</el-button>
      </el-form>
    </el-card>
  </main>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'
import { useAdminStore } from '../stores/admin'

const route = useRoute()
const router = useRouter()
const admin = useAdminStore()
const loading = ref(false)
const form = reactive({ account: '', password: '' })

// 提交后台登录表单。登录成功后按原目标页跳转，失败时直接展示后端权限或认证提示。
const onSubmit = async () => {
  if (!form.account || !form.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }

  loading.value = true
  try {
    await admin.login(form)
    ElMessage.success('登录成功')
    await router.replace(String(route.query.redirect ?? '/'))
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '登录失败')
  } finally {
    loading.value = false
  }
}
</script>
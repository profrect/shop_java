<template>
  <main class="app-shell with-nav">
    <van-nav-bar title="账号安全" left-arrow fixed placeholder @click-left="router.back()" />

    <section class="security-hero">
      <p class="eyebrow">Account Security</p>
      <h1>保护登录与资金动作</h1>
      <p>登录密码、资金密码、Google Auth 和 Telegram 绑定独立维护；提现会先校验资金密码，再进入实名和冻结流程。</p>
      <div class="security-summary-card">
        <span>资金密码</span>
        <strong>{{ overview?.fundPasswordSet ? '已设置' : '未设置' }}</strong>
      </div>
    </section>

    <section class="security-summary">
      <div>
        <span>登录密码更新时间</span>
        <strong>{{ dateTime(overview?.passwordUpdatedAt) }}</strong>
      </div>
      <div>
        <span>资金密码更新时间</span>
        <strong>{{ dateTime(overview?.fundPasswordUpdatedAt) }}</strong>
      </div>
      <div>
        <span>Google Auth</span>
        <strong>{{ overview?.googleAuthEnabled ? '已启用' : '未启用' }}</strong>
      </div>
      <div>
        <span>Telegram</span>
        <strong>{{ overview?.telegramBound ? '已绑定' : '未绑定' }}</strong>
      </div>
    </section>

    <section class="panel security-panel">
      <div class="section-title compact-title">
        <div>
          <h2>登录密码</h2>
          <p>修改登录凭据前必须校验原密码，避免登录态泄露后被直接覆盖。</p>
        </div>
      </div>
      <van-form @submit="changeLoginPassword">
        <van-field v-model="loginPasswordForm.oldPassword" name="oldPassword" label="原密码" type="password" placeholder="请输入原登录密码" :rules="[{ required: true, message: '请输入原登录密码' }]" />
        <van-field v-model="loginPasswordForm.newPassword" name="newPassword" label="新密码" type="password" placeholder="请输入新登录密码" :rules="[{ required: true, message: '请输入新登录密码' }]" />
        <div class="security-form-actions">
          <van-button round block type="primary" native-type="submit" :loading="savingLoginPassword">修改登录密码</van-button>
        </div>
      </van-form>
    </section>

    <section class="panel security-panel">
      <div class="section-title compact-title">
        <div>
          <h2>资金密码</h2>
          <p>提现等资金动作会在余额冻结前校验资金密码，失败不会生成订单、冻结余额或写账变。</p>
        </div>
        <van-tag :type="overview?.fundPasswordSet ? 'success' : 'warning'">{{ overview?.fundPasswordSet ? '已设置' : '待设置' }}</van-tag>
      </div>
      <van-form @submit="setFundPassword">
        <van-field v-if="overview?.fundPasswordSet" v-model="fundPasswordForm.oldFundPassword" name="oldFundPassword" label="原资金密码" type="password" placeholder="请输入原资金密码" :rules="[{ required: true, message: '请输入原资金密码' }]" />
        <van-field v-model="fundPasswordForm.newFundPassword" name="newFundPassword" label="新资金密码" type="password" placeholder="请输入新资金密码" :rules="[{ required: true, message: '请输入新资金密码' }]" />
        <div class="security-form-actions">
          <van-button round block type="primary" native-type="submit" :loading="savingFundPassword">{{ overview?.fundPasswordSet ? '修改资金密码' : '设置资金密码' }}</van-button>
        </div>
      </van-form>
    </section>

    <section class="panel security-panel">
      <div class="section-title compact-title">
        <div>
          <h2>Google Auth</h2>
          <p>当前只维护可替换的二次验证边界，不伪造真实 TOTP 校验能力。</p>
        </div>
        <van-tag :type="overview?.googleAuthEnabled ? 'success' : 'default'">{{ overview?.googleAuthEnabled ? '已启用' : '未启用' }}</van-tag>
      </div>
      <van-form @submit="bindGoogleAuth">
        <van-field v-model="googleForm.secret" name="secret" label="密钥" placeholder="请输入 Google Auth 密钥" :rules="[{ required: true, message: '请输入 Google Auth 密钥' }]" />
        <van-field v-model="googleForm.verificationCode" name="verificationCode" label="验证码" placeholder="当前仅保存边界，验证码选填" />
        <div class="security-form-actions two-columns">
          <van-button round block type="primary" native-type="submit" :loading="savingGoogle">绑定 / 更新</van-button>
          <van-button round block plain type="danger" :disabled="!overview?.googleAuthEnabled" :loading="savingGoogle" @click="disableGoogleAuth">关闭</van-button>
        </div>
      </van-form>
    </section>

    <section class="panel security-panel">
      <div class="section-title compact-title">
        <div>
          <h2>Telegram</h2>
          <p>当前保存用户名或 Chat ID，后续 Bot 授权回调可替换该数据边界。</p>
        </div>
        <van-tag :type="overview?.telegramBound ? 'success' : 'default'">{{ overview?.telegramBound ? '已绑定' : '未绑定' }}</van-tag>
      </div>
      <van-form @submit="bindTelegram">
        <van-field v-model="telegramForm.username" name="username" label="用户名" placeholder="例如 @taskmall" />
        <van-field v-model="telegramForm.chatId" name="chatId" label="Chat ID" placeholder="请输入 Chat ID" />
        <div class="security-form-actions">
          <van-button round block type="primary" native-type="submit" :loading="savingTelegram">保存 Telegram</van-button>
        </div>
      </van-form>
    </section>

    <section class="panel security-panel">
      <div class="section-title compact-title">
        <div>
          <h2>最近登录日志</h2>
          <p>成功和失败登录都会记录来源，用于识别陌生设备和异常尝试。</p>
        </div>
        <van-button size="small" round type="primary" :loading="loading" @click="reload">刷新</van-button>
      </div>
      <div class="security-log-list">
        <div v-for="log in loginLogs" :key="log.id" class="security-log-card">
          <div>
            <strong>{{ log.success ? '登录成功' : '登录失败' }}</strong>
            <van-tag :type="log.success ? 'success' : 'danger'">{{ log.success ? 'SUCCESS' : log.failureReason ?? 'FAILED' }}</van-tag>
          </div>
          <p>{{ log.ipAddress || '未知 IP' }} · {{ log.userAgent || '未知设备' }}</p>
          <small>{{ dateTime(log.createdAt) }}</small>
        </div>
      </div>
      <van-empty v-if="!loginLogs.length" description="暂无登录日志" />
    </section>

    <section class="panel security-panel">
      <div class="section-title compact-title">
        <div>
          <h2>找回密码申请</h2>
          <p>找回申请需要后台审核，通过前不会改变当前登录密码。</p>
        </div>
      </div>
      <div class="security-log-list">
        <div v-for="request in passwordResetRequests" :key="request.id" class="security-log-card">
          <div>
            <strong>{{ resetStatusText(request.status) }}</strong>
            <van-tag :type="resetStatusTag(request.status)">{{ request.status }}</van-tag>
          </div>
          <p>{{ request.contact }} · {{ request.remark || '无补充说明' }}</p>
          <small>{{ dateTime(request.createdAt) }}</small>
          <small v-if="request.reviewRemark">审核备注：{{ request.reviewRemark }}</small>
        </div>
      </div>
      <van-empty v-if="!passwordResetRequests.length" description="暂无找回申请" />
    </section>

    <BottomNav />
  </main>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showConfirmDialog, showFailToast, showSuccessToast } from 'vant'
import { api, type AccountSecurityOverview, type LoginLogItem, type PasswordResetRequestItem, type PasswordResetStatus } from '../api'
import BottomNav from '../components/BottomNav.vue'

const router = useRouter()
const loading = ref(false)
const savingLoginPassword = ref(false)
const savingFundPassword = ref(false)
const savingGoogle = ref(false)
const savingTelegram = ref(false)
const overview = ref<AccountSecurityOverview | null>(null)
const loginLogs = ref<LoginLogItem[]>([])
const passwordResetRequests = ref<PasswordResetRequestItem[]>([])

const loginPasswordForm = reactive({
  oldPassword: '',
  newPassword: '',
})

const fundPasswordForm = reactive({
  oldFundPassword: '',
  newFundPassword: '',
})

const googleForm = reactive({
  secret: '',
  verificationCode: '',
})

const telegramForm = reactive({
  username: '',
  chatId: '',
})

// 安全页时间统一转换成本地展示；空值说明用户尚未维护该安全项。
const dateTime = (value?: string) => (value ? new Date(value).toLocaleString() : '未设置')

// 将找回申请状态转换成用户可读文案，避免直接让用户理解后端状态枚举。
const resetStatusText = (status: PasswordResetStatus) => {
  const map = {
    PENDING: '待后台审核',
    APPROVED: '已通过',
    REJECTED: '已驳回',
  }
  return map[status]
}

// 将找回申请状态映射成标签颜色，突出待审核和驳回结果。
const resetStatusTag = (status: PasswordResetStatus) => {
  const map = {
    PENDING: 'warning',
    APPROVED: 'success',
    REJECTED: 'danger',
  } as const
  return map[status]
}

// 刷新账号安全全量视图，概览、登录日志和找回申请必须来自同一后端账号边界。
const reload = async () => {
  try {
    loading.value = true
    const [nextOverview, nextLogs, nextRequests] = await Promise.all([
      api.accountSecurityOverview(),
      api.myLoginLogs(),
      api.myPasswordResetRequests(),
    ])
    overview.value = nextOverview
    loginLogs.value = nextLogs
    passwordResetRequests.value = nextRequests
    telegramForm.username = nextOverview.telegramUsername ?? ''
    telegramForm.chatId = nextOverview.telegramChatId ?? ''
  } finally {
    loading.value = false
  }
}

// 修改登录密码后清空输入框并刷新更新时间，避免旧密码继续留在页面状态中。
const changeLoginPassword = async () => {
  try {
    savingLoginPassword.value = true
    overview.value = await api.changeLoginPassword({
      oldPassword: loginPasswordForm.oldPassword,
      newPassword: loginPasswordForm.newPassword,
    })
    loginPasswordForm.oldPassword = ''
    loginPasswordForm.newPassword = ''
    showSuccessToast('登录密码已修改')
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '修改失败')
  } finally {
    savingLoginPassword.value = false
  }
}

// 设置或修改资金密码后刷新安全状态；提现冻结前会以服务端资金密码校验为准。
const setFundPassword = async () => {
  try {
    savingFundPassword.value = true
    overview.value = await api.setFundPassword({
      oldFundPassword: fundPasswordForm.oldFundPassword.trim() || undefined,
      newFundPassword: fundPasswordForm.newFundPassword,
    })
    fundPasswordForm.oldFundPassword = ''
    fundPasswordForm.newFundPassword = ''
    showSuccessToast('资金密码已保存')
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '保存失败')
  } finally {
    savingFundPassword.value = false
  }
}

// 绑定 Google Auth 只保存后续可替换的校验边界，不在前端承诺真实 TOTP 校验已接入。
const bindGoogleAuth = async () => {
  try {
    savingGoogle.value = true
    overview.value = await api.bindGoogleAuth({
      secret: googleForm.secret.trim(),
      verificationCode: googleForm.verificationCode.trim() || undefined,
    })
    googleForm.secret = ''
    googleForm.verificationCode = ''
    showSuccessToast('Google Auth 已保存')
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '保存失败')
  } finally {
    savingGoogle.value = false
  }
}

// 关闭 Google Auth 前做二次确认，关闭会清空当前密钥并影响后续二次校验接入边界。
const disableGoogleAuth = async () => {
  try {
    await showConfirmDialog({
      title: '关闭 Google Auth',
      message: '关闭后会清空当前 Google Auth 密钥，后续需要重新绑定。',
      confirmButtonText: '确认关闭',
      cancelButtonText: '取消',
    })
    savingGoogle.value = true
    overview.value = await api.disableGoogleAuth()
    showSuccessToast('Google Auth 已关闭')
  } catch (error) {
    if (error instanceof Error) {
      showFailToast(error.message)
    }
  } finally {
    savingGoogle.value = false
  }
}

// 保存 Telegram 标识，当前不调用外部 Bot，后续授权回调可替换这一保存动作。
const bindTelegram = async () => {
  try {
    savingTelegram.value = true
    overview.value = await api.bindTelegram({
      username: telegramForm.username.trim() || undefined,
      chatId: telegramForm.chatId.trim() || undefined,
    })
    showSuccessToast('Telegram 已保存')
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '保存失败')
  } finally {
    savingTelegram.value = false
  }
}

// 进入账号安全页时拉取最新安全状态，避免使用账户页缓存导致资金密码状态滞后。
onMounted(reload)
</script>
<template>
  <main class="app-shell with-nav">
    <van-nav-bar title="我的" fixed placeholder />

    <section class="profile-card">
      <div class="avatar">{{ accountInitial }}</div>
      <div>
        <h2>{{ session.profile?.account ?? '访客' }}</h2>
        <p>VIP{{ session.profile?.vipLevel ?? 0 }} · KYC {{ kycText(session.profile?.kycStatus ?? 'UNVERIFIED') }}</p>
        <small v-if="session.profile?.inviteCode">邀请码：{{ session.profile.inviteCode }}</small>
      </div>
    </section>

    <section class="panel kyc-panel">
      <div class="section-title">
        <div>
          <h2>实名认证</h2>
          <p>{{ kycDescription }}</p>
        </div>
        <van-tag :type="kycTag(session.profile?.kycStatus ?? 'UNVERIFIED')">{{ kycText(session.profile?.kycStatus ?? 'UNVERIFIED') }}</van-tag>
      </div>
      <div v-if="latestKyc" class="kyc-application-card">
        <span>最近申请</span>
        <strong>{{ latestKyc.realName }} · {{ documentTypeText(latestKyc.documentType) }}</strong>
        <small>提交时间：{{ dateTime(latestKyc.createdAt) }}</small>
        <small v-if="latestKyc.reviewRemark">审核备注：{{ latestKyc.reviewRemark }}</small>
      </div>
      <div class="invite-body">
        <van-button
          round
          block
          type="primary"
          :disabled="session.profile?.kycStatus === 'VERIFIED' || session.profile?.kycStatus === 'PENDING'"
          @click="openKycForm"
        >
          {{ session.profile?.kycStatus === 'REJECTED' ? '重新提交实名' : '提交实名材料' }}
        </van-button>
      </div>
    </section>

    <section class="panel invite-panel">
      <div class="section-title">
        <div>
          <h2>邀请好友</h2>
          <p>分享注册链接后，新用户注册会绑定为直属下级</p>
        </div>
        <van-button size="small" round type="primary" :loading="loadingTeam" @click="loadTeamOverview">刷新</van-button>
      </div>
      <div class="invite-body">
        <div class="invite-code-card">
          <span>我的邀请码</span>
          <strong>{{ currentInviteCode || '-' }}</strong>
        </div>
        <div class="invite-stats">
          <div>
            <span>直属下级</span>
            <strong>{{ teamOverview?.directCount ?? 0 }} 人</strong>
          </div>
          <div>
            <span>当前等级</span>
            <strong>VIP{{ session.profile?.vipLevel ?? 0 }}</strong>
          </div>
        </div>
        <van-button round block type="primary" :disabled="!inviteLink" @click="copyInviteLink">复制邀请链接</van-button>
        <van-button round block plain type="primary" :disabled="!currentInviteCode" @click="copyInviteCode">复制邀请码</van-button>
      </div>
    </section>

    <section class="panel team-panel">
      <div class="section-title">
        <div>
          <h2>团队列表</h2>
          <p>当前展示直属邀请成员</p>
        </div>
      </div>
      <van-cell v-for="member in teamOverview?.directMembers ?? []" :key="member.id">
        <template #title>
          <div class="team-account">
            <strong>{{ member.account }}</strong>
            <small>加入时间：{{ dateTime(member.joinedAt) }}</small>
          </div>
        </template>
        <template #value>
          <div class="vip-action">
            <van-tag type="primary">VIP{{ member.vipLevel }}</van-tag>
            <small>{{ member.status }}</small>
          </div>
        </template>
      </van-cell>
      <van-empty v-if="teamOverview && !teamOverview.directMembers.length" description="暂无直属下级" />
    </section>

    <section class="panel commission-panel">
      <div class="section-title">
        <div>
          <h2>邀请收益</h2>
          <p>下级完成任务后按当前 VIP 收益系数结算</p>
        </div>
        <van-button size="small" round type="primary" :loading="loadingCommissions" @click="loadCommissionRecords">刷新</van-button>
      </div>
      <van-cell v-for="record in commissionRecords" :key="record.id">
        <template #title>
          <div class="team-account">
            <strong>来自用户 #{{ record.sourceUserId }}</strong>
            <small>{{ record.sourceBizNo }} · {{ dateTime(record.createdAt) }}</small>
          </div>
        </template>
        <template #value>
          <div class="vip-action">
            <strong class="money">+{{ money(record.amount) }}</strong>
            <small>基数 {{ money(record.baseAmount) }} · {{ rate(record.rate) }}</small>
          </div>
        </template>
      </van-cell>
      <van-empty v-if="!commissionRecords.length" description="暂无邀请收益" />
    </section>

    <section class="panel vip-panel">
      <div class="section-title">
        <div>
          <h2>VIP 权益</h2>
          <p>升级后提高每日任务额度和收益系数</p>
        </div>
        <van-button size="small" round type="primary" :loading="loadingVip" @click="loadVipLevels">刷新</van-button>
      </div>

      <van-cell v-for="level in vipLevels" :key="level.id" :title="level.name" :label="`每日 ${level.dailyTaskLimit} 单 · 收益系数 ${rate(level.commissionRate)}`">
        <template #value>
          <div class="vip-action">
            <strong>{{ money(level.price) }} USDT</strong>
            <van-tag v-if="level.current" type="success">当前</van-tag>
            <van-button v-else size="small" round type="primary" :disabled="!level.purchasable" :loading="purchasingLevel === level.levelNo" @click="purchase(level)">
              升级
            </van-button>
          </div>
        </template>
      </van-cell>
      <van-empty v-if="!vipLevels.length" description="暂无 VIP 配置" />
    </section>

    <van-cell-group inset>
      <van-cell title="实名认证" value="提现前置审核" is-link @click="scrollToKyc" />
      <van-cell title="邀请好友" value="生成邀请链接" is-link @click="scrollToInvite" />
      <van-cell title="团队列表" value="查看下级" is-link @click="scrollToTeam" />
      <van-cell title="邀请收益" value="查看返佣" is-link @click="scrollToCommission" />
      <van-cell title="消息中心" value="站内信 / 公告" is-link to="/messages" />
      <van-cell title="VIP 升级" value="权益配置" is-link @click="scrollToVip" />
      <van-cell title="安全设置" value="登录密码 / 资金密码" is-link to="/account/security" />
    </van-cell-group>

    <div class="form-actions">
      <van-button round block plain type="danger" @click="onLogout">退出登录</van-button>
    </div>

    <van-popup v-model:show="showKycForm" round position="bottom">
      <section class="wallet-form">
        <h2>提交实名材料</h2>
        <p>实名审核通过后才能提交提现申请，请确保材料信息真实一致。</p>
        <van-form @submit="submitKyc">
          <van-field v-model="kycForm.realName" name="realName" label="真实姓名" placeholder="请输入真实姓名" :rules="[{ required: true, message: '请输入真实姓名' }]" />
          <van-field name="documentType" label="证件类型">
            <template #input>
              <van-radio-group v-model="kycForm.documentType" direction="horizontal">
                <van-radio name="ID_CARD">身份证</van-radio>
                <van-radio name="PASSPORT">护照</van-radio>
                <van-radio name="DRIVER_LICENSE">驾照</van-radio>
              </van-radio-group>
            </template>
          </van-field>
          <van-field v-model="kycForm.documentNo" name="documentNo" label="证件号码" placeholder="请输入证件号码" :rules="[{ required: true, message: '请输入证件号码' }]" />
          <van-field v-model="kycForm.frontImageUrl" name="frontImageUrl" label="正面图片" placeholder="请输入证件正面图片地址" :rules="[{ required: true, message: '请输入证件正面图片地址' }]" />
          <van-field v-model="kycForm.backImageUrl" name="backImageUrl" label="反面图片" placeholder="选填" />
          <van-field v-model="kycForm.holdImageUrl" name="holdImageUrl" label="手持图片" placeholder="选填" />
          <van-button block round type="primary" native-type="submit" :loading="submittingKyc">提交审核</van-button>
        </van-form>
      </section>
    </van-popup>

    <BottomNav />
  </main>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showConfirmDialog, showFailToast, showSuccessToast } from 'vant'
import { api, type CommissionRecord, type KycApplication, type KycDocumentType, type KycStatus, type TeamOverview, type VipLevel } from '../api'
import BottomNav from '../components/BottomNav.vue'
import { useSessionStore } from '../stores/session'

const router = useRouter()
const session = useSessionStore()
const vipLevels = ref<VipLevel[]>([])
const teamOverview = ref<TeamOverview | null>(null)
const commissionRecords = ref<CommissionRecord[]>([])
const latestKyc = ref<KycApplication | null>(null)
const loadingVip = ref(false)
const loadingTeam = ref(false)
const loadingCommissions = ref(false)
const showKycForm = ref(false)
const submittingKyc = ref(false)
const purchasingLevel = ref<number | null>(null)
const accountInitial = computed(() => session.profile?.account?.slice(0, 1).toUpperCase() ?? 'G')
const currentInviteCode = computed(() => teamOverview.value?.inviteCode ?? session.profile?.inviteCode ?? '')
const inviteLink = computed(() => {
  if (!currentInviteCode.value) {
    return ''
  }
  return `${window.location.origin}/register?inviteCode=${encodeURIComponent(currentInviteCode.value)}`
})

const kycForm = ref({
  realName: '',
  documentType: 'ID_CARD' as KycDocumentType,
  documentNo: '',
  frontImageUrl: '',
  backImageUrl: '',
  holdImageUrl: '',
})

// 实名说明随状态变化，用户能明确知道是否可提现以及下一步动作。
const kycDescription = computed(() => {
  const status = session.profile?.kycStatus ?? 'UNVERIFIED'
  const map = {
    UNVERIFIED: '提交实名材料后进入后台审核，审核通过后开放提现。',
    PENDING: '实名材料已提交，正在等待后台审核。',
    VERIFIED: '实名审核已通过，可正常提交提现申请。',
    REJECTED: '实名审核已驳回，请按备注修正材料后重新提交。',
  }
  return map[status]
})

// 统一展示 USDT 金额精度，VIP 扣款和钱包账变金额保持一致。
const money = (value: number) => Number(value).toFixed(8)

// 将后端收益系数转换为百分比，方便用户理解不同等级权益差异。
const rate = (value: number) => `${(Number(value) * 100).toFixed(2)}%`

// 统一展示团队成员加入时间，避免原始 ISO 时间影响移动端阅读。
const dateTime = (value: string) => new Date(value).toLocaleString()

// 将实名状态转换成用户可理解的中文，账户页和钱包页保持同一审核口径。
const kycText = (status: KycStatus) => {
  const map = {
    UNVERIFIED: '未实名',
    PENDING: '审核中',
    VERIFIED: '已通过',
    REJECTED: '已驳回',
  }
  return map[status]
}

// 将实名状态映射成移动端标签颜色，突出待审和驳回状态。
const kycTag = (status: KycStatus) => {
  const map = {
    UNVERIFIED: 'default',
    PENDING: 'warning',
    VERIFIED: 'success',
    REJECTED: 'danger',
  } as const
  return map[status]
}

// 将证件类型转换成用户可读文案，避免直接展示后端枚举。
const documentTypeText = (type: KycDocumentType) => {
  const map = {
    ID_CARD: '身份证',
    PASSPORT: '护照',
    DRIVER_LICENSE: '驾照',
  }
  return map[type]
}

// 退出登录时清理本地会话和内存态，防止下一个用户看到旧资料。
const onLogout = async () => {
  session.logout()
  await router.replace('/login')
}

// 读取 VIP 权益配置，登录用户会拿到当前等级和可购买状态。
const loadVipLevels = async () => {
  try {
    loadingVip.value = true
    vipLevels.value = await api.vipLevels()
  } finally {
    loadingVip.value = false
  }
}

// 读取邀请团队概览，邀请码、邀请链接和直属下级列表保持同一份后端口径。
const loadTeamOverview = async () => {
  try {
    loadingTeam.value = true
    teamOverview.value = await api.team()
  } finally {
    loadingTeam.value = false
  }
}

// 读取邀请返佣记录，前台以该记录核对下级任务产生的收益来源。
const loadCommissionRecords = async () => {
  try {
    loadingCommissions.value = true
    commissionRecords.value = await api.commissionRecords()
  } finally {
    loadingCommissions.value = false
  }
}

// 读取最新实名申请，账户页用它展示审核备注和最近材料提交时间。
const loadLatestKyc = async () => {
  latestKyc.value = await api.latestKycApplication()
}

// 打开实名表单时保留用户最近一次被驳回材料，降低重新提交时重复输入成本。
const openKycForm = () => {
  if (latestKyc.value && latestKyc.value.status === 'REJECTED') {
    kycForm.value = {
      realName: latestKyc.value.realName,
      documentType: latestKyc.value.documentType,
      documentNo: latestKyc.value.documentNo,
      frontImageUrl: latestKyc.value.frontImageUrl,
      backImageUrl: latestKyc.value.backImageUrl ?? '',
      holdImageUrl: latestKyc.value.holdImageUrl ?? '',
    }
  }
  showKycForm.value = true
}

// 提交实名材料后用户状态进入待审核，提现仍以审核通过后的用户状态作为最终准入。
const submitKyc = async () => {
  try {
    submittingKyc.value = true
    await api.submitKycApplication({
      realName: kycForm.value.realName.trim(),
      documentType: kycForm.value.documentType,
      documentNo: kycForm.value.documentNo.trim(),
      frontImageUrl: kycForm.value.frontImageUrl.trim(),
      backImageUrl: kycForm.value.backImageUrl.trim() || undefined,
      holdImageUrl: kycForm.value.holdImageUrl.trim() || undefined,
    })
    showSuccessToast('实名材料已提交')
    showKycForm.value = false
    await Promise.all([
      session.loadOverview(),
      loadLatestKyc(),
    ])
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '实名提交失败')
  } finally {
    submittingKyc.value = false
  }
}

// 复制邀请链接，链接中带邀请码，注册页会自动回填并提交给后端绑定上级。
const copyInviteLink = async () => {
  if (!inviteLink.value) {
    return
  }
  await navigator.clipboard.writeText(inviteLink.value)
  showSuccessToast('邀请链接已复制')
}

// 复制纯邀请码，兼容用户通过聊天工具手动发送邀请码的场景。
const copyInviteCode = async () => {
  if (!currentInviteCode.value) {
    return
  }
  await navigator.clipboard.writeText(currentInviteCode.value)
  showSuccessToast('邀请码已复制')
}

// 购买 VIP 前做二次确认，避免误触直接扣减用户可用余额。
const purchase = async (level: VipLevel) => {
  try {
    await showConfirmDialog({
      title: `升级到 ${level.name}`,
      message: `确认支付 ${money(level.price)} USDT 升级会员？`,
      confirmButtonText: '确认升级',
      cancelButtonText: '取消',
    })
    purchasingLevel.value = level.levelNo
    await api.purchaseVip({ levelNo: level.levelNo })
    showSuccessToast('升级成功')
    await Promise.all([
      session.loadOverview(),
      loadVipLevels(),
    ])
  } catch (error) {
    if (error instanceof Error) {
      showFailToast(error.message)
    }
  } finally {
    purchasingLevel.value = null
  }
}

// 账户菜单点击实名认证时定位到当前页实名模块。
const scrollToKyc = () => {
  document.querySelector('.kyc-panel')?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

// 账户菜单点击邀请好友时定位到当前页邀请模块。
const scrollToInvite = () => {
  document.querySelector('.invite-panel')?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

// 账户菜单点击团队列表时定位到当前页团队模块。
const scrollToTeam = () => {
  document.querySelector('.team-panel')?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

// 账户菜单点击邀请收益时定位到当前页返佣模块。
const scrollToCommission = () => {
  document.querySelector('.commission-panel')?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

// 账户菜单点击 VIP 升级时定位到当前页权益模块。
const scrollToVip = () => {
  document.querySelector('.vip-panel')?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

// 进入账户页时刷新用户资料、余额、团队、返佣和 VIP 配置，确保邀请统计和升级按钮状态准确。
onMounted(async () => {
  await Promise.all([
    session.loadOverview(),
    loadLatestKyc(),
    loadTeamOverview(),
    loadCommissionRecords(),
    loadVipLevels(),
  ])
})
</script>
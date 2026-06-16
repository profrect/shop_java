<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>实名审核</span>
        <el-button type="primary" :loading="loading" @click="loadApplications">刷新</el-button>
      </div>
    </template>

    <el-alert
      type="warning"
      show-icon
      :closable="false"
      title="实名审核结论会同步写入会员 KYC 状态，并作为提现风控的前置准入条件。"
    />

    <el-table :data="applications" border v-loading="loading" class="section-card">
      <el-table-column prop="id" label="申请ID" width="100" />
      <el-table-column prop="account" label="账号" min-width="140" />
      <el-table-column prop="realName" label="真实姓名" min-width="130" />
      <el-table-column label="证件类型" width="120">
        <template #default="{ row }">{{ documentTypeText(row.documentType) }}</template>
      </el-table-column>
      <el-table-column prop="documentNo" label="证件号码" min-width="180" show-overflow-tooltip />
      <el-table-column label="材料" min-width="240">
        <template #default="{ row }">
          <div class="kyc-links">
            <el-link type="primary" :href="row.frontImageUrl" target="_blank">正面</el-link>
            <el-link v-if="row.backImageUrl" type="primary" :href="row.backImageUrl" target="_blank">反面</el-link>
            <el-link v-if="row.holdImageUrl" type="primary" :href="row.holdImageUrl" target="_blank">手持</el-link>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="kycTag(row.status)">{{ kycText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="reviewRemark" label="审核备注" min-width="180" show-overflow-tooltip />
      <el-table-column prop="createdAt" label="提交时间" min-width="180" />
      <el-table-column prop="reviewedAt" label="审核时间" min-width="180" />
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button link type="success" :disabled="row.status !== 'PENDING'" @click="openReview(row, 'VERIFIED')">通过</el-button>
          <el-button link type="warning" :disabled="row.status !== 'PENDING'" @click="openReview(row, 'REJECTED')">驳回</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="reviewDialogVisible" :title="reviewStatus === 'VERIFIED' ? '通过实名申请' : '驳回实名申请'" width="520px">
      <el-form label-width="96px">
        <el-form-item label="申请账号">
          <el-input :model-value="reviewingApplication?.account ?? '-'" disabled />
        </el-form-item>
        <el-form-item label="审核备注">
          <el-input v-model="reviewRemark" type="textarea" :rows="4" maxlength="255" placeholder="通过可选填，驳回建议填写原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button :type="reviewStatus === 'VERIFIED' ? 'success' : 'warning'" :loading="reviewing" @click="submitReview">
          {{ reviewStatus === 'VERIFIED' ? '确认通过' : '确认驳回' }}
        </el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { onMounted, ref } from 'vue'
import { api, type KycApplication, type KycDocumentType, type KycStatus } from '../api'

const loading = ref(false)
const reviewing = ref(false)
const applications = ref<KycApplication[]>([])
const reviewDialogVisible = ref(false)
const reviewingApplication = ref<KycApplication | null>(null)
const reviewStatus = ref<KycStatus>('VERIFIED')
const reviewRemark = ref('')

// 将实名状态转换成审核人员可读文案，避免直接展示枚举值造成误判。
const kycText = (status: KycStatus) => {
  const map = {
    UNVERIFIED: '未实名',
    PENDING: '待审核',
    VERIFIED: '已通过',
    REJECTED: '已驳回',
  }
  return map[status]
}

// 将实名状态映射到标签颜色，突出待审核、通过和驳回差异。
const kycTag = (status: KycStatus) => {
  const map = {
    UNVERIFIED: 'info',
    PENDING: 'warning',
    VERIFIED: 'success',
    REJECTED: 'danger',
  } as const
  return map[status]
}

// 将证件类型转换成审核人员可读文案，便于核对不同材料规则。
const documentTypeText = (type: KycDocumentType) => {
  const map = {
    ID_CARD: '身份证',
    PASSPORT: '护照',
    DRIVER_LICENSE: '驾照',
  }
  return map[type]
}

// 读取实名申请列表，后台需要包含已审核记录以保留风控审计痕迹。
const loadApplications = async () => {
  try {
    loading.value = true
    applications.value = await api.adminKycApplications()
  } finally {
    loading.value = false
  }
}

// 打开审核弹窗，审核结论会在提交时同步更新用户实名状态。
const openReview = (application: KycApplication, status: KycStatus) => {
  reviewingApplication.value = application
  reviewStatus.value = status
  reviewRemark.value = ''
  reviewDialogVisible.value = true
}

// 提交审核结论。驳回建议填写备注，用户会在账户页看到原因并重新提交。
const submitReview = async () => {
  if (!reviewingApplication.value) {
    return
  }
  if (reviewStatus.value === 'REJECTED' && !reviewRemark.value.trim()) {
    ElMessage.warning('驳回时建议填写原因')
    return
  }

  try {
    reviewing.value = true
    await api.reviewKycApplication(reviewingApplication.value.id, {
      status: reviewStatus.value,
      remark: reviewRemark.value.trim() || undefined,
    })
    ElMessage.success(reviewStatus.value === 'VERIFIED' ? '实名已通过' : '实名已驳回')
    reviewDialogVisible.value = false
    await loadApplications()
  } finally {
    reviewing.value = false
  }
}

// 进入审核页立即读取最新申请，避免审核人员基于旧状态重复处理。
onMounted(loadApplications)
</script>
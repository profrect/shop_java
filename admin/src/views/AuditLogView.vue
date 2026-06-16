<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>操作日志</span>
        <el-button type="primary" :loading="loading" @click="loadLogs">刷新</el-button>
      </div>
    </template>

    <el-alert
      type="info"
      show-icon
      :closable="false"
      title="审计日志只记录后台管理请求元数据，不记录请求体，避免密码、证件号、钱包地址等敏感材料进入日志。"
    />

    <el-table :data="logs" border v-loading="loading" class="section-card">
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column prop="adminAccount" label="管理员" min-width="140" />
      <el-table-column prop="action" label="动作" min-width="180" />
      <el-table-column prop="method" label="方法" width="90" />
      <el-table-column prop="path" label="路径" min-width="260" show-overflow-tooltip />
      <el-table-column prop="queryString" label="查询参数" min-width="180" show-overflow-tooltip />
      <el-table-column label="结果" width="110">
        <template #default="{ row }">
          <el-tag :type="row.success ? 'success' : 'danger'">{{ row.statusCode }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="耗时" width="110">
        <template #default="{ row }">{{ row.durationMs }} ms</template>
      </el-table-column>
      <el-table-column prop="ipAddress" label="IP" min-width="140" />
      <el-table-column prop="createdAt" label="时间" min-width="180" />
      <el-table-column prop="userAgent" label="User-Agent" min-width="260" show-overflow-tooltip />
    </el-table>
  </el-card>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { api, type AdminOperationLog } from '../api'

const loading = ref(false)
const logs = ref<AdminOperationLog[]>([])

// 读取最近后台操作日志，审计页只展示后端返回的固定窗口，避免一次性加载过多历史数据。
const loadLogs = async () => {
  try {
    loading.value = true
    logs.value = await api.adminOperationLogs()
  } finally {
    loading.value = false
  }
}

// 进入审计页立即加载日志，方便管理员追踪最近审核、配置和资金管理动作。
onMounted(loadLogs)
</script>
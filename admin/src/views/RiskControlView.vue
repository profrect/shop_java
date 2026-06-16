<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>风控管理</span>
        <div>
          <el-button :loading="loading" @click="reload">刷新</el-button>
          <el-button type="primary" @click="openIpRuleDialog()">新增 IP 规则</el-button>
          <el-button type="success" @click="openRateRuleDialog()">新增限流规则</el-button>
          <el-button type="warning" @click="openCloudflareDialog()">新增 Cloudflare 规则</el-button>
        </div>
      </div>
    </template>

    <el-alert
      type="warning"
      show-icon
      :closable="false"
      title="本地风控先于第三方边界生效。Cloudflare 规则当前只保存本地配置和审计状态，不保存外部密钥，也不会调用真实 Cloudflare API。"
    />

    <div class="risk-metric-grid section-card">
      <el-card shadow="never" class="metric-card">
        <span>IP 规则</span>
        <strong>{{ overview.ipRuleCount }}</strong>
        <small>黑白名单，本地先执行</small>
      </el-card>
      <el-card shadow="never" class="metric-card">
        <span>限流规则</span>
        <strong>{{ overview.rateLimitRuleCount }}</strong>
        <small>Redis 可用时阻断，异常时降级记录</small>
      </el-card>
      <el-card shadow="never" class="metric-card">
        <span>敏感操作</span>
        <strong>{{ overview.sensitiveOperationRuleCount }}</strong>
        <small>资金密码与 Google Auth 边界</small>
      </el-card>
      <el-card shadow="never" class="metric-card">
        <span>风控事件</span>
        <strong>{{ overview.riskEventCount }}</strong>
        <small>最近展示 {{ events.length }} 条</small>
      </el-card>
    </div>

    <el-tabs v-model="activeTab" class="section-card">
      <el-tab-pane label="IP 黑白名单" name="ipRules">
        <el-table :data="ipRules" border v-loading="loading">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column label="类型" width="110">
            <template #default="{ row }">
              <el-tag :type="row.ruleType === 'ALLOW' ? 'success' : 'danger'">{{ ipRuleTypeText(row.ruleType) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="作用域" width="120">
            <template #default="{ row }">{{ scopeText(row.scope) }}</template>
          </el-table-column>
          <el-table-column prop="ipPattern" label="IP 表达式" min-width="180" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }"><el-tag :type="row.enabled ? 'success' : 'info'">{{ boolText(row.enabled) }}</el-tag></template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="220" show-overflow-tooltip />
          <el-table-column label="创建人" width="100">
            <template #default="{ row }">{{ row.createdBy ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="更新时间" min-width="180">
            <template #default="{ row }">{{ dateTime(row.updatedAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openIpRuleDialog(row)">编辑</el-button>
              <el-button link type="danger" @click="deleteIpRule(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="限流策略" name="rateRules">
        <el-table :data="rateRules" border v-loading="loading">
          <el-table-column prop="ruleCode" label="编码" min-width="160" />
          <el-table-column prop="name" label="名称" min-width="160" />
          <el-table-column prop="pathPattern" label="路径" min-width="220" />
          <el-table-column prop="methods" label="方法" min-width="150" />
          <el-table-column label="窗口/阈值" width="130">
            <template #default="{ row }">{{ row.windowSeconds }}s / {{ row.maxRequests }}</template>
          </el-table-column>
          <el-table-column prop="sortOrder" label="排序" width="90" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }"><el-tag :type="row.enabled ? 'success' : 'info'">{{ boolText(row.enabled) }}</el-tag></template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="220" show-overflow-tooltip />
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openRateRuleDialog(row)">编辑</el-button>
              <el-button link type="danger" @click="deleteRateRule(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="敏感操作" name="sensitiveRules">
        <el-table :data="sensitiveRules" border v-loading="loading">
          <el-table-column prop="operationCode" label="操作编码" min-width="190" />
          <el-table-column prop="name" label="名称" min-width="160" />
          <el-table-column label="资金密码" width="120">
            <template #default="{ row }"><el-tag :type="row.fundPasswordRequired ? 'warning' : 'info'">{{ boolText(row.fundPasswordRequired) }}</el-tag></template>
          </el-table-column>
          <el-table-column label="Google Auth" width="130">
            <template #default="{ row }"><el-tag :type="row.googleAuthRequired ? 'danger' : 'info'">{{ boolText(row.googleAuthRequired) }}</el-tag></template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }"><el-tag :type="row.enabled ? 'success' : 'info'">{{ boolText(row.enabled) }}</el-tag></template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="260" show-overflow-tooltip />
          <el-table-column label="更新时间" min-width="180">
            <template #default="{ row }">{{ dateTime(row.updatedAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openSensitiveDialog(row)">编辑</el-button>
              <el-button link type="danger" @click="deleteSensitiveRule(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="Cloudflare 边界" name="cloudflareRules">
        <el-table :data="cloudflareRules" border v-loading="loading">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column label="类型" width="110">
            <template #default="{ row }"><el-tag :type="row.ruleType === 'ALLOW' ? 'success' : 'danger'">{{ ipRuleTypeText(row.ruleType) }}</el-tag></template>
          </el-table-column>
          <el-table-column label="目标" min-width="220">
            <template #default="{ row }">{{ row.targetType }} · {{ row.targetValue }}</template>
          </el-table-column>
          <el-table-column label="启用" width="90">
            <template #default="{ row }"><el-tag :type="row.enabled ? 'success' : 'info'">{{ boolText(row.enabled) }}</el-tag></template>
          </el-table-column>
          <el-table-column label="同步边界" width="120">
            <template #default="{ row }"><el-tag :type="row.cloudflareSyncEnabled ? 'warning' : 'info'">{{ boolText(row.cloudflareSyncEnabled) }}</el-tag></template>
          </el-table-column>
          <el-table-column prop="externalRuleId" label="外部规则 ID" min-width="160" show-overflow-tooltip />
          <el-table-column prop="syncStatus" label="同步状态" min-width="140" />
          <el-table-column prop="remark" label="备注" min-width="220" show-overflow-tooltip />
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openCloudflareDialog(row)">编辑</el-button>
              <el-button link type="danger" @click="deleteCloudflareRule(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="上传策略" name="uploadPolicies">
        <div class="table-actions">
          <el-button type="primary" @click="openUploadPolicyDialog()">新增上传策略</el-button>
        </div>
        <el-table :data="uploadPolicies" border v-loading="loading">
          <el-table-column prop="policyCode" label="编码" min-width="160" />
          <el-table-column prop="name" label="名称" min-width="160" />
          <el-table-column label="大小" width="100">
            <template #default="{ row }">{{ row.maxFileSizeMb }} MB</template>
          </el-table-column>
          <el-table-column prop="allowedExtensions" label="扩展名" min-width="180" show-overflow-tooltip />
          <el-table-column prop="allowedMimeTypes" label="MIME" min-width="260" show-overflow-tooltip />
          <el-table-column label="状态" width="100">
            <template #default="{ row }"><el-tag :type="row.enabled ? 'success' : 'info'">{{ boolText(row.enabled) }}</el-tag></template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="220" show-overflow-tooltip />
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openUploadPolicyDialog(row)">编辑</el-button>
              <el-button link type="danger" @click="deleteUploadPolicy(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="风控事件" name="events">
        <el-table :data="events" border v-loading="loading">
          <el-table-column prop="id" label="ID" width="90" />
          <el-table-column label="类型" min-width="170">
            <template #default="{ row }">{{ eventTypeText(row.eventType) }}</template>
          </el-table-column>
          <el-table-column label="结论" width="100">
            <template #default="{ row }"><el-tag :type="row.decision === 'BLOCK' ? 'danger' : 'success'">{{ row.decision === 'BLOCK' ? '拦截' : '放行' }}</el-tag></template>
          </el-table-column>
          <el-table-column prop="ipAddress" label="IP" min-width="150" />
          <el-table-column label="用户" min-width="150">
            <template #default="{ row }">{{ row.account || row.userId || '-' }}</template>
          </el-table-column>
          <el-table-column label="请求" min-width="260" show-overflow-tooltip>
            <template #default="{ row }">{{ row.method || '-' }} {{ row.path || '-' }}</template>
          </el-table-column>
          <el-table-column prop="ruleCode" label="规则" min-width="150" />
          <el-table-column prop="message" label="说明" min-width="240" show-overflow-tooltip />
          <el-table-column label="时间" min-width="180">
            <template #default="{ row }">{{ dateTime(row.createdAt) }}</template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="ipRuleDialogVisible" :title="editingIpRule ? '编辑 IP 规则' : '新增 IP 规则'" width="560px">
      <el-form :model="ipRuleForm" label-width="110px">
        <el-form-item label="规则类型" required>
          <el-select v-model="ipRuleForm.ruleType">
            <el-option label="白名单" value="ALLOW" />
            <el-option label="黑名单" value="BLOCK" />
          </el-select>
        </el-form-item>
        <el-form-item label="作用域" required>
          <el-select v-model="ipRuleForm.scope">
            <el-option label="全站" value="ALL" />
            <el-option label="前台" value="FRONTEND" />
            <el-option label="后台" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item label="IP 表达式" required><el-input v-model="ipRuleForm.ipPattern" maxlength="128" placeholder="支持精确 IP、通配符、IPv4 CIDR" /></el-form-item>
        <el-form-item label="启用"><el-switch v-model="ipRuleForm.enabled" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="ipRuleForm.remark" type="textarea" :rows="3" maxlength="500" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="ipRuleDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveIpRule">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="rateRuleDialogVisible" :title="editingRateRule ? '编辑限流规则' : '新增限流规则'" width="640px">
      <el-form :model="rateRuleForm" label-width="120px">
        <el-form-item label="规则编码" required><el-input v-model="rateRuleForm.ruleCode" maxlength="64" /></el-form-item>
        <el-form-item label="名称" required><el-input v-model="rateRuleForm.name" maxlength="128" /></el-form-item>
        <el-form-item label="路径表达式" required><el-input v-model="rateRuleForm.pathPattern" maxlength="256" placeholder="例如 /auth/**、/wallet/withdraw-orders" /></el-form-item>
        <el-form-item label="方法" required><el-input v-model="rateRuleForm.methods" maxlength="128" placeholder="* 或 POST,PUT,DELETE" /></el-form-item>
        <el-form-item label="窗口秒数" required><el-input-number v-model="rateRuleForm.windowSeconds" :min="1" :precision="0" /></el-form-item>
        <el-form-item label="最大请求数" required><el-input-number v-model="rateRuleForm.maxRequests" :min="1" :precision="0" /></el-form-item>
        <el-form-item label="排序" required><el-input-number v-model="rateRuleForm.sortOrder" :min="0" :precision="0" :step="10" /></el-form-item>
        <el-form-item label="启用"><el-switch v-model="rateRuleForm.enabled" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="rateRuleForm.remark" type="textarea" :rows="3" maxlength="500" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rateRuleDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveRateRule">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="sensitiveDialogVisible" :title="editingSensitiveRule ? '编辑敏感操作' : '新增敏感操作'" width="620px">
      <el-form :model="sensitiveForm" label-width="130px">
        <el-form-item label="操作编码" required><el-input v-model="sensitiveForm.operationCode" maxlength="64" /></el-form-item>
        <el-form-item label="名称" required><el-input v-model="sensitiveForm.name" maxlength="128" /></el-form-item>
        <el-form-item label="校验要求">
          <el-checkbox v-model="sensitiveForm.fundPasswordRequired">要求资金密码已通过</el-checkbox>
          <el-checkbox v-model="sensitiveForm.googleAuthRequired">要求 Google Auth</el-checkbox>
        </el-form-item>
        <el-form-item label="启用"><el-switch v-model="sensitiveForm.enabled" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="sensitiveForm.remark" type="textarea" :rows="3" maxlength="500" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sensitiveDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveSensitiveRule">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="cloudflareDialogVisible" :title="editingCloudflareRule ? '编辑 Cloudflare 规则' : '新增 Cloudflare 规则'" width="620px">
      <el-form :model="cloudflareForm" label-width="130px">
        <el-form-item label="规则类型" required>
          <el-select v-model="cloudflareForm.ruleType">
            <el-option label="白名单" value="ALLOW" />
            <el-option label="黑名单" value="BLOCK" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标类型" required>
          <el-select v-model="cloudflareForm.targetType">
            <el-option label="IP" value="IP" />
            <el-option label="CIDR" value="CIDR" />
            <el-option label="国家" value="COUNTRY" />
            <el-option label="ASN" value="ASN" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标值" required><el-input v-model="cloudflareForm.targetValue" maxlength="128" /></el-form-item>
        <el-form-item label="状态">
          <el-checkbox v-model="cloudflareForm.enabled">本地启用</el-checkbox>
          <el-checkbox v-model="cloudflareForm.cloudflareSyncEnabled">允许后续同步</el-checkbox>
        </el-form-item>
        <el-form-item label="外部规则 ID"><el-input v-model="cloudflareForm.externalRuleId" maxlength="128" /></el-form-item>
        <el-form-item label="同步状态"><el-input v-model="cloudflareForm.syncStatus" maxlength="64" placeholder="LOCAL_ONLY" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="cloudflareForm.remark" type="textarea" :rows="3" maxlength="500" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="cloudflareDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveCloudflareRule">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="uploadPolicyDialogVisible" :title="editingUploadPolicy ? '编辑上传策略' : '新增上传策略'" width="660px">
      <el-form :model="uploadPolicyForm" label-width="130px">
        <el-form-item label="策略编码" required><el-input v-model="uploadPolicyForm.policyCode" maxlength="64" /></el-form-item>
        <el-form-item label="名称" required><el-input v-model="uploadPolicyForm.name" maxlength="128" /></el-form-item>
        <el-form-item label="最大大小 MB" required><el-input-number v-model="uploadPolicyForm.maxFileSizeMb" :min="1" :precision="0" /></el-form-item>
        <el-form-item label="允许扩展名" required><el-input v-model="uploadPolicyForm.allowedExtensions" maxlength="500" placeholder="jpg,jpeg,png,webp" /></el-form-item>
        <el-form-item label="允许 MIME" required><el-input v-model="uploadPolicyForm.allowedMimeTypes" maxlength="1000" placeholder="image/jpeg,image/png" /></el-form-item>
        <el-form-item label="启用"><el-switch v-model="uploadPolicyForm.enabled" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="uploadPolicyForm.remark" type="textarea" :rows="3" maxlength="500" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="uploadPolicyDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveUploadPolicy">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ElMessage, ElMessageBox } from 'element-plus'
import { reactive, ref, onMounted } from 'vue'
import {
  api,
  type CloudflareFirewallRuleItem,
  type CloudflareRuleType,
  type CloudflareTargetType,
  type RiskEventItem,
  type RiskIpRuleItem,
  type RiskIpRuleType,
  type RiskOverview,
  type RiskRateLimitRuleItem,
  type RiskScope,
  type SensitiveOperationRuleItem,
  type UploadSecurityPolicyItem,
} from '../api'

const emptyOverview: RiskOverview = {
  ipRuleCount: 0,
  rateLimitRuleCount: 0,
  sensitiveOperationRuleCount: 0,
  cloudflareRuleCount: 0,
  uploadPolicyCount: 0,
  riskEventCount: 0,
}

const activeTab = ref('ipRules')
const loading = ref(false)
const saving = ref(false)
const overview = reactive<RiskOverview>({ ...emptyOverview })
const ipRules = ref<RiskIpRuleItem[]>([])
const rateRules = ref<RiskRateLimitRuleItem[]>([])
const sensitiveRules = ref<SensitiveOperationRuleItem[]>([])
const cloudflareRules = ref<CloudflareFirewallRuleItem[]>([])
const uploadPolicies = ref<UploadSecurityPolicyItem[]>([])
const events = ref<RiskEventItem[]>([])

const ipRuleDialogVisible = ref(false)
const rateRuleDialogVisible = ref(false)
const sensitiveDialogVisible = ref(false)
const cloudflareDialogVisible = ref(false)
const uploadPolicyDialogVisible = ref(false)
const editingIpRule = ref<RiskIpRuleItem>()
const editingRateRule = ref<RiskRateLimitRuleItem>()
const editingSensitiveRule = ref<SensitiveOperationRuleItem>()
const editingCloudflareRule = ref<CloudflareFirewallRuleItem>()
const editingUploadPolicy = ref<UploadSecurityPolicyItem>()

const ipRuleForm = reactive({ ruleType: 'BLOCK' as RiskIpRuleType, scope: 'ALL' as RiskScope, ipPattern: '', enabled: true, remark: '' })
const rateRuleForm = reactive({ ruleCode: '', name: '', pathPattern: '', methods: 'POST', windowSeconds: 60, maxRequests: 60, enabled: true, sortOrder: 100, remark: '' })
const sensitiveForm = reactive({ operationCode: '', name: '', fundPasswordRequired: false, googleAuthRequired: false, enabled: true, remark: '' })
const cloudflareForm = reactive({ ruleType: 'BLOCK' as CloudflareRuleType, targetType: 'IP' as CloudflareTargetType, targetValue: '', enabled: true, cloudflareSyncEnabled: false, externalRuleId: '', syncStatus: 'LOCAL_ONLY', remark: '' })
const uploadPolicyForm = reactive({ policyCode: '', name: '', maxFileSizeMb: 5, allowedExtensions: 'jpg,jpeg,png,webp', allowedMimeTypes: 'image/jpeg,image/png,image/webp', enabled: true, remark: '' })

// 后台统一展示时间，空值表示该事件或配置尚无对应时间。
const dateTime = (value?: string) => (value ? new Date(value).toLocaleString() : '-')

// 布尔值转换为后台可读文案，避免表格直接暴露 true/false。
const boolText = (value: boolean) => (value ? '启用' : '停用')

// IP 和 Cloudflare 规则类型共用展示文案。
const ipRuleTypeText = (type: RiskIpRuleType | CloudflareRuleType) => (type === 'ALLOW' ? '白名单' : '黑名单')

// 风控作用域转换为后台可读文案。
const scopeText = (scope: RiskScope) => ({ ALL: '全站', FRONTEND: '前台', ADMIN: '后台' }[scope])

// 风控事件类型转换为后台可读文案，便于运维排查来源。
const eventTypeText = (type: string) => ({
  IP_RULE: 'IP 规则',
  RATE_LIMIT: '限流拦截',
  RATE_LIMIT_DEGRADED: '限流降级',
  CLOUDFLARE_SYNC: 'Cloudflare 同步',
  SENSITIVE_OPERATION: '敏感操作',
}[type] ?? type)

// 统一加载全部风控配置和最近事件，避免管理员基于局部旧数据判断策略。
const reload = async () => {
  try {
    loading.value = true
    const [overviewData, ipRuleData, rateRuleData, sensitiveRuleData, cloudflareRuleData, uploadPolicyData, eventData] = await Promise.all([
      api.riskOverview(),
      api.riskIpRules(),
      api.riskRateLimitRules(),
      api.sensitiveOperationRules(),
      api.cloudflareRules(),
      api.uploadSecurityPolicies(),
      api.riskEvents(),
    ])
    Object.assign(overview, overviewData)
    ipRules.value = ipRuleData
    rateRules.value = rateRuleData
    sensitiveRules.value = sensitiveRuleData
    cloudflareRules.value = cloudflareRuleData
    uploadPolicies.value = uploadPolicyData
    events.value = eventData
  } finally {
    loading.value = false
  }
}

// 打开 IP 规则弹窗。新增默认黑名单全站规则，编辑时带入原规则内容。
const openIpRuleDialog = (rule?: RiskIpRuleItem) => {
  editingIpRule.value = rule
  Object.assign(ipRuleForm, rule ? {
    ruleType: rule.ruleType,
    scope: rule.scope,
    ipPattern: rule.ipPattern,
    enabled: rule.enabled,
    remark: rule.remark ?? '',
  } : { ruleType: 'BLOCK', scope: 'ALL', ipPattern: '', enabled: true, remark: '' })
  ipRuleDialogVisible.value = true
}

// 保存 IP 规则。白名单优先于黑名单，规则只影响后续请求。
const saveIpRule = async () => {
  try {
    saving.value = true
    if (editingIpRule.value) {
      await api.updateRiskIpRule(editingIpRule.value.id, ipRuleForm)
    } else {
      await api.createRiskIpRule(ipRuleForm)
    }
    ElMessage.success('IP 规则已保存')
    ipRuleDialogVisible.value = false
    await reload()
  } finally {
    saving.value = false
  }
}

// 删除 IP 规则前要求确认，避免误删导致后台或前台保护失效。
const deleteIpRule = async (rule: RiskIpRuleItem) => {
  await ElMessageBox.confirm(`确认删除 IP 规则 ${rule.ipPattern}？`, '删除确认', { type: 'warning' })
  await api.deleteRiskIpRule(rule.id)
  ElMessage.success('IP 规则已删除')
  await reload()
}

// 打开限流规则弹窗。新增默认 POST 限流，编辑时带入原阈值。
const openRateRuleDialog = (rule?: RiskRateLimitRuleItem) => {
  editingRateRule.value = rule
  Object.assign(rateRuleForm, rule ? {
    ruleCode: rule.ruleCode,
    name: rule.name,
    pathPattern: rule.pathPattern,
    methods: rule.methods,
    windowSeconds: rule.windowSeconds,
    maxRequests: rule.maxRequests,
    enabled: rule.enabled,
    sortOrder: rule.sortOrder,
    remark: rule.remark ?? '',
  } : { ruleCode: '', name: '', pathPattern: '', methods: 'POST', windowSeconds: 60, maxRequests: 60, enabled: true, sortOrder: 100, remark: '' })
  rateRuleDialogVisible.value = true
}

// 保存限流规则。Redis 可用时按窗口拦截，Redis 异常时后端会记录降级事件并放行。
const saveRateRule = async () => {
  try {
    saving.value = true
    if (editingRateRule.value) {
      await api.updateRiskRateLimitRule(editingRateRule.value.id, rateRuleForm)
    } else {
      await api.createRiskRateLimitRule(rateRuleForm)
    }
    ElMessage.success('限流规则已保存')
    rateRuleDialogVisible.value = false
    await reload()
  } finally {
    saving.value = false
  }
}

// 删除限流规则前要求确认，历史 Redis 计数会按窗口自然过期。
const deleteRateRule = async (rule: RiskRateLimitRuleItem) => {
  await ElMessageBox.confirm(`确认删除限流规则 ${rule.ruleCode}？`, '删除确认', { type: 'warning' })
  await api.deleteRiskRateLimitRule(rule.id)
  ElMessage.success('限流规则已删除')
  await reload()
}

// 打开敏感操作弹窗。该规则只调整二次校验策略，不替代原资金密码链路。
const openSensitiveDialog = (rule?: SensitiveOperationRuleItem) => {
  editingSensitiveRule.value = rule
  Object.assign(sensitiveForm, rule ? {
    operationCode: rule.operationCode,
    name: rule.name,
    fundPasswordRequired: rule.fundPasswordRequired,
    googleAuthRequired: rule.googleAuthRequired,
    enabled: rule.enabled,
    remark: rule.remark ?? '',
  } : { operationCode: '', name: '', fundPasswordRequired: false, googleAuthRequired: false, enabled: true, remark: '' })
  sensitiveDialogVisible.value = true
}

// 保存敏感操作规则。启用 Google Auth 且真实适配未接入时，后端会保守阻断对应操作。
const saveSensitiveRule = async () => {
  try {
    saving.value = true
    if (editingSensitiveRule.value) {
      await api.updateSensitiveOperationRule(editingSensitiveRule.value.id, sensitiveForm)
    } else {
      await api.createSensitiveOperationRule(sensitiveForm)
    }
    ElMessage.success('敏感操作规则已保存')
    sensitiveDialogVisible.value = false
    await reload()
  } finally {
    saving.value = false
  }
}

// 删除敏感操作规则后，业务会回到现有硬编码安全校验兜底。
const deleteSensitiveRule = async (rule: SensitiveOperationRuleItem) => {
  await ElMessageBox.confirm(`确认删除敏感操作规则 ${rule.operationCode}？`, '删除确认', { type: 'warning' })
  await api.deleteSensitiveOperationRule(rule.id)
  ElMessage.success('敏感操作规则已删除')
  await reload()
}

// 打开 Cloudflare 规则弹窗。当前只保存本地配置，不触发任何外部 API。
const openCloudflareDialog = (rule?: CloudflareFirewallRuleItem) => {
  editingCloudflareRule.value = rule
  Object.assign(cloudflareForm, rule ? {
    ruleType: rule.ruleType,
    targetType: rule.targetType,
    targetValue: rule.targetValue,
    enabled: rule.enabled,
    cloudflareSyncEnabled: rule.cloudflareSyncEnabled,
    externalRuleId: rule.externalRuleId ?? '',
    syncStatus: rule.syncStatus,
    remark: rule.remark ?? '',
  } : { ruleType: 'BLOCK', targetType: 'IP', targetValue: '', enabled: true, cloudflareSyncEnabled: false, externalRuleId: '', syncStatus: 'LOCAL_ONLY', remark: '' })
  cloudflareDialogVisible.value = true
}

// 保存 Cloudflare 规则。保存动作只落库，不写外部密钥，不调用第三方服务。
const saveCloudflareRule = async () => {
  try {
    saving.value = true
    if (editingCloudflareRule.value) {
      await api.updateCloudflareRule(editingCloudflareRule.value.id, cloudflareForm)
    } else {
      await api.createCloudflareRule(cloudflareForm)
    }
    ElMessage.success('Cloudflare 规则已保存')
    cloudflareDialogVisible.value = false
    await reload()
  } finally {
    saving.value = false
  }
}

// 删除 Cloudflare 本地规则不影响外部服务，仍要求确认避免丢失审计配置。
const deleteCloudflareRule = async (rule: CloudflareFirewallRuleItem) => {
  await ElMessageBox.confirm(`确认删除 Cloudflare 规则 ${rule.targetValue}？`, '删除确认', { type: 'warning' })
  await api.deleteCloudflareRule(rule.id)
  ElMessage.success('Cloudflare 规则已删除')
  await reload()
}

// 打开上传策略弹窗。当前项目多为 URL 保存，策略用于后续二进制上传统一校验。
const openUploadPolicyDialog = (policy?: UploadSecurityPolicyItem) => {
  editingUploadPolicy.value = policy
  Object.assign(uploadPolicyForm, policy ? {
    policyCode: policy.policyCode,
    name: policy.name,
    maxFileSizeMb: policy.maxFileSizeMb,
    allowedExtensions: policy.allowedExtensions,
    allowedMimeTypes: policy.allowedMimeTypes,
    enabled: policy.enabled,
    remark: policy.remark ?? '',
  } : { policyCode: '', name: '', maxFileSizeMb: 5, allowedExtensions: 'jpg,jpeg,png,webp', allowedMimeTypes: 'image/jpeg,image/png,image/webp', enabled: true, remark: '' })
  uploadPolicyDialogVisible.value = true
}

// 保存上传策略。策略只影响后续上传校验，不回改已经保存的业务 URL。
const saveUploadPolicy = async () => {
  try {
    saving.value = true
    if (editingUploadPolicy.value) {
      await api.updateUploadSecurityPolicy(editingUploadPolicy.value.id, uploadPolicyForm)
    } else {
      await api.createUploadSecurityPolicy(uploadPolicyForm)
    }
    ElMessage.success('上传策略已保存')
    uploadPolicyDialogVisible.value = false
    await reload()
  } finally {
    saving.value = false
  }
}

// 删除上传策略前确认，避免后续上传入口引用不存在的策略编码。
const deleteUploadPolicy = async (policy: UploadSecurityPolicyItem) => {
  await ElMessageBox.confirm(`确认删除上传策略 ${policy.policyCode}？`, '删除确认', { type: 'warning' })
  await api.deleteUploadSecurityPolicy(policy.id)
  ElMessage.success('上传策略已删除')
  await reload()
}

// 页面进入时加载风控配置，避免管理员基于旧规则操作。
onMounted(reload)
</script>

<style scoped>
.risk-metric-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.table-actions {
  margin-bottom: 12px;
  display: flex;
  justify-content: flex-end;
}
</style>
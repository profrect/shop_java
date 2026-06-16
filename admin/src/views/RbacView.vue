<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>权限管理</span>
        <div>
          <el-button :loading="loading" @click="loadAll">刷新</el-button>
          <el-button type="primary" v-if="canWriteRbac" @click="openCreateRole">新增角色</el-button>
        </div>
      </div>
    </template>

    <el-alert
      type="warning"
      show-icon
      :closable="false"
      title="后台 RBAC 只细分管理员内部菜单和接口权限；users.role = ADMIN 仍是后台硬边界，普通会员即使被误分配权限点也不能进入后台。"
    />

    <el-tabs v-model="activeTab" class="section-card">
      <el-tab-pane label="角色权限" name="roles">
        <el-table :data="roles" border v-loading="loading">
          <el-table-column prop="name" label="角色名称" min-width="140" />
          <el-table-column prop="code" label="角色编码" min-width="160" />
          <el-table-column prop="description" label="说明" min-width="220" show-overflow-tooltip />
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="类型" width="110">
            <template #default="{ row }">
              <el-tag :type="row.builtIn ? 'warning' : 'info'">{{ row.builtIn ? '内置' : '自定义' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="权限范围" min-width="260">
            <template #default="{ row }">
              <el-space wrap>
                <el-tag v-for="module in roleModules(row)" :key="module" type="primary">{{ module }}</el-tag>
                <el-tag v-if="!row.permissionIds.length" type="danger">未授权</el-tag>
              </el-space>
            </template>
          </el-table-column>
          <el-table-column prop="updatedAt" label="更新时间" min-width="180" />
          <el-table-column v-if="canWriteRbac" label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openEditRole(row)">编辑</el-button>
              <el-button v-if="!row.builtIn" link type="danger" @click="deleteRole(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="管理员分配" name="assignments">
        <el-table :data="adminMembers" border v-loading="loading">
          <el-table-column prop="userId" label="管理员ID" width="120" />
          <el-table-column prop="account" label="账号" min-width="160" />
          <el-table-column label="当前角色" min-width="240">
            <template #default="{ row }">
              <el-space wrap>
                <el-tag v-for="roleName in assignedRoleNames(row)" :key="roleName" type="primary">{{ roleName }}</el-tag>
                <el-tag v-if="!row.roleIds.length" type="danger">未分配</el-tag>
              </el-space>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'danger'">{{ row.status === 'ACTIVE' ? '正常' : '禁用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建时间" min-width="180" />
          <el-table-column v-if="canWriteRbac" label="操作" width="160" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openAssignRoles(row)">分配角色</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="权限点目录" name="permissions">
        <div v-for="group in permissionGroups" :key="group.module" class="permission-group">
          <div class="permission-group-title">{{ group.module }}</div>
          <el-table :data="group.permissions" border>
            <el-table-column prop="name" label="权限名称" min-width="160" />
            <el-table-column prop="code" label="权限编码" min-width="180" />
            <el-table-column prop="methods" label="方法" width="140" />
            <el-table-column prop="pathPattern" label="接口范围" min-width="220" />
            <el-table-column prop="menuPath" label="菜单入口" min-width="180" />
          </el-table>
        </div>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="roleDialogVisible" :title="editingRole ? '编辑后台角色' : '新增后台角色'" width="760px">
      <el-form :model="roleForm" label-width="100px">
        <el-form-item label="角色编码" required>
          <el-input v-model="roleForm.code" maxlength="64" :disabled="Boolean(editingRole?.builtIn)" placeholder="例如 OPERATIONS_MANAGER" />
        </el-form-item>
        <el-form-item label="角色名称" required>
          <el-input v-model="roleForm.name" maxlength="64" />
        </el-form-item>
        <el-form-item label="角色说明">
          <el-input v-model="roleForm.description" maxlength="255" />
        </el-form-item>
        <el-form-item label="状态" required>
          <el-switch v-model="roleForm.enabled" active-text="启用" inactive-text="停用" />
        </el-form-item>
        <el-form-item label="权限点" required>
          <div class="permission-picker">
            <div v-for="group in permissionGroups" :key="group.module" class="permission-picker-group">
              <div class="permission-group-title">{{ group.module }}</div>
              <el-checkbox-group v-model="roleForm.permissionIds">
                <el-space wrap>
                  <el-checkbox v-for="permission in group.permissions" :key="permission.id" :label="permission.id">
                    {{ permission.name }}
                  </el-checkbox>
                </el-space>
              </el-checkbox-group>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveRole">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="assignDialogVisible" title="分配管理员角色" width="560px">
      <el-alert
        v-if="assigningMember"
        type="info"
        show-icon
        :closable="false"
        :title="`正在为管理员 ${assigningMember.account} 分配后台内部角色；角色变更后会影响下一次权限刷新和接口访问。`"
      />
      <el-checkbox-group v-model="assignRoleIds" class="assign-role-list">
        <el-space direction="vertical" alignment="flex-start">
          <el-checkbox v-for="role in enabledRoles" :key="role.id" :label="role.id">
            {{ role.name }}（{{ role.code }}）
          </el-checkbox>
        </el-space>
      </el-checkbox-group>
      <template #footer>
        <el-button @click="assignDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="savingAssignment" @click="saveAssignment">保存分配</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ElMessage, ElMessageBox } from 'element-plus'
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import {
  api,
  type AdminPermission,
  type AdminRbacRole,
  type AdminUserRoleCandidate,
  type SaveAdminRolePayload,
} from '../api'
import { useAdminStore } from '../stores/admin'

const route = useRoute()
const admin = useAdminStore()
const activeTab = ref('roles')
const loading = ref(false)
const saving = ref(false)
const savingAssignment = ref(false)
const permissions = ref<AdminPermission[]>([])
const roles = ref<AdminRbacRole[]>([])
const members = ref<AdminUserRoleCandidate[]>([])
const roleDialogVisible = ref(false)
const assignDialogVisible = ref(false)
const editingRole = ref<AdminRbacRole | null>(null)
const assigningMember = ref<AdminUserRoleCandidate | null>(null)
const assignRoleIds = ref<number[]>([])

const roleForm = reactive<SaveAdminRolePayload>({
  code: '',
  name: '',
  description: '',
  enabled: true,
  permissionIds: [],
})

const permissionMap = computed(() => new Map(permissions.value.map(permission => [permission.id, permission])))
const roleMap = computed(() => new Map(roles.value.map(role => [role.id, role])))
const canWriteRbac = computed(() => admin.hasPermission('rbac:write'))
const adminMembers = computed(() => members.value)
const enabledRoles = computed(() => roles.value.filter(role => role.enabled))
const permissionGroups = computed(() => {
  const map = new Map<string, AdminPermission[]>()
  permissions.value.forEach(permission => {
    const group = map.get(permission.module) ?? []
    group.push(permission)
    map.set(permission.module, group)
  })
  return Array.from(map.entries()).map(([module, groupPermissions]) => ({ module, permissions: groupPermissions }))
})

// 按角色已绑定权限反推模块范围，表格只展示模块摘要，避免权限点过多导致角色列表不可读。
const roleModules = (role: AdminRbacRole) => {
  const modules = role.permissionIds
    .map(permissionId => permissionMap.value.get(permissionId)?.module)
    .filter((module): module is string => Boolean(module))
  return Array.from(new Set(modules))
}

// 将管理员已分配角色 ID 转换成角色名称，方便快速判断账号当前权限范围。
const assignedRoleNames = (member: AdminUserRoleCandidate) => {
  return member.roleIds
    .map(roleId => roleMap.value.get(roleId)?.name)
    .filter((name): name is string => Boolean(name))
}

// 同时读取角色、权限点和管理员列表，保证角色配置和分配弹窗基于同一批后端数据。
const loadAll = async () => {
  try {
    loading.value = true
    const [permissionList, roleList, memberList] = await Promise.all([
      api.adminPermissions(),
      api.adminRbacRoles(),
      api.adminRbacUsers(),
    ])
    permissions.value = permissionList
    roles.value = roleList
    members.value = memberList
  } finally {
    loading.value = false
  }
}

// 打开新增角色弹窗时清空授权范围，避免复用上一次编辑时的权限点。
const openCreateRole = () => {
  if (!canWriteRbac.value) {
    ElMessage.warning('当前管理员没有角色维护权限')
    return
  }
  editingRole.value = null
  Object.assign(roleForm, {
    code: '',
    name: '',
    description: '',
    enabled: true,
    permissionIds: [],
  })
  roleDialogVisible.value = true
}

// 打开编辑角色弹窗时复制角色当前权限，保存前不会污染表格中的原始角色数据。
const openEditRole = (role: AdminRbacRole) => {
  if (!canWriteRbac.value) {
    ElMessage.warning('当前管理员没有角色维护权限')
    return
  }
  editingRole.value = role
  Object.assign(roleForm, {
    code: role.code,
    name: role.name,
    description: role.description ?? '',
    enabled: role.enabled,
    permissionIds: [...role.permissionIds],
  })
  roleDialogVisible.value = true
}

// 构造角色保存参数，前端只做必要轻校验，最终安全边界仍由后端 RBAC 服务兜底。
const buildRolePayload = (): SaveAdminRolePayload | null => {
  if (!roleForm.code.trim() || !roleForm.name.trim()) {
    ElMessage.warning('请输入角色编码和角色名称')
    return null
  }
  if (!roleForm.permissionIds.length) {
    ElMessage.warning('请至少选择一个权限点')
    return null
  }
  return {
    code: roleForm.code.trim(),
    name: roleForm.name.trim(),
    description: roleForm.description?.trim() || undefined,
    enabled: roleForm.enabled,
    permissionIds: [...new Set(roleForm.permissionIds)],
  }
}

// 保存角色时整体替换权限点，避免旧授权残留导致管理员继续拥有已取消的接口权限。
const saveRole = async () => {
  if (!canWriteRbac.value) {
    ElMessage.warning('当前管理员没有角色维护权限')
    return
  }
  const payload = buildRolePayload()
  if (!payload) {
    return
  }
  try {
    saving.value = true
    if (editingRole.value) {
      await api.updateAdminRole(editingRole.value.id, payload)
      ElMessage.success('后台角色已更新')
    } else {
      await api.createAdminRole(payload)
      ElMessage.success('后台角色已创建')
    }
    roleDialogVisible.value = false
    await loadAll()
    await admin.loadAccess()
  } finally {
    saving.value = false
  }
}

// 删除角色前二次确认。删除会同时清理用户绑定关系，避免孤儿授权影响后续权限判断。
const deleteRole = async (role: AdminRbacRole) => {
  if (!canWriteRbac.value) {
    ElMessage.warning('当前管理员没有角色维护权限')
    return
  }
  await ElMessageBox.confirm(`确认删除后台角色 ${role.name}？`, '删除角色确认', {
    confirmButtonText: '删除',
    cancelButtonText: '取消',
    type: 'warning',
  })
  await api.deleteAdminRole(role.id)
  ElMessage.success('后台角色已删除')
  await loadAll()
  await admin.loadAccess()
}

// 打开管理员角色分配弹窗时从后端读取最新绑定关系，避免基于旧缓存覆盖其他管理员刚做的调整。
const openAssignRoles = async (member: AdminUserRoleCandidate) => {
  if (!canWriteRbac.value) {
    ElMessage.warning('当前管理员没有角色分配权限')
    return
  }
  assigningMember.value = member
  const assignment = await api.adminUserRoleAssignment(member.userId)
  assignRoleIds.value = assignment.roleIds
  assignDialogVisible.value = true
}

// 保存管理员角色分配时整体替换角色列表，普通会员授权会被后端拒绝，前端只展示 ADMIN 用户作为第一层防误操作。
const saveAssignment = async () => {
  if (!canWriteRbac.value) {
    ElMessage.warning('当前管理员没有角色分配权限')
    return
  }
  if (!assigningMember.value) {
    return
  }
  if (!assignRoleIds.value.length) {
    ElMessage.warning('请至少选择一个后台角色')
    return
  }
  try {
    savingAssignment.value = true
    await api.assignAdminUserRoles(assigningMember.value.userId, { roleIds: [...new Set(assignRoleIds.value)] })
    ElMessage.success('管理员角色已更新')
    assignDialogVisible.value = false
    await loadAll()
    await admin.loadAccess()
  } finally {
    savingAssignment.value = false
  }
}

// 从会员管理页带 userId 进入时自动切到分配页并打开弹窗，形成会员列表到权限分配的闭环。
const openAssignmentFromQuery = async () => {
  const userId = Number(route.query.userId)
  if (!Number.isFinite(userId) || userId <= 0) {
    return
  }
  const member = adminMembers.value.find(item => item.userId === userId)
  if (!member) {
    return
  }
  activeTab.value = 'assignments'
  await openAssignRoles(member)
}

// 进入权限管理页立即加载当前 RBAC 模型，确保角色授权和管理员分配使用真实后端数据。
onMounted(async () => {
  await loadAll()
  await openAssignmentFromQuery()
})
</script>
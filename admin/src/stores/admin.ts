import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { api, type AdminAccess, type UserRole } from '../api'

export const useAdminStore = defineStore('admin', () => {
  const collapsed = ref(false)
  const token = ref(localStorage.getItem('task_mall_admin_token') ?? '')
  const account = ref(localStorage.getItem('task_mall_admin_account') ?? '')
  const role = ref<UserRole | ''>((localStorage.getItem('task_mall_admin_role') as UserRole | null) ?? '')
  const permissionCodes = ref<string[]>(JSON.parse(localStorage.getItem('task_mall_admin_permissions') ?? '[]'))
  const menuPaths = ref<string[]>(JSON.parse(localStorage.getItem('task_mall_admin_menus') ?? '[]'))

  const isLoggedIn = computed(() => Boolean(token.value) && role.value === 'ADMIN')

  // 切换侧边栏折叠状态，后续后台导航扩展时保持布局状态集中管理。
  const toggleCollapsed = () => {
    collapsed.value = !collapsed.value
  }

  // 判断当前管理员是否拥有指定菜单。未加载权限时先按隐藏处理，避免越权菜单短暂闪现。
  const canSeeMenu = (path: string) => menuPaths.value.includes(path)

  // 判断当前管理员是否拥有指定权限点，页面按钮可用它控制敏感操作入口。
  const hasPermission = (code: string) => permissionCodes.value.includes(code)

  // 写入当前管理员权限缓存，刷新页面后可先恢复菜单，再由后端权限接口校准。
  const saveAccess = (access: AdminAccess) => {
    permissionCodes.value = access.permissionCodes
    menuPaths.value = access.menuPaths
    localStorage.setItem('task_mall_admin_permissions', JSON.stringify(access.permissionCodes))
    localStorage.setItem('task_mall_admin_menus', JSON.stringify(access.menuPaths))
  }

  // 登录后立即拉取后台内部权限，菜单显示和接口访问都以服务端 RBAC 结果为准。
  const loadAccess = async () => {
    if (!isLoggedIn.value) {
      return
    }
    const access = await api.adminAccess()
    saveAccess(access)
  }

  // 后台登录必须拿到 ADMIN 角色。即使后端异常返回了非管理员身份，前端也会立刻拒绝写入会话。
  const login = async (payload: { account: string; password: string }) => {
    const auth = await api.login(payload)
    if (auth.role !== 'ADMIN') {
      throw new Error('当前账号没有后台权限')
    }
    token.value = auth.token
    account.value = auth.account
    role.value = auth.role
    localStorage.setItem('task_mall_admin_token', auth.token)
    localStorage.setItem('task_mall_admin_account', auth.account)
    localStorage.setItem('task_mall_admin_role', auth.role)
    await loadAccess()
  }

  // 退出时清除 token、账号、角色和 RBAC 缓存，避免旧权限影响下一位管理员。
  const logout = () => {
    token.value = ''
    account.value = ''
    role.value = ''
    permissionCodes.value = []
    menuPaths.value = []
    localStorage.removeItem('task_mall_admin_token')
    localStorage.removeItem('task_mall_admin_account')
    localStorage.removeItem('task_mall_admin_role')
    localStorage.removeItem('task_mall_admin_permissions')
    localStorage.removeItem('task_mall_admin_menus')
  }

  return {
    collapsed,
    token,
    account,
    role,
    permissionCodes,
    menuPaths,
    isLoggedIn,
    toggleCollapsed,
    canSeeMenu,
    hasPermission,
    loadAccess,
    login,
    logout,
  }
})
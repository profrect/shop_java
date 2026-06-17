<template>
  <el-container class="admin-shell">
    <el-aside width="220px" class="sidebar">
      <div class="brand">Task Mall Admin</div>
      <el-menu router :default-active="activeMenu" background-color="#111827" text-color="#cbd5e1" active-text-color="#fff">
        <el-menu-item v-for="item in visibleMenus" :key="item.routePath" :index="item.routePath">{{ item.title }}</el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="topbar">
        <div>
          <strong>{{ route.meta.title ?? '控制台' }}</strong>
          <span>Java 21 · Spring Boot 3.5.14 · Redis</span>
        </div>
        <div class="topbar-actions">
          <el-tag type="success">管理员</el-tag>
          <span>{{ admin.account || 'admin' }}</span>
          <el-button text type="danger" @click="onLogout">退出</el-button>
        </div>
      </el-header>
      <el-main>
        <RouterView />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAdminStore } from '../stores/admin'

const route = useRoute()
const router = useRouter()
const admin = useAdminStore()

const menus = [
  { routePath: '/', menuPath: '/admin/', title: '控制台' },
  { routePath: '/members', menuPath: '/admin/members', title: '会员管理' },
  { routePath: '/member-ops', menuPath: '/admin/member-ops', title: '会员运营' },
  { routePath: '/kyc-reviews', menuPath: '/admin/kyc-reviews', title: '实名审核' },
  { routePath: '/orders', menuPath: '/admin/orders', title: '账单管理' },
  { routePath: '/tasks', menuPath: '/admin/tasks', title: '任务配置' },
  { routePath: '/task-center', menuPath: '/admin/task-center', title: '任务中心' },
  { routePath: '/investments', menuPath: '/admin/investments', title: '投资项目' },
  { routePath: '/payments', menuPath: '/admin/payments', title: '支付与归集' },
  { routePath: '/risk-controls', menuPath: '/admin/risk-controls', title: '风控管理' },
  { routePath: '/share-tasks', menuPath: '/admin/share-tasks', title: '分享任务' },
  { routePath: '/lottery', menuPath: '/admin/lottery', title: '抽奖管理' },
  { routePath: '/rankings', menuPath: '/admin/rankings', title: '排行榜管理' },
  { routePath: '/notifications', menuPath: '/admin/notifications', title: '消息通知' },
  { routePath: '/account-security', menuPath: '/admin/account-security', title: '账号安全' },
  { routePath: '/i18n', menuPath: '/admin/i18n', title: '多语言管理' },
  { routePath: '/vip-levels', menuPath: '/admin/vip-levels', title: 'VIP 配置' },
  { routePath: '/contents', menuPath: '/admin/contents', title: '内容管理' },
  { routePath: '/bots', menuPath: '/admin/bots', title: '机器人配置' },
  { routePath: '/checkins', menuPath: '/admin/checkins', title: '签到管理' },
  { routePath: '/audit-logs', menuPath: '/admin/audit-logs', title: '操作日志' },
  { routePath: '/reports', menuPath: '/admin/reports', title: '报表管理' },
  { routePath: '/rbac', menuPath: '/admin/rbac', title: '权限管理' },
]

const activeMenu = computed(() => route.path)

// 后台菜单只展示服务端 RBAC 返回的可见入口，避免无权限菜单暴露给低权限管理员。
const visibleMenus = computed(() => menus.filter(item => admin.canSeeMenu(item.menuPath)))

// 退出时清理本地管理员会话并回到登录页，避免旧 token 继续访问后台接口。
const onLogout = async () => {
  admin.logout()
  await router.replace('/login')
}

// 布局加载时刷新一次权限，确保角色调整后管理员重新进入后台能拿到最新菜单。
onMounted(() => {
  admin.loadAccess().catch(() => undefined)
})
</script>
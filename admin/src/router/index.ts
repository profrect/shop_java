import { createRouter, createWebHistory } from 'vue-router'
import AdminLayout from '../layout/AdminLayout.vue'
import LoginView from '../views/LoginView.vue'
import DashboardView from '../views/DashboardView.vue'
import MemberView from '../views/MemberView.vue'
import MemberOpsView from '../views/MemberOpsView.vue'
import KycReviewView from '../views/KycReviewView.vue'
import OrderView from '../views/OrderView.vue'
import TaskConfigView from '../views/TaskConfigView.vue'
import TaskCenterConfigView from '../views/TaskCenterConfigView.vue'
import InvestmentProductView from '../views/InvestmentProductView.vue'
import PaymentConfigView from '../views/PaymentConfigView.vue'
import RiskControlView from '../views/RiskControlView.vue'
import ShareTaskConfigView from '../views/ShareTaskConfigView.vue'
import LotteryConfigView from '../views/LotteryConfigView.vue'
import RankingConfigView from '../views/RankingConfigView.vue'
import NotificationConfigView from '../views/NotificationConfigView.vue'
import AccountSecurityView from '../views/AccountSecurityView.vue'
import I18nConfigView from '../views/I18nConfigView.vue'
import VipConfigView from '../views/VipConfigView.vue'
import ContentConfigView from '../views/ContentConfigView.vue'
import BotConfigView from '../views/BotConfigView.vue'
import CheckinConfigView from '../views/CheckinConfigView.vue'
import AuditLogView from '../views/AuditLogView.vue'
import ReportView from '../views/ReportView.vue'
import RbacView from '../views/RbacView.vue'
import { useAdminStore } from '../stores/admin'

export const router = createRouter({
  history: createWebHistory('/admin/'),
  routes: [
    { path: '/login', name: 'login', component: LoginView, meta: { title: '登录', guestOnly: true } },
    {
      path: '/',
      component: AdminLayout,
      meta: { requiresAuth: true },
      children: [
        { path: '', name: 'dashboard', component: DashboardView, meta: { title: '控制台', requiresAuth: true, menuPath: '/admin/' } },
        { path: 'members', name: 'members', component: MemberView, meta: { title: '会员管理', requiresAuth: true, menuPath: '/admin/members' } },
        { path: 'member-ops', name: 'member-ops', component: MemberOpsView, meta: { title: '会员运营', requiresAuth: true, menuPath: '/admin/member-ops' } },
        { path: 'kyc-reviews', name: 'kyc-reviews', component: KycReviewView, meta: { title: '实名审核', requiresAuth: true, menuPath: '/admin/kyc-reviews' } },
        { path: 'orders', name: 'orders', component: OrderView, meta: { title: '账单管理', requiresAuth: true, menuPath: '/admin/orders' } },
        { path: 'tasks', name: 'task-config', component: TaskConfigView, meta: { title: '任务配置', requiresAuth: true, menuPath: '/admin/tasks' } },
        { path: 'task-center', name: 'task-center-config', component: TaskCenterConfigView, meta: { title: '任务中心', requiresAuth: true, menuPath: '/admin/task-center' } },
        { path: 'investments', name: 'investment-products', component: InvestmentProductView, meta: { title: '投资项目', requiresAuth: true, menuPath: '/admin/investments' } },
        { path: 'payments', name: 'payment-config', component: PaymentConfigView, meta: { title: '支付与归集', requiresAuth: true, menuPath: '/admin/payments' } },
        { path: 'risk-controls', name: 'risk-controls', component: RiskControlView, meta: { title: '风控管理', requiresAuth: true, menuPath: '/admin/risk-controls' } },
        { path: 'share-tasks', name: 'share-task-config', component: ShareTaskConfigView, meta: { title: '分享任务', requiresAuth: true, menuPath: '/admin/share-tasks' } },
        { path: 'lottery', name: 'lottery-config', component: LotteryConfigView, meta: { title: '抽奖管理', requiresAuth: true, menuPath: '/admin/lottery' } },
        { path: 'rankings', name: 'ranking-config', component: RankingConfigView, meta: { title: '排行榜管理', requiresAuth: true, menuPath: '/admin/rankings' } },
        { path: 'notifications', name: 'notification-config', component: NotificationConfigView, meta: { title: '消息通知', requiresAuth: true, menuPath: '/admin/notifications' } },
        { path: 'account-security', name: 'account-security', component: AccountSecurityView, meta: { title: '账号安全', requiresAuth: true, menuPath: '/admin/account-security' } },
        { path: 'i18n', name: 'i18n-config', component: I18nConfigView, meta: { title: '多语言管理', requiresAuth: true, menuPath: '/admin/i18n' } },
        { path: 'vip-levels', name: 'vip-config', component: VipConfigView, meta: { title: 'VIP 配置', requiresAuth: true, menuPath: '/admin/vip-levels' } },
        { path: 'contents', name: 'content-config', component: ContentConfigView, meta: { title: '内容管理', requiresAuth: true, menuPath: '/admin/contents' } },
        { path: 'bots', name: 'bot-config', component: BotConfigView, meta: { title: '机器人配置', requiresAuth: true, menuPath: '/admin/bots' } },
        { path: 'checkins', name: 'checkin-config', component: CheckinConfigView, meta: { title: '签到管理', requiresAuth: true, menuPath: '/admin/checkins' } },
        { path: 'audit-logs', name: 'audit-logs', component: AuditLogView, meta: { title: '操作日志', requiresAuth: true, menuPath: '/admin/audit-logs' } },
        { path: 'reports', name: 'reports', component: ReportView, meta: { title: '报表管理', requiresAuth: true, menuPath: '/admin/reports' } },
        { path: 'rbac', name: 'rbac', component: RbacView, meta: { title: '权限管理', requiresAuth: true, menuPath: '/admin/rbac' } },
      ],
    },
  ],
})

const menuRedirects: Record<string, string> = {
  '/admin/': '/',
  '/admin/members': '/members',
  '/admin/member-ops': '/member-ops',
  '/admin/kyc-reviews': '/kyc-reviews',
  '/admin/orders': '/orders',
  '/admin/tasks': '/tasks',
  '/admin/task-center': '/task-center',
  '/admin/investments': '/investments',
  '/admin/payments': '/payments',
  '/admin/risk-controls': '/risk-controls',
  '/admin/share-tasks': '/share-tasks',
  '/admin/lottery': '/lottery',
  '/admin/rankings': '/rankings',
  '/admin/notifications': '/notifications',
  '/admin/account-security': '/account-security',
  '/admin/i18n': '/i18n',
  '/admin/vip-levels': '/vip-levels',
  '/admin/contents': '/contents',
  '/admin/bots': '/bots',
  '/admin/checkins': '/checkins',
  '/admin/audit-logs': '/audit-logs',
  '/admin/reports': '/reports',
  '/admin/rbac': '/rbac',
}

// 路由守卫统一处理后台访问边界：本地会话必须同时具备 token 和 ADMIN 角色，页面入口还要命中服务端 RBAC 菜单范围。
router.beforeEach(async (to) => {
  const token = localStorage.getItem('task_mall_admin_token')
  const role = localStorage.getItem('task_mall_admin_role')
  const isAdmin = Boolean(token) && role === 'ADMIN'
  if (to.meta.requiresAuth && !isAdmin) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.meta.guestOnly && isAdmin) {
    return { path: '/' }
  }
  if (to.meta.requiresAuth && isAdmin) {
    const admin = useAdminStore()
    if (!admin.menuPaths.length) {
      await admin.loadAccess()
    }
    const menuPath = to.meta.menuPath
    if (typeof menuPath === 'string' && !admin.canSeeMenu(menuPath)) {
      const fallbackPath = admin.menuPaths.map(path => menuRedirects[path]).find(Boolean)
      if (fallbackPath && fallbackPath !== to.path) {
        return { path: fallbackPath }
      }
      return false
    }
  }
  return true
})
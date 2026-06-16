import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import TaskView from '../views/TaskView.vue'
import TaskCenterView from '../views/TaskCenterView.vue'
import ShareTaskView from '../views/ShareTaskView.vue'
import LotteryView from '../views/LotteryView.vue'
import RankingView from '../views/RankingView.vue'
import MessageCenterView from '../views/MessageCenterView.vue'
import AccountSecurityView from '../views/AccountSecurityView.vue'
import CheckinView from '../views/CheckinView.vue'
import WalletView from '../views/WalletView.vue'
import AccountView from '../views/AccountView.vue'
import LoginView from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue'

export const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'home', component: HomeView, meta: { title: '首页' } },
    { path: '/login', name: 'login', component: LoginView, meta: { title: '登录', guestOnly: true } },
    { path: '/register', name: 'register', component: RegisterView, meta: { title: '注册', guestOnly: true } },
    { path: '/tasks', name: 'tasks', component: TaskView, meta: { title: '任务' } },
    { path: '/task-center', name: 'task-center', component: TaskCenterView, meta: { title: '任务中心' } },
    { path: '/share-tasks', name: 'share-tasks', component: ShareTaskView, meta: { title: '分享任务', requiresAuth: true } },
    { path: '/lottery', name: 'lottery', component: LotteryView, meta: { title: '抽奖', requiresAuth: true } },
    { path: '/rankings', name: 'rankings', component: RankingView, meta: { title: '排行榜' } },
    { path: '/messages', name: 'messages', component: MessageCenterView, meta: { title: '消息中心', requiresAuth: true } },
    { path: '/account/security', name: 'account-security', component: AccountSecurityView, meta: { title: '账号安全', requiresAuth: true } },
    { path: '/checkins', name: 'checkins', component: CheckinView, meta: { title: '签到', requiresAuth: true } },
    { path: '/wallet', name: 'wallet', component: WalletView, meta: { title: '钱包', requiresAuth: true } },
    { path: '/account', name: 'account', component: AccountView, meta: { title: '我的', requiresAuth: true } },
  ],
})

router.beforeEach((to) => {
  const token = localStorage.getItem('task_mall_token')
  if (to.meta.requiresAuth && !token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.meta.guestOnly && token) {
    return { path: '/account' }
  }
  return true
})
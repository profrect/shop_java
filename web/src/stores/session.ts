import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { api, type Profile, type WalletOverview } from '../api'

export const useSessionStore = defineStore('session', () => {
  const profile = ref<Profile | null>(null)
  const wallet = ref<WalletOverview | null>(null)
  const token = ref(localStorage.getItem('task_mall_token') ?? '')

  const isLoggedIn = computed(() => Boolean(token.value))

  const setToken = (value: string) => {
    token.value = value
    localStorage.setItem('task_mall_token', value)
  }

  const login = async (payload: { account: string; password: string }) => {
    const auth = await api.login(payload)
    setToken(auth.token)
    await loadOverview()
    return auth
  }

  const register = async (payload: { account: string; password: string; inviteCode?: string }) => {
    const auth = await api.register(payload)
    setToken(auth.token)
    await loadOverview()
    return auth
  }

  const logout = () => {
    token.value = ''
    profile.value = null
    wallet.value = null
    localStorage.removeItem('task_mall_token')
  }

  const loadOverview = async () => {
    if (!token.value) {
      return
    }

    const [profileData, walletData] = await Promise.all([
      api.profile(),
      api.wallet(),
    ])
    profile.value = profileData
    wallet.value = walletData
  }

  return {
    profile,
    wallet,
    token,
    isLoggedIn,
    setToken,
    login,
    register,
    logout,
    loadOverview,
  }
})
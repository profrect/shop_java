import { createI18n } from 'vue-i18n'
import { api, type I18nLanguage } from '../api'

export const DEFAULT_LOCALE = 'zh-CN'
export const LOCALE_STORAGE_KEY = 'task_mall_locale'

export const baseMessages = {
  [DEFAULT_LOCALE]: {
    appName: '任务商城',
    nav: {
      home: '首页',
      tasks: '任务',
      ranking: '排行',
      messages: '消息',
      checkins: '签到',
      wallet: '钱包',
      account: '我的',
    },
    home: {
      enterTasks: '进入任务大厅',
      noticeFallback: '平台公告、充值提醒、活动通知将在这里滚动展示。',
      defaultIntro: '会员成长、任务收益、钱包账务和邀请返佣的运营入口。',
      quick: {
        recharge: '充值',
        withdraw: '提现',
        tasks: '任务',
        share: '分享',
        lottery: '抽奖',
        ranking: '排行',
        invite: '邀请',
      },
      unreadSuffix: '未读',
      modules: '运营模块',
      companyProfile: '平台简介',
      systemConfig: '系统配置',
      customerService: '客服',
      onlineService: '在线客服',
      customerServiceHint: '充值、提现、任务和账号问题可通过客服入口咨询。',
      regulatory: '监管与合规',
      regulatoryConfig: '后台监管机构配置',
      compliance: '合规',
      regulatoryFallback: '查看监管机构或合规说明',
      helpAndNotice: '帮助与公告',
      contentConfig: '后台内容配置',
      platformNotice: '平台通知',
      acknowledge: '我知道了',
      announcements: '平台公告',
    },
    category: {
      help: '帮助',
      agreement: '协议',
      privacy: '隐私',
      about: '简介',
    },
  },
}

export const i18n = createI18n({
  legacy: false,
  locale: localStorage.getItem(LOCALE_STORAGE_KEY) || DEFAULT_LOCALE,
  fallbackLocale: DEFAULT_LOCALE,
  messages: baseMessages,
})

export type LocaleState = {
  current: string
  fallback: string
  languages: I18nLanguage[]
}

// 将后端扁平文案键恢复成 vue-i18n 可识别的层级对象，避免 home 和 home.xxx 这类键互相覆盖。
const expandMessages = (messages: Record<string, string>) => {
  const result: Record<string, unknown> = {}
  Object.entries(messages).forEach(([key, value]) => {
    const parts = key.split('.')
    let cursor = result
    parts.slice(0, -1).forEach((part) => {
      const next = cursor[part]
      if (!next || typeof next !== 'object') {
        cursor[part] = {}
      }
      cursor = cursor[part] as Record<string, unknown>
    })
    cursor[parts[parts.length - 1]] = value
  })
  return result
}

// 设置当前语言并持久化到本地，首页等内容接口会用同一语言参数请求服务端运营内容。
const setRuntimeLocale = (languageCode: string) => {
  const global = i18n.global as unknown as { locale: { value: string } | string }
  if (typeof global.locale === 'string') {
    global.locale = languageCode
  } else {
    global.locale.value = languageCode
  }
}

const setRuntimeFallbackLocale = (languageCode: string) => {
  const global = i18n.global as unknown as { fallbackLocale: { value: string } | string }
  if (typeof global.fallbackLocale === 'string') {
    global.fallbackLocale = languageCode
  } else {
    global.fallbackLocale.value = languageCode
  }
}

export const setLocale = (languageCode: string) => {
  setRuntimeLocale(languageCode)
  localStorage.setItem(LOCALE_STORAGE_KEY, languageCode)
}

// 读取当前语言，统一给页面请求和语言切换器使用，避免各页面自行读取本地存储造成状态分叉。
export const currentLocale = () => {
  const locale = (i18n.global as unknown as { locale: { value: string } | string }).locale
  return typeof locale === 'string' ? locale : locale.value
}

// 从服务端加载语言资源。接口失败时保留本地中文基础资源，不阻断前台核心业务入口。
export const loadLocaleBundle = async (languageCode = currentLocale()): Promise<LocaleState> => {
  try {
    const bundle = await api.i18nBundle(languageCode)
    i18n.global.setLocaleMessage(bundle.languageCode as 'zh-CN', expandMessages(bundle.messages) as typeof baseMessages[typeof DEFAULT_LOCALE])
    setRuntimeFallbackLocale(bundle.defaultLanguageCode)
    setLocale(bundle.languageCode)
    return {
      current: bundle.languageCode,
      fallback: bundle.defaultLanguageCode,
      languages: bundle.languages,
    }
  } catch {
    setLocale(DEFAULT_LOCALE)
    return {
      current: DEFAULT_LOCALE,
      fallback: DEFAULT_LOCALE,
      languages: [],
    }
  }
}
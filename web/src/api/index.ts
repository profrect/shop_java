import { http, unwrap } from './http'

export type UserRole = 'MEMBER' | 'ADMIN'

export type AuthResponse = {
  userId: number
  account: string
  role: UserRole
  token: string
  tokenType: string
  expiresInSeconds: number
}

export type KycStatus = 'UNVERIFIED' | 'PENDING' | 'VERIFIED' | 'REJECTED'
export type KycDocumentType = 'ID_CARD' | 'PASSPORT' | 'DRIVER_LICENSE'

export type KycApplication = {
  id: number
  userId: number
  account?: string
  realName: string
  documentType: KycDocumentType
  documentNo: string
  frontImageUrl: string
  backImageUrl?: string
  holdImageUrl?: string
  status: KycStatus
  reviewRemark?: string
  reviewedBy?: number
  reviewedAt?: string
  createdAt: string
  updatedAt: string
}

export type SubmitKycApplicationPayload = {
  realName: string
  documentType: KycDocumentType
  documentNo: string
  frontImageUrl: string
  backImageUrl?: string
  holdImageUrl?: string
}

export type Profile = {
  id: number
  account: string
  vipLevel: number
  kycStatus: KycStatus
  inviteCode: string
}

export type TeamMember = {
  id: number
  account: string
  vipLevel: number
  status: string
  joinedAt: string
}

export type TeamOverview = {
  inviteCode: string
  directCount: number
  directMembers: TeamMember[]
}

export type CommissionRecord = {
  id: number
  sourceUserId: number
  sourceBizNo: string
  baseAmount: number
  rate: number
  amount: number
  status: 'SETTLED'
  createdAt: string
}

export type WalletOverview = {
  currency: string
  availableBalance: number
  frozenBalance: number
}

export type WalletOrderStatus = 'PENDING' | 'APPROVED' | 'REJECTED'

export type RechargeOrder = {
  id: number
  orderNo: string
  userId: number
  amount: number
  currency: string
  network: string
  txHash?: string
  status: WalletOrderStatus
  remark?: string
  reviewRemark?: string
  reviewedAt?: string
  createdAt: string
}

export type WithdrawOrder = {
  id: number
  orderNo: string
  userId: number
  amount: number
  currency: string
  network: string
  address: string
  status: WalletOrderStatus
  remark?: string
  reviewRemark?: string
  reviewedAt?: string
  createdAt: string
}

export type WalletLedger = {
  id: number
  userId: number
  walletId: number
  bizType: string
  bizNo: string
  direction: 'IN' | 'OUT' | 'FREEZE' | 'UNFREEZE'
  amount: number
  balanceAfter: number
  remark?: string
  createdAt: string
}

export type PaymentOrderStatus = 'PENDING' | 'PROCESSING' | 'COMPLETED' | 'FAILED' | 'CANCELLED'
export type PaymentOrderType = 'RECHARGE' | 'WITHDRAW'
export type TransferOrderStatus = 'COMPLETED'

export type PaymentChannelItem = {
  id: number
  channelCode: string
  name: string
  currency: string
  network: string
  depositAddress?: string
  collectionAddress?: string
  withdrawEnabled: boolean
  rechargeEnabled: boolean
  autoCallbackEnabled: boolean
  autoWithdrawEnabled: boolean
  minRechargeAmount: number
  minWithdrawAmount: number
  withdrawFee: number
  sortOrder: number
  enabled: boolean
  remark?: string
  createdAt: string
  updatedAt: string
}

export type TransferOrderItem = {
  id: number
  orderNo: string
  fromUserId: number
  toUserId: number
  amount: number
  currency: string
  status: TransferOrderStatus
  remark?: string
  createdAt: string
  updatedAt: string
}

export type PaymentOrderItem = {
  id: number
  orderNo: string
  userId: number
  channelId: number
  orderType: PaymentOrderType
  amount: number
  currency: string
  network: string
  address?: string
  txHash?: string
  status: PaymentOrderStatus
  adapterStatus?: string
  callbackPayload?: string
  remark?: string
  reviewedAt?: string
  createdAt: string
  updatedAt: string
}

export type TaskStatus = 'ENABLED' | 'DISABLED'
export type TaskRewardMode = 'FIXED' | 'VIP_BONUS'

export type ContentArticleCategory = 'HELP' | 'AGREEMENT' | 'PRIVACY' | 'ABOUT'

export type I18nLanguage = {
  id: number
  code: string
  name: string
  nativeName: string
  enabled: boolean
  defaultLanguage: boolean
  sortOrder: number
  createdAt: string
  updatedAt: string
}

export type I18nBundle = {
  languageCode: string
  defaultLanguageCode: string
  messages: Record<string, string>
  languages: I18nLanguage[]
}

export type ContentBanner = {
  id: number
  languageCode: string
  title: string
  subtitle?: string
  imageUrl?: string
  linkUrl?: string
  sortOrder: number
  enabled: boolean
  createdAt: string
}

export type ContentAnnouncement = {
  id: number
  languageCode: string
  title: string
  content: string
  sortOrder: number
  enabled: boolean
  createdAt: string
}

export type ContentArticle = {
  id: number
  languageCode: string
  title: string
  summary?: string
  content: string
  category: ContentArticleCategory
  sortOrder: number
  enabled: boolean
  createdAt: string
}

export type SystemPlayMode = 'VIP_TASK' | 'INVESTMENT_PROJECT'

export type SiteConfig = {
  siteName: string
  siteLogoUrl?: string
  customerServiceUrl?: string
  companyName: string
  companyAddress?: string
  companyEmail?: string
  companyIntro?: string
  copyrightText?: string
  agreementArticleId?: number
  privacyArticleId?: number
  aboutArticleId?: number
  systemPlayMode?: SystemPlayMode
  currencyUnit?: string
  currencySymbol?: string
  currencyDecimalPlaces?: number
  homeLoginRequired?: boolean
  homeProxyButtonEnabled?: boolean
  homeInviteButtonEnabled?: boolean
  homeForceNoticeEnabled?: boolean
  homeVideoEnabled?: boolean
  homeVideoUrl?: string
  whitepaperUrl?: string
  downloadPageEnabled?: boolean
  announcementFrequency?: string
  withdrawEnabled?: boolean
  withdrawMinAmount?: string
  withdrawMaxAmount?: string
  withdrawFeePercent?: string
  withdrawFeeFixed?: string
  withdrawDailyCount?: number
  autoWithdrawEnabled?: boolean
  withdrawAccountType?: string
  rechargeBonusEnabled?: boolean
  firstRechargeBonusPercent?: string
  againRechargeBonusPercent?: string
  teamRechargeBonusPercent?: string
  investmentYieldDisplayType?: string
  investmentDividendDisplayType?: string
  salesmartlySrcUrl?: string
  floatingServiceIconUrl?: string
  registerMessageEnabled?: boolean
  domainComplaintGuideUrl?: string
}

export type RegulatoryAgency = {
  id: number
  name: string
  description?: string
  logoUrl?: string
  websiteUrl?: string
  sortOrder: number
  enabled: boolean
  createdAt: string
}

export type HomeContent = {
  banners: ContentBanner[]
  announcements: ContentAnnouncement[]
  articles: ContentArticle[]
  siteConfig: SiteConfig
  regulatoryAgencies: RegulatoryAgency[]
}

export type TaskRecordStatus = 'CLAIMED' | 'SUBMITTED' | 'APPROVED'

export type TaskItem = {
  id: number
  title: string
  description?: string
  reward: number
  rewardMode: TaskRewardMode
  requiredVipLevel: number
  dailyClaimLimit: number
  minAvailableBalance: number
  status: TaskStatus
  recordId?: number
  recordStatus?: TaskRecordStatus
  createdAt: string
}

export type TaskRecordItem = {
  id: number
  taskId: number
  taskTitle: string
  status: TaskRecordStatus
  reward: number
  submitNote?: string
  submittedAt?: string
  reviewedAt?: string
  createdAt: string
}

export type TaskCenterItemType = 'PRODUCT' | 'VIDEO' | 'VA'
export type TaskCenterRewardMode = 'FIXED' | 'VIP_BONUS'
export type TaskCenterItemStatus = 'ENABLED' | 'DISABLED'
export type TaskCenterRecordStatus = 'CLAIMED' | 'SUBMITTED' | 'APPROVED' | 'REJECTED'
export type TaskPlanStatus = 'ENABLED' | 'DISABLED'
export type TaskPlanRecordStatus = 'ACTIVE' | 'COMPLETED' | 'CANCELLED'
export type TaskPlanRecordSource = 'MANUAL' | 'AUTO'

export type TaskProductItem = {
  id: number
  name: string
  description?: string
  imageUrl?: string
  price: number
  investmentDays: number
  dailyYieldRate: number
  yieldType: string
  salesStatus: string
  dividendType: string
  dividendTime?: string
  immediateDividend: boolean
  bonusAmount: number
  maxInvestAmount: number
  purchasedProgress: number
  originalPrice: number
  productType: string
  investmentNote?: string
  sortOrder: number
  enabled: boolean
  createdAt: string
  updatedAt: string
}

export type TaskCenterItem = {
  id: number
  productId?: number
  productName?: string
  productImageUrl?: string
  title: string
  description?: string
  taskType: TaskCenterItemType
  reward: number
  rewardMode: TaskCenterRewardMode
  requiredVipLevel: number
  dailyClaimLimit: number
  minAvailableBalance: number
  proofRequired: boolean
  proofRequirement?: string
  status: TaskCenterItemStatus
  sortOrder: number
  recordId?: number
  recordStatus?: TaskCenterRecordStatus
  createdAt: string
  updatedAt: string
}

export type TaskCenterRecordItem = {
  id: number
  userId: number
  account?: string
  taskItemId: number
  taskTitle: string
  taskType?: TaskCenterItemType
  productName?: string
  planId?: number
  planName?: string
  planRecordId?: number
  status: TaskCenterRecordStatus
  reward: number
  bizNo: string
  proofText?: string
  proofImageUrl?: string
  submitNote?: string
  reviewRemark?: string
  reviewedBy?: number
  submittedAt?: string
  reviewedAt?: string
  createdAt: string
  updatedAt: string
}

export type TaskPlanItem = {
  id: number
  name: string
  description?: string
  requiredVipLevel: number
  maxMembers: number
  autoAssignEnabled: boolean
  status: TaskPlanStatus
  sortOrder: number
  taskItemIds: number[]
  taskItemTitles: string[]
  currentUserPlanRecordId?: number
  currentUserPlanRecordStatus?: TaskPlanRecordStatus
  createdAt: string
  updatedAt: string
}

export type TaskPlanRecordItem = {
  id: number
  userId: number
  account?: string
  planId: number
  planName: string
  status: TaskPlanRecordStatus
  source: TaskPlanRecordSource
  currentStep: number
  totalSteps: number
  assignedAt: string
  completedAt?: string
  createdAt: string
  updatedAt: string
}

export type VipLevel = {
  id: number
  levelNo: number
  name: string
  price: number
  dailyTaskLimit: number
  commissionRate: number
  enabled: boolean
  current: boolean
  purchasable: boolean
  createdAt: string
}

export type CheckinConfig = {
  id: number
  rewardAmount: number
  enabled: boolean
  description?: string
  createdAt: string
  updatedAt: string
}

export type CheckinRecord = {
  id: number
  userId: number
  account?: string
  checkinDate: string
  rewardAmount: number
  bizNo: string
  createdAt: string
}

export type CheckinStatus = {
  config: CheckinConfig
  checkedToday: boolean
  todayRecord?: CheckinRecord
  recentRecords: CheckinRecord[]
}

export type ShareTaskStatus = 'ENABLED' | 'DISABLED'
export type ShareTaskRecordStatus = 'CLAIMED' | 'SUBMITTED' | 'APPROVED' | 'REJECTED'

export type ShareTaskItem = {
  id: number
  title: string
  description?: string
  reward: number
  requiredVipLevel: number
  dailyClaimLimit: number
  proofRequirement?: string
  status: ShareTaskStatus
  recordId?: number
  recordStatus?: ShareTaskRecordStatus
  createdAt: string
  updatedAt: string
}

export type ShareTaskRecordItem = {
  id: number
  userId: number
  account?: string
  shareTaskId: number
  shareTaskTitle: string
  status: ShareTaskRecordStatus
  reward: number
  proofText?: string
  proofImageUrl?: string
  bizNo: string
  reviewRemark?: string
  reviewedBy?: number
  submittedAt?: string
  reviewedAt?: string
  createdAt: string
  updatedAt: string
}

export type LotteryPrizeType = 'BALANCE' | 'VIRTUAL' | 'NONE'

export type LotteryConfig = {
  id: number
  dailyDrawLimit: number
  enabled: boolean
  description?: string
  createdAt: string
  updatedAt: string
}

export type LotteryPrizeItem = {
  id: number
  name: string
  description?: string
  prizeType: LotteryPrizeType
  amount: number
  weight: number
  stock: number
  enabled: boolean
  createdAt: string
  updatedAt: string
}

export type LotteryRecordItem = {
  id: number
  userId: number
  account?: string
  prizeId: number
  prizeName: string
  prizeType: LotteryPrizeType
  amount: number
  bizNo: string
  specified: boolean
  createdAt: string
}

export type LotteryStatus = {
  config: LotteryConfig
  usedDrawsToday: number
  remainingDrawsToday: number
  prizes: LotteryPrizeItem[]
  recentRecords: LotteryRecordItem[]
}

export type StationMessageTargetType = 'ALL' | 'USER' | 'VIP' | 'ROLE'

export type NotificationOverview = {
  unreadMessageCount: number
  activePopupCount: number
}

export type NotificationPopupItem = {
  id: number
  title: string
  content: string
  sortOrder: number
  enabled: boolean
  startAt?: string
  endAt?: string
  createdAt: string
  updatedAt: string
}

export type StationMessageItem = {
  id: number
  targetType: StationMessageTargetType
  recipientUserId?: number
  recipientAccount?: string
  targetVipLevel?: number
  targetRole?: UserRole
  title: string
  content: string
  createdBy: number
  createdByAccount?: string
  read?: boolean
  readAt?: string
  createdAt: string
}

export type RankingType = 'EARNING' | 'RECHARGE' | 'TASK_REWARD' | 'HOME_EARNING_FEED'
export type RankingSource = 'REAL' | 'OPERATION'

export type RankingItem = {
  rankingType: RankingType
  source: RankingSource
  userId?: number
  displayName: string
  amount: number
  rankNo?: number
}

export type RankingOverview = {
  earningRanking: RankingItem[]
  rechargeRanking: RankingItem[]
  taskRewardRanking: RankingItem[]
  homeEarningFeed: RankingItem[]
}

export type AccountSecurityOverview = {
  fundPasswordSet: boolean
  passwordUpdatedAt?: string
  fundPasswordUpdatedAt?: string
  googleAuthEnabled: boolean
  googleAuthBound: boolean
  telegramUsername?: string
  telegramChatId?: string
  telegramBound: boolean
}

export type LoginLogItem = {
  id: number
  userId?: number
  account: string
  role?: string
  success: boolean
  failureReason?: string
  ipAddress?: string
  userAgent?: string
  createdAt: string
}

export type PasswordResetStatus = 'PENDING' | 'APPROVED' | 'REJECTED'

export type PasswordResetRequestItem = {
  id: number
  userId: number
  account: string
  contact: string
  remark?: string
  status: PasswordResetStatus
  reviewRemark?: string
  reviewedBy?: number
  reviewedAt?: string
  ipAddress?: string
  userAgent?: string
  createdAt: string
  updatedAt: string
}

export const api = {
  // 登录后写入用户 token，后续用户侧请求会自动带上认证信息。
  login: (payload: { account: string; password: string }) => unwrap<AuthResponse>(http.post('/auth/login', payload)),
  // 注册成功后直接返回登录态，保证注册到进入首页的链路连续。
  register: (payload: { account: string; password: string; inviteCode?: string }) => unwrap<AuthResponse>(http.post('/auth/register', payload)),
  // 读取当前会员资料，账户页和 VIP 状态展示共用这一份数据。
  profile: () => unwrap<Profile>(http.get('/member/profile')),
  // 查询最新实名申请，账户页用它展示材料提交状态和审核备注。
  latestKycApplication: () => unwrap<KycApplication | null>(http.get('/member/kyc/application')),
  // 提交实名材料，后端会把用户实名状态切到待审核并等待后台审核。
  submitKycApplication: (payload: SubmitKycApplicationPayload) => unwrap<KycApplication>(http.post('/member/kyc/applications', payload)),
  // 读取团队概览，邀请入口和直属下级列表共用这一份数据。
  team: () => unwrap<TeamOverview>(http.get('/member/team')),
  // 查询邀请返佣记录，用于展示下级任务收益带来的返佣到账。
  commissionRecords: () => unwrap<CommissionRecord[]>(http.get('/member/commission-records')),
  // 读取钱包概览，余额卡片和购买 VIP 前的余额判断都依赖它。
  wallet: () => unwrap<WalletOverview>(http.get('/wallet/overview')),
  // 创建充值订单，余额变动必须等待后台审核通过。
  createRechargeOrder: (payload: { amount: number; network: string; txHash?: string; remark?: string }) =>
    unwrap<RechargeOrder>(http.post('/wallet/recharge-orders', payload)),
  // 查询充值记录，用于展示充值审核状态。
  rechargeOrders: () => unwrap<RechargeOrder[]>(http.get('/wallet/recharge-orders')),
  // 创建提现订单，后端会先校验资金密码，再校验实名状态并冻结对应可用余额。
  createWithdrawOrder: (payload: { amount: number; network: string; address: string; fundPassword: string; remark?: string }) =>
    unwrap<WithdrawOrder>(http.post('/wallet/withdraw-orders', payload)),
  // 查询提现记录，用于展示冻结、通过和驳回状态。
  withdrawOrders: () => unwrap<WithdrawOrder[]>(http.get('/wallet/withdraw-orders')),
  // 查询账变流水，用于核对充值、提现、任务收益和 VIP 扣款。
  walletLedgers: () => unwrap<WalletLedger[]>(http.get('/wallet/ledgers')),
  // 查询可用充值通道，通道只展示网络、地址和限额，不包含任何外部密钥。
  rechargePaymentChannels: () => unwrap<PaymentChannelItem[]>(http.get('/payment/channels/recharge')),
  // 查询可用提现通道，前台用它提示网络、最小提现金额和手续费。
  withdrawPaymentChannels: () => unwrap<PaymentChannelItem[]>(http.get('/payment/channels/withdraw')),
  // 创建站内转账，后端会校验资金密码并在同一事务内写双方钱包流水。
  createTransferOrder: (payload: { toUserId: number; amount: number; fundPassword: string; remark?: string }) =>
    unwrap<TransferOrderItem>(http.post('/payment/transfers', payload)),
  // 查询当前用户转入和转出记录，用于核对站内资金流向。
  transferOrders: () => unwrap<TransferOrderItem[]>(http.get('/payment/transfers')),
  // 查询当前用户支付订单框架记录，自动化订单不直接代表钱包已入账。
  paymentOrders: () => unwrap<PaymentOrderItem[]>(http.get('/payment/orders')),
  // 查询首页内容配置，轮播、公告和文章入口由后台统一维护，语言缺内容时后端回落默认语言。
  homeContent: (language?: string) => unwrap<HomeContent>(http.get('/content/home', { params: { language } })),
  // 查询启用文章，可按分类和语言展示帮助中心、协议和公司简介。
  articles: (category?: ContentArticleCategory, language?: string) => unwrap<ContentArticle[]>(http.get('/content/articles', { params: { category, language } })),
  // 查询前台启用语言，切换器只展示后台开放的语言。
  i18nLanguages: () => unwrap<I18nLanguage[]>(http.get('/i18n/languages')),
  // 查询前台文案资源包，缺失文案由后端合并默认语言资源。
  i18nBundle: (language?: string) => unwrap<I18nBundle>(http.get('/i18n/bundle', { params: { language } })),
  // 查询任务大厅，登录用户会拿到自己的领取状态。
  tasks: () => unwrap<TaskItem[]>(http.get('/tasks')),
  // 领取任务，后端会校验 VIP 等级、每日额度、余额门槛和重复领取。
  claimTask: (taskId: number) => unwrap<TaskRecordItem>(http.post(`/tasks/${taskId}/claim`)),
  // 提交任务，MVP 阶段后端会自动结算收益到账。
  submitTask: (recordId: number, payload: { note?: string }) => unwrap<TaskRecordItem>(http.post(`/tasks/records/${recordId}/submit`, payload)),
  // 查询当前用户任务记录，用于展示领取、提交和到账历史。
  taskRecords: () => unwrap<TaskRecordItem[]>(http.get('/tasks/records')),
  // 查询任务中心商品，商品只做展示和任务关联，不触发资金变化。
  taskCenterProducts: () => unwrap<TaskProductItem[]>(http.get('/task-center/products')),
  // 查询任务中心任务，登录用户会拿到自己的领取和审核状态。
  taskCenterItems: () => unwrap<TaskCenterItem[]>(http.get('/task-center/items')),
  // 领取任务中心任务，只生成待提交记录，不直接发放奖励。
  claimTaskCenterItem: (itemId: number) => unwrap<TaskCenterRecordItem>(http.post(`/task-center/items/${itemId}/claim`)),
  // 提交任务中心凭证，提交后等待后台审核，通过后才会入账。
  submitTaskCenterRecord: (recordId: number, payload: { proofText?: string; proofImageUrl?: string; note?: string }) =>
    unwrap<TaskCenterRecordItem>(http.post(`/task-center/records/${recordId}/submit`, payload)),
  // 查询当前用户任务中心记录，用于展示商品、视频和 VA 任务审核结果。
  taskCenterRecords: () => unwrap<TaskCenterRecordItem[]>(http.get('/task-center/records')),
  // 查询任务计划，登录用户会拿到自己的计划参与状态。
  taskCenterPlans: () => unwrap<TaskPlanItem[]>(http.get('/task-center/plans')),
  // 触发自动拉入计划，只生成计划记录和任务领取记录，不直接改余额。
  autoAssignTaskPlans: () => unwrap<TaskPlanRecordItem[]>(http.post('/task-center/plans/auto-assign')),
  // 查询当前用户任务计划记录，用于展示自动拉入和人工分配进度。
  taskPlanRecords: () => unwrap<TaskPlanRecordItem[]>(http.get('/task-center/plan-records')),
  // 查询 VIP 权益配置，登录用户会拿到当前等级和可购买状态。
  vipLevels: () => unwrap<VipLevel[]>(http.get('/vip/levels')),
  // 购买更高 VIP 等级，后端会在事务内完成扣款和等级变更。
  purchaseVip: (payload: { levelNo: number }) => unwrap<VipLevel>(http.post('/vip/purchase', payload)),
  // 查询今日签到状态，前台用它判断是否开放签到以及展示最近记录。
  checkinStatus: () => unwrap<CheckinStatus>(http.get('/checkins/status')),
  // 执行今日签到，奖励会由后端写入钱包余额和账变流水。
  checkin: () => unwrap<CheckinRecord>(http.post('/checkins')),
  // 查询分享任务列表，登录用户会拿到自己的领取和审核状态。
  shareTasks: () => unwrap<ShareTaskItem[]>(http.get('/share-tasks')),
  // 领取分享任务，后端会校验 VIP 等级、每日额度和重复领取。
  claimShareTask: (taskId: number) => unwrap<ShareTaskRecordItem>(http.post(`/share-tasks/${taskId}/claim`)),
  // 提交分享凭证，提交后等待后台审核，通过后才会发放奖励。
  submitShareTask: (recordId: number, payload: { proofText?: string; proofImageUrl?: string }) =>
    unwrap<ShareTaskRecordItem>(http.post(`/share-tasks/records/${recordId}/submit`, payload)),
  // 查询当前用户分享任务记录，用于展示提交凭证和审核结果。
  shareTaskRecords: () => unwrap<ShareTaskRecordItem[]>(http.get('/share-tasks/records')),
  // 查询当前用户抽奖状态，包含每日次数、奖池和最近记录。
  lotteryStatus: () => unwrap<LotteryStatus>(http.get('/lottery/status')),
  // 执行免费抽奖，余额类奖品会由后端写入钱包余额和账变流水。
  drawLottery: () => unwrap<LotteryRecordItem>(http.post('/lottery/draw')),
  // 查询用户通知概览，前台用它展示未读消息和当前有效弹窗数量。
  notificationOverview: () => unwrap<NotificationOverview>(http.get('/notifications/overview')),
  // 查询当前有效公告弹窗，弹窗只做运营展示，不改变业务状态。
  notificationPopups: () => unwrap<NotificationPopupItem[]>(http.get('/notifications/popups')),
  // 查询当前用户站内信收件箱，包含广播、定向、VIP 和角色消息。
  stationMessages: () => unwrap<StationMessageItem[]>(http.get('/notifications/messages')),
  // 标记站内信已读，后端通过唯一约束保证重复操作幂等。
  markStationMessageRead: (messageId: number) => unwrap<StationMessageItem>(http.post(`/notifications/messages/${messageId}/read`)),
  // 查询排行榜总览，真实榜单和运营展示数据由后端分层聚合后返回。
  rankingOverview: () => unwrap<RankingOverview>(http.get('/rankings/overview')),
  // 查询单个排行榜，前台切换榜单时使用服务端统一排序口径。
  ranking: (type: RankingType, limit = 20) => unwrap<RankingItem[]>(http.get('/rankings', { params: { type, limit } })),
  // 查询当前用户账号安全概览，只返回绑定状态和更新时间，不返回任何凭据明文。
  accountSecurityOverview: () => unwrap<AccountSecurityOverview>(http.get('/security/overview')),
  // 修改登录密码，后端会校验旧密码后才替换登录凭据。
  changeLoginPassword: (payload: { oldPassword: string; newPassword: string }) =>
    unwrap<AccountSecurityOverview>(http.post('/security/login-password', payload)),
  // 设置或修改资金密码，提现冻结前会强制校验这份独立资金凭据。
  setFundPassword: (payload: { oldFundPassword?: string; newFundPassword: string }) =>
    unwrap<AccountSecurityOverview>(http.post('/security/fund-password', payload)),
  // 绑定 Google Auth 数据边界，当前只维护可替换密钥状态，不伪造外部校验。
  bindGoogleAuth: (payload: { secret: string; verificationCode?: string }) =>
    unwrap<AccountSecurityOverview>(http.post('/security/google-auth', payload)),
  // 关闭 Google Auth 时清空密钥，避免旧绑定数据被后续校验继续信任。
  disableGoogleAuth: () => unwrap<AccountSecurityOverview>(http.post('/security/google-auth/disable')),
  // 绑定 Telegram 信息，当前只保存展示和后续 Bot 接入所需标识。
  bindTelegram: (payload: { username?: string; chatId?: string }) => unwrap<AccountSecurityOverview>(http.post('/security/telegram', payload)),
  // 查询当前用户最近登录日志，用于识别陌生来源和异常尝试。
  myLoginLogs: () => unwrap<LoginLogItem[]>(http.get('/security/login-logs')),
  // 提交密码找回申请，审核通过前不会改变当前登录密码。
  requestPasswordReset: (payload: { account: string; newPassword: string; contact: string; remark?: string }) =>
    unwrap<PasswordResetRequestItem>(http.post('/security/password-reset-requests', payload)),
  // 查询当前用户自己的密码找回申请记录，用于查看审核进度。
  myPasswordResetRequests: () => unwrap<PasswordResetRequestItem[]>(http.get('/security/password-reset-requests')),
}
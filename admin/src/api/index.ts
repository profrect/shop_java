import { http, unwrap } from './http'
import type { AxiosResponse } from 'axios'

export type UserRole = 'MEMBER' | 'ADMIN'

export type AuthResponse = {
  userId: number
  account: string
  role: UserRole
  token: string
  tokenType: string
  expiresInSeconds: number
}

export type HealthInfo = {
  service: string
  status: string
  redis: string
  time: string
}

export type AdminReportOverview = {
  totalMembers: number
  activeMembers: number
  disabledMembers: number
  walletAvailableBalance: number
  walletFrozenBalance: number
  approvedRechargeAmount: number
  pendingRechargeOrders: number
  approvedWithdrawAmount: number
  pendingWithdrawOrders: number
  enabledTaskCount: number
  disabledTaskCount: number
  claimedTaskRecords: number
  submittedTaskRecords: number
  approvedTaskRecords: number
  approvedTaskRewardAmount: number
  settledCommissionCount: number
  settledCommissionAmount: number
}

export type AdminTeamCommissionReport = {
  userId: number
  account: string
  vipLevel: number
  status: UserStatus
  parentId?: number
  directCount: number
  secondLevelCount: number
  commissionCount: number
  commissionAmount: number
  commissionBaseAmount: number
  joinedAt: string
}

export type AdminTeamTreeNode = {
  userId: number
  account: string
  vipLevel: number
  status: UserStatus
  parentId?: number
  directCount: number
  totalTeamCount: number
  commissionCount: number
  commissionAmount: number
  commissionBaseAmount: number
  joinedAt: string
  children: AdminTeamTreeNode[]
}

export type AdminCommissionDetailReport = {
  id: number
  userId: number
  account: string
  sourceUserId: number
  sourceAccount: string
  sourceBizNo: string
  baseAmount: number
  rate: number
  amount: number
  status: string
  createdAt: string
}

export type AdminFinancialDailyReport = {
  reportDate: string
  registeredMembers: number
  approvedRechargeCount: number
  approvedRechargeAmount: number
  pendingRechargeCount: number
  approvedWithdrawCount: number
  approvedWithdrawAmount: number
  pendingWithdrawCount: number
  taskRewardAmount: number
  commissionAmount: number
  operationRewardAmount: number
  transferInAmount: number
  transferOutAmount: number
  walletIncomeAmount: number
  walletOutcomeAmount: number
  freezeAmount: number
  unfreezeAmount: number
  netRechargeWithdrawAmount: number
}

export type AdminAgentReport = {
  userId: number
  account: string
  vipLevel: number
  status: UserStatus
  parentId?: number
  directCount: number
  secondLevelCount: number
  totalTeamCount: number
  ownRechargeAmount: number
  directRechargeAmount: number
  teamRechargeAmount: number
  directTaskRewardAmount: number
  teamTaskRewardAmount: number
  commissionCount: number
  commissionAmount: number
  joinedAt: string
}

export type AdminRechargeRebateRankingReport = {
  rankNo: number
  userId: number
  account: string
  vipLevel: number
  directCount: number
  totalTeamCount: number
  ownRechargeAmount: number
  teamRechargeAmount: number
  commissionAmount: number
}

export type AdminStatisticsReport = {
  module: string
  metric: string
  countValue: number
  amountValue: number
  description: string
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

export type SavePaymentChannelPayload = {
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

export type CreatePaymentOrderPayload = {
  userId: number
  channelId: number
  orderType: PaymentOrderType
  amount: number
  address?: string
  txHash?: string
  remark?: string
}

export type UpdatePaymentOrderStatusPayload = {
  status: PaymentOrderStatus
  adapterStatus?: string
  txHash?: string
  callbackPayload?: string
  remark?: string
}

export type CollectionOrderItem = {
  id: number
  orderNo: string
  channelId: number
  sourceAddress: string
  targetAddress: string
  amount: number
  currency: string
  network: string
  txHash?: string
  status: PaymentOrderStatus
  adapterStatus?: string
  remark?: string
  createdBy: number
  reviewedAt?: string
  createdAt: string
  updatedAt: string
}

export type CreateCollectionOrderPayload = {
  channelId: number
  sourceAddress: string
  targetAddress?: string
  amount: number
  remark?: string
}

export type UpdateCollectionOrderStatusPayload = {
  status: PaymentOrderStatus
  adapterStatus?: string
  txHash?: string
  remark?: string
}

export type RiskIpRuleType = 'ALLOW' | 'BLOCK'
export type RiskScope = 'ALL' | 'FRONTEND' | 'ADMIN'
export type RiskDecision = 'ALLOW' | 'BLOCK'
export type RiskEventType = 'IP_RULE' | 'RATE_LIMIT' | 'RATE_LIMIT_DEGRADED' | 'CLOUDFLARE_SYNC' | 'SENSITIVE_OPERATION'
export type CloudflareRuleType = 'ALLOW' | 'BLOCK'
export type CloudflareTargetType = 'IP' | 'CIDR' | 'COUNTRY' | 'ASN'

export type RiskOverview = {
  ipRuleCount: number
  rateLimitRuleCount: number
  sensitiveOperationRuleCount: number
  cloudflareRuleCount: number
  uploadPolicyCount: number
  riskEventCount: number
}

export type RiskIpRuleItem = {
  id: number
  ruleType: RiskIpRuleType
  scope: RiskScope
  ipPattern: string
  enabled: boolean
  remark?: string
  createdBy?: number
  createdAt: string
  updatedAt: string
}

export type SaveRiskIpRulePayload = {
  ruleType: RiskIpRuleType
  scope: RiskScope
  ipPattern: string
  enabled: boolean
  remark?: string
}

export type RiskRateLimitRuleItem = {
  id: number
  ruleCode: string
  name: string
  pathPattern: string
  methods: string
  windowSeconds: number
  maxRequests: number
  enabled: boolean
  sortOrder: number
  remark?: string
  createdAt: string
  updatedAt: string
}

export type SaveRiskRateLimitRulePayload = {
  ruleCode: string
  name: string
  pathPattern: string
  methods: string
  windowSeconds: number
  maxRequests: number
  enabled: boolean
  sortOrder: number
  remark?: string
}

export type SensitiveOperationRuleItem = {
  id: number
  operationCode: string
  name: string
  fundPasswordRequired: boolean
  googleAuthRequired: boolean
  enabled: boolean
  remark?: string
  updatedAt: string
}

export type SaveSensitiveOperationRulePayload = {
  operationCode: string
  name: string
  fundPasswordRequired: boolean
  googleAuthRequired: boolean
  enabled: boolean
  remark?: string
}

export type CloudflareFirewallRuleItem = {
  id: number
  ruleType: CloudflareRuleType
  targetType: CloudflareTargetType
  targetValue: string
  enabled: boolean
  cloudflareSyncEnabled: boolean
  externalRuleId?: string
  syncStatus: string
  remark?: string
  createdBy?: number
  createdAt: string
  updatedAt: string
}

export type SaveCloudflareFirewallRulePayload = {
  ruleType: CloudflareRuleType
  targetType: CloudflareTargetType
  targetValue: string
  enabled: boolean
  cloudflareSyncEnabled: boolean
  externalRuleId?: string
  syncStatus?: string
  remark?: string
}

export type UploadSecurityPolicyItem = {
  id: number
  policyCode: string
  name: string
  maxFileSizeMb: number
  allowedExtensions: string
  allowedMimeTypes: string
  enabled: boolean
  remark?: string
  updatedAt: string
}

export type SaveUploadSecurityPolicyPayload = {
  policyCode: string
  name: string
  maxFileSizeMb: number
  allowedExtensions: string
  allowedMimeTypes: string
  enabled: boolean
  remark?: string
}

export type RiskEventItem = {
  id: number
  eventType: RiskEventType
  decision: RiskDecision
  ipAddress?: string
  userId?: number
  account?: string
  method?: string
  path?: string
  ruleId?: number
  ruleCode?: string
  message?: string
  createdAt: string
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

export type SaveI18nLanguagePayload = {
  code: string
  name: string
  nativeName: string
  enabled: boolean
  defaultLanguage: boolean
  sortOrder: number
}

export type I18nMessage = {
  id: number
  languageCode: string
  messageKey: string
  messageValue: string
  description?: string
  createdAt: string
  updatedAt: string
}

export type SaveI18nMessagePayload = {
  languageCode: string
  messageKey: string
  messageValue: string
  description?: string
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

export type SystemConfig = {
  configKey: string
  configValue?: string
  description?: string
}

export type SaveSystemConfigPayload = {
  configKey: string
  configValue?: string
}

export type BotConfig = {
  id: number
  name: string
  username?: string
  tokenMasked?: string
  tokenConfigured: boolean
  webhookUrl?: string
  description?: string
  remark?: string
  enabled: boolean
  createdAt: string
  updatedAt: string
}

export type SaveBotConfigPayload = {
  name: string
  username?: string
  token?: string
  webhookUrl?: string
  description?: string
  remark?: string
  enabled: boolean
}

export type BotAutoReply = {
  id: number
  botId?: number
  botName?: string
  keyword: string
  imageUrl?: string
  replyContent?: string
  sortOrder: number
  enabled: boolean
  createdAt: string
  updatedAt: string
}

export type SaveBotAutoReplyPayload = {
  botId?: number
  keyword: string
  imageUrl?: string
  replyContent?: string
  sortOrder: number
  enabled: boolean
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

export type SaveRegulatoryAgencyPayload = {
  name: string
  description?: string
  logoUrl?: string
  websiteUrl?: string
  sortOrder: number
  enabled: boolean
}

export type SaveBannerPayload = {
  languageCode: string
  title: string
  subtitle?: string
  imageUrl?: string
  linkUrl?: string
  sortOrder: number
  enabled: boolean
}

export type SaveAnnouncementPayload = {
  languageCode: string
  title: string
  content: string
  sortOrder: number
  enabled: boolean
}

export type SaveArticlePayload = {
  languageCode: string
  title: string
  summary?: string
  content: string
  category: ContentArticleCategory
  sortOrder: number
  enabled: boolean
}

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
  createdAt: string
}

export type SaveTaskPayload = {
  title: string
  description?: string
  reward: number
  rewardMode: TaskRewardMode
  requiredVipLevel: number
  dailyClaimLimit: number
  minAvailableBalance: number
  status: TaskStatus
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

export type SaveTaskProductPayload = {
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

export type SaveTaskCenterItemPayload = {
  productId?: number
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

export type SaveTaskPlanPayload = {
  name: string
  description?: string
  requiredVipLevel: number
  maxMembers: number
  autoAssignEnabled: boolean
  status: TaskPlanStatus
  sortOrder: number
  taskItemIds: number[]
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

export type UserStatus = 'ACTIVE' | 'DISABLED'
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

export type ReviewKycApplicationPayload = {
  status: KycStatus
  remark?: string
}

export type AdminOperationLog = {
  id: number
  adminId: number
  adminAccount: string
  method: string
  path: string
  queryString?: string
  action: string
  statusCode: number
  success: boolean
  durationMs: number
  ipAddress?: string
  userAgent?: string
  createdAt: string
}

export type AdminMember = {
  id: number
  account: string
  vipLevel: number
  role: UserRole
  kycStatus: KycStatus
  inviteCode: string
  parentId?: number
  memberGroup: string
  languageCode: string
  withdrawEnabled: boolean
  taskEnabled: boolean
  upgradeRebateEnabled: boolean
  inviteEnabled: boolean
  status: UserStatus
  availableBalance: number
  frozenBalance: number
  createdAt: string
  updatedAt: string
}

export type AdminMemberFilters = {
  keyword?: string
  vipLevel?: number
  status?: UserStatus
  kycStatus?: KycStatus
  memberGroup?: string
}

export type MemberFilterOption = {
  key: string
  label: string
  count: number
}

export type CreateAdminMemberPayload = {
  account: string
  password: string
  vipLevel?: number
  parentId?: number
  parentInviteCode?: string
  status?: UserStatus
  languageCode?: string
  memberGroup?: string
  withdrawEnabled?: boolean
  taskEnabled?: boolean
  upgradeRebateEnabled?: boolean
  inviteEnabled?: boolean
}

export type UpdateMemberControlsPayload = {
  status?: UserStatus
  languageCode?: string
  memberGroup?: string
  withdrawEnabled?: boolean
  taskEnabled?: boolean
  upgradeRebateEnabled?: boolean
  inviteEnabled?: boolean
  remark?: string
}

export type BatchUpdateMemberControlsPayload = UpdateMemberControlsPayload & {
  userIds?: number[]
  accounts?: string[]
}

export type BatchUpdateMemberControlsResponse = {
  updatedCount: number
  updatedMembers: AdminMember[]
  missingAccounts: string[]
}

export type MemberOpsOverview = {
  totalMembers: number
  activeMembers: number
  disabledMembers: number
  kycVerifiedMembers: number
  totalAvailableBalance: number
  totalFrozenBalance: number
}

export type MemberOpsMember = {
  id: number
  account: string
  vipLevel: number
  status: UserStatus
  kycStatus: KycStatus
  inviteCode: string
  parentId?: number
  directCount: number
  availableBalance: number
  frozenBalance: number
  lastLoginAt?: string
  lastLoginIp?: string
  createdAt: string
  updatedAt: string
}

export type MemberOpsLedger = {
  id: number
  userId: number
  bizType: string
  bizNo: string
  direction: 'IN' | 'OUT' | 'FREEZE' | 'UNFREEZE'
  amount: number
  balanceAfter: number
  remark?: string
  createdAt: string
}

export type MemberOpsTeamMember = {
  id: number
  account: string
  vipLevel: number
  status: UserStatus
  createdAt: string
}

export type MemberOpsDetail = {
  member: MemberOpsMember
  ledgerIncomeAmount: number
  ledgerOutcomeAmount: number
  recentLedgers: MemberOpsLedger[]
  recentLoginLogs: LoginLogItem[]
  directMembers: MemberOpsTeamMember[]
}

export type BatchUpdateMemberVipPayload = {
  userIds?: number[]
  accounts?: string[]
  targetVipLevel: number
  remark?: string
}

export type BatchUpdateMemberVipResponse = {
  targetVipLevel: number
  updatedCount: number
  updatedMembers: AdminMember[]
  missingAccounts: string[]
}

export type VipLevel = {
  id?: number
  levelNo: number
  name: string
  price: number
  dailyTaskLimit: number
  commissionRate: number
  enabled: boolean
  current: boolean
  purchasable: boolean
  createdAt?: string
}

export type SaveVipLevelPayload = {
  levelNo: number
  name: string
  price: number
  dailyTaskLimit: number
  commissionRate: number
  enabled: boolean
}

export type AdminPermission = {
  id: number
  code: string
  name: string
  module: string
  pathPattern?: string
  methods?: string
  menuPath?: string
  sortOrder: number
}

export type AdminRbacRole = {
  id: number
  code: string
  name: string
  description?: string
  enabled: boolean
  builtIn: boolean
  permissionIds: number[]
  createdAt: string
  updatedAt: string
}

export type SaveAdminRolePayload = {
  code: string
  name: string
  description?: string
  enabled: boolean
  permissionIds: number[]
}

export type AdminAccess = {
  permissionCodes: string[]
  menuPaths: string[]
  roles: AdminRbacRole[]
}

export type AdminUserRoleAssignment = {
  userId: number
  account: string
  roleIds: number[]
}

export type AdminUserRoleCandidate = {
  userId: number
  account: string
  status: UserStatus
  roleIds: number[]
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

export type SaveCheckinConfigPayload = {
  rewardAmount: number
  enabled: boolean
  description?: string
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

export type SaveShareTaskPayload = {
  title: string
  description?: string
  reward: number
  requiredVipLevel: number
  dailyClaimLimit: number
  proofRequirement?: string
  status: ShareTaskStatus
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

export type SaveLotteryConfigPayload = {
  dailyDrawLimit: number
  enabled: boolean
  description?: string
}

export type SaveLotteryPrizePayload = {
  name: string
  description?: string
  prizeType: LotteryPrizeType
  amount: number
  weight: number
  stock: number
  enabled: boolean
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

export type LotteryDesignatedPrizeItem = {
  id: number
  userId: number
  account?: string
  prizeId: number
  prizeName?: string
  used: boolean
  usedRecordId?: number
  remark?: string
  createdBy: number
  usedAt?: string
  createdAt: string
  updatedAt: string
}

export type DesignateLotteryPrizePayload = {
  userId: number
  prizeId: number
  remark?: string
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

export type OperationRankingEntryItem = {
  id: number
  rankingType: RankingType
  displayName: string
  amount: number
  sortOrder: number
  enabled: boolean
  remark?: string
  createdAt: string
  updatedAt: string
}

export type SaveOperationRankingEntryPayload = {
  rankingType: RankingType
  displayName: string
  amount: number
  sortOrder: number
  enabled: boolean
  remark?: string
}

export type StationMessageTargetType = 'ALL' | 'USER' | 'VIP' | 'ROLE'

export type AdminNotificationOverview = {
  pendingRechargeOrders: number
  pendingWithdrawOrders: number
  totalPendingOrders: number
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

export type SaveNotificationPopupPayload = {
  title: string
  content: string
  sortOrder: number
  enabled: boolean
  startAt?: string
  endAt?: string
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

export type SendStationMessagePayload = {
  targetType: StationMessageTargetType
  recipientUserId?: number
  targetVipLevel?: number
  targetRole?: UserRole
  title: string
  content: string
}

export type AdminMemberSecurity = {
  userId: number
  account: string
  vipLevel: number
  status: UserStatus
  kycStatus: KycStatus
  fundPasswordSet: boolean
  passwordUpdatedAt?: string
  fundPasswordUpdatedAt?: string
  googleAuthEnabled: boolean
  googleAuthBound: boolean
  telegramUsername?: string
  telegramChatId?: string
  telegramBound: boolean
  createdAt: string
  updatedAt: string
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
  // 后台登录成功后写入管理员 token，后续审核和配置请求自动带认证信息。
  login: (payload: { account: string; password: string }) => unwrap<AuthResponse>(http.post('/auth/admin/login', payload)),
  // 健康检查用于控制台确认后端和 Redis 状态。
  health: () => unwrap<HealthInfo>(http.get('/system/health')),
  // 查询后台基础报表，控制台和报表页共用同一套统计口径。
  adminReportOverview: () => unwrap<AdminReportOverview>(http.get('/reports/admin/overview')),
  // 查询团队返佣报表，只读统计邀请层级、下级收益基数和已结算返佣。
  adminTeamCommissionReports: () => unwrap<AdminTeamCommissionReport[]>(http.get('/reports/admin/team-commissions')),
  // 查询团队层级树，后台用于查看邀请上下级结构。
  adminTeamTree: () => unwrap<AdminTeamTreeNode[]>(http.get('/reports/admin/team-tree')),
  // 查询返佣明细，后台用于核对每一笔上级奖励来源。
  adminCommissionDetails: () => unwrap<AdminCommissionDetailReport[]>(http.get('/reports/admin/commission-details')),
  // 导出返佣明细 CSV，文件下载不走统一 ApiResponse 拆包。
  exportCommissionDetails: () => http.get<Blob, AxiosResponse<Blob>>('/reports/admin/commission-details/export', { responseType: 'blob' }),
  // 查询财务日报，充值提现按审核结果和钱包流水只读聚合。
  adminFinancialDailyReports: () => unwrap<AdminFinancialDailyReport[]>(http.get('/reports/admin/financial-daily')),
  // 导出财务日报 CSV，文件下载不走统一 ApiResponse 拆包。
  exportFinancialDailyReports: () => http.get<Blob, AxiosResponse<Blob>>('/reports/admin/financial-daily/export', { responseType: 'blob' }),
  // 查询代理列表报表，按当前邀请树聚合团队和返佣数据。
  adminAgentReports: () => unwrap<AdminAgentReport[]>(http.get('/reports/admin/agents')),
  // 导出代理列表 CSV，文件下载不走统一 ApiResponse 拆包。
  exportAgentReports: () => http.get<Blob, AxiosResponse<Blob>>('/reports/admin/agents/export', { responseType: 'blob' }),
  // 查询充值返利排行，只读展示团队充值和返佣排行，不触发返利发放。
  adminRechargeRebateRankings: () => unwrap<AdminRechargeRebateRankingReport[]>(http.get('/reports/admin/recharge-rebate-rankings')),
  // 导出充值返利排行 CSV，文件下载不走统一 ApiResponse 拆包。
  exportRechargeRebateRankings: () => http.get<Blob, AxiosResponse<Blob>>('/reports/admin/recharge-rebate-rankings/export', { responseType: 'blob' }),
  // 查询综合统计报表，覆盖会员、财务、任务、活动和支付适配边界。
  adminStatisticsReports: () => unwrap<AdminStatisticsReport[]>(http.get('/reports/admin/statistics')),
  // 导出综合统计 CSV，文件下载不走统一 ApiResponse 拆包。
  exportStatisticsReports: () => http.get<Blob, AxiosResponse<Blob>>('/reports/admin/statistics/export', { responseType: 'blob' }),
  // 查询充值订单，后台账单页用于审核入账。
  adminRechargeOrders: () => unwrap<RechargeOrder[]>(http.get('/wallet/admin/recharge-orders')),
  // 查询提现订单，后台账单页用于审核冻结资金。
  adminWithdrawOrders: () => unwrap<WithdrawOrder[]>(http.get('/wallet/admin/withdraw-orders')),
  // 审核通过充值订单，后端会给用户钱包入账。
  approveRechargeOrder: (orderId: number, payload: { remark?: string }) =>
    unwrap<RechargeOrder>(http.post(`/wallet/admin/recharge-orders/${orderId}/approve`, payload)),
  // 驳回充值订单，后端只更新订单状态不改变余额。
  rejectRechargeOrder: (orderId: number, payload: { remark?: string }) =>
    unwrap<RechargeOrder>(http.post(`/wallet/admin/recharge-orders/${orderId}/reject`, payload)),
  // 审核通过提现订单，后端会扣减申请阶段冻结的金额。
  approveWithdrawOrder: (orderId: number, payload: { remark?: string }) =>
    unwrap<WithdrawOrder>(http.post(`/wallet/admin/withdraw-orders/${orderId}/approve`, payload)),
  // 驳回提现订单，后端会把冻结金额退回可用余额。
  rejectWithdrawOrder: (orderId: number, payload: { remark?: string }) =>
    unwrap<WithdrawOrder>(http.post(`/wallet/admin/withdraw-orders/${orderId}/reject`, payload)),
  // 查询后台任务配置列表，包含启用和停用任务。
  adminTasks: () => unwrap<TaskItem[]>(http.get('/tasks/admin')),
  // 新增任务配置，新任务会按状态决定是否出现在前台任务大厅。
  createTask: (payload: SaveTaskPayload) =>
    unwrap<TaskItem>(http.post('/tasks/admin', payload)),
  // 更新任务配置，已领取任务仍按领取快照结算。
  updateTask: (taskId: number, payload: SaveTaskPayload) =>
    unwrap<TaskItem>(http.put(`/tasks/admin/${taskId}`, payload)),
  // 查询任务中心商品配置，包含启用和停用商品。
  adminTaskCenterProducts: () => unwrap<TaskProductItem[]>(http.get('/task-center/admin/products')),
  // 新增任务中心商品配置，商品只用于展示和任务关联，不触发资金变化。
  createTaskCenterProduct: (payload: SaveTaskProductPayload) => unwrap<TaskProductItem>(http.post('/task-center/admin/products', payload)),
  // 更新任务中心商品配置，已领取任务记录不会被回改。
  updateTaskCenterProduct: (productId: number, payload: SaveTaskProductPayload) =>
    unwrap<TaskProductItem>(http.put(`/task-center/admin/products/${productId}`, payload)),
  // 查询后台任务中心配置，包含商品、视频和 VA 任务。
  adminTaskCenterItems: () => unwrap<TaskCenterItem[]>(http.get('/task-center/admin/items')),
  // 新增任务中心任务，奖励仍需用户提交并审核通过后才入账。
  createTaskCenterItem: (payload: SaveTaskCenterItemPayload) => unwrap<TaskCenterItem>(http.post('/task-center/admin/items', payload)),
  // 更新任务中心任务，配置只影响后续领取，已领取记录按快照审核。
  updateTaskCenterItem: (itemId: number, payload: SaveTaskCenterItemPayload) =>
    unwrap<TaskCenterItem>(http.put(`/task-center/admin/items/${itemId}`, payload)),
  // 查询任务中心提交记录，后台用于审核商品、视频和 VA 任务凭证。
  adminTaskCenterRecords: () => unwrap<TaskCenterRecordItem[]>(http.get('/task-center/admin/records')),
  // 审核通过任务中心记录，后端会给用户钱包入账并写账变流水。
  approveTaskCenterRecord: (recordId: number, payload: { remark?: string }) =>
    unwrap<TaskCenterRecordItem>(http.post(`/task-center/admin/records/${recordId}/approve`, payload)),
  // 驳回任务中心记录，后端只记录审核结果不改变余额。
  rejectTaskCenterRecord: (recordId: number, payload: { remark?: string }) =>
    unwrap<TaskCenterRecordItem>(http.post(`/task-center/admin/records/${recordId}/reject`, payload)),
  // 查询任务计划配置，包含启用、停用和自动拉入规则。
  adminTaskPlans: () => unwrap<TaskPlanItem[]>(http.get('/task-center/admin/plans')),
  // 新增任务计划，计划只生成任务记录，不直接发放奖励。
  createTaskPlan: (payload: SaveTaskPlanPayload) => unwrap<TaskPlanItem>(http.post('/task-center/admin/plans', payload)),
  // 更新任务计划，任务组合整体替换，只影响后续拉入。
  updateTaskPlan: (planId: number, payload: SaveTaskPlanPayload) =>
    unwrap<TaskPlanItem>(http.put(`/task-center/admin/plans/${planId}`, payload)),
  // 人工把用户拉入任务计划，只生成计划记录和任务记录。
  assignTaskPlan: (planId: number, payload: { userId: number }) =>
    unwrap<TaskPlanRecordItem>(http.post(`/task-center/admin/plans/${planId}/assign`, payload)),
  // 查询任务计划记录，后台用于审计自动拉入和人工分配进度。
  adminTaskPlanRecords: () => unwrap<TaskPlanRecordItem[]>(http.get('/task-center/admin/plan-records')),
  // 查询后台支付通道配置，包含停用通道，便于运营维护充值、提现和归集入口。
  adminPaymentChannels: () => unwrap<PaymentChannelItem[]>(http.get('/payment/admin/channels')),
  // 新增支付通道，通道只保存公开地址、金额限制和自动化开关，不保存外部密钥。
  createPaymentChannel: (payload: SavePaymentChannelPayload) =>
    unwrap<PaymentChannelItem>(http.post('/payment/admin/channels', payload)),
  // 更新支付通道，配置变更只影响后续订单和前台展示。
  updatePaymentChannel: (channelId: number, payload: SavePaymentChannelPayload) =>
    unwrap<PaymentChannelItem>(http.put(`/payment/admin/channels/${channelId}`, payload)),
  // 查询站内转账订单，后台只做财务审计，不提供人工改账入口。
  adminTransferOrders: () => unwrap<TransferOrderItem[]>(http.get('/payment/admin/transfers')),
  // 查询支付订单框架，订单状态只反映自动化适配进度，不直接改变钱包余额。
  adminPaymentOrders: () => unwrap<PaymentOrderItem[]>(http.get('/payment/admin/orders')),
  // 创建支付订单框架，真实充值入账和提现扣减仍走原账单审核链路。
  createPaymentOrder: (payload: CreatePaymentOrderPayload) =>
    unwrap<PaymentOrderItem>(http.post('/payment/admin/orders', payload)),
  // 更新支付订单状态，状态、哈希和回调内容仅用于审计自动化边界。
  updatePaymentOrderStatus: (orderId: number, payload: UpdatePaymentOrderStatusPayload) =>
    unwrap<PaymentOrderItem>(http.put(`/payment/admin/orders/${orderId}/status`, payload)),
  // 查询归集订单，后台用于追踪来源地址、目标地址和处理状态。
  adminCollectionOrders: () => unwrap<CollectionOrderItem[]>(http.get('/payment/admin/collection-orders')),
  // 创建归集订单，只记录归集计划和审计信息，不执行真实链上转账。
  createCollectionOrder: (payload: CreateCollectionOrderPayload) =>
    unwrap<CollectionOrderItem>(http.post('/payment/admin/collection-orders', payload)),
  // 更新归集订单状态，归集处理不影响用户钱包账务。
  updateCollectionOrderStatus: (orderId: number, payload: UpdateCollectionOrderStatusPayload) =>
    unwrap<CollectionOrderItem>(http.put(`/payment/admin/collection-orders/${orderId}/status`, payload)),
  // 查询风控概览，后台用于确认规则数量和最近事件规模。
  riskOverview: () => unwrap<RiskOverview>(http.get('/risk/admin/overview')),
  // 查询 IP 黑白名单规则，包含停用规则。
  riskIpRules: () => unwrap<RiskIpRuleItem[]>(http.get('/risk/admin/ip-rules')),
  // 新增 IP 黑白名单规则，规则创建人由后端写入当前管理员。
  createRiskIpRule: (payload: SaveRiskIpRulePayload) => unwrap<RiskIpRuleItem>(http.post('/risk/admin/ip-rules', payload)),
  // 更新 IP 黑白名单规则，更新只影响后续请求。
  updateRiskIpRule: (ruleId: number, payload: SaveRiskIpRulePayload) =>
    unwrap<RiskIpRuleItem>(http.put(`/risk/admin/ip-rules/${ruleId}`, payload)),
  // 删除 IP 黑白名单规则，历史事件保留。
  deleteRiskIpRule: (ruleId: number) => unwrap<void>(http.delete(`/risk/admin/ip-rules/${ruleId}`)),
  // 查询限流规则，后台按排序值展示命中优先级。
  riskRateLimitRules: () => unwrap<RiskRateLimitRuleItem[]>(http.get('/risk/admin/rate-limit-rules')),
  // 新增限流规则，规则编码用于限流键和事件关联。
  createRiskRateLimitRule: (payload: SaveRiskRateLimitRulePayload) =>
    unwrap<RiskRateLimitRuleItem>(http.post('/risk/admin/rate-limit-rules', payload)),
  // 更新限流规则，阈值变更从新窗口开始生效。
  updateRiskRateLimitRule: (ruleId: number, payload: SaveRiskRateLimitRulePayload) =>
    unwrap<RiskRateLimitRuleItem>(http.put(`/risk/admin/rate-limit-rules/${ruleId}`, payload)),
  // 删除限流规则，Redis 旧计数按窗口自然过期。
  deleteRiskRateLimitRule: (ruleId: number) => unwrap<void>(http.delete(`/risk/admin/rate-limit-rules/${ruleId}`)),
  // 查询敏感操作规则，展示资金密码和 Google Auth 二次校验要求。
  sensitiveOperationRules: () => unwrap<SensitiveOperationRuleItem[]>(http.get('/risk/admin/sensitive-operation-rules')),
  // 新增敏感操作规则，用于后续模块扩展二次校验策略。
  createSensitiveOperationRule: (payload: SaveSensitiveOperationRulePayload) =>
    unwrap<SensitiveOperationRuleItem>(http.post('/risk/admin/sensitive-operation-rules', payload)),
  // 更新敏感操作规则，策略调整只影响后续敏感操作。
  updateSensitiveOperationRule: (ruleId: number, payload: SaveSensitiveOperationRulePayload) =>
    unwrap<SensitiveOperationRuleItem>(http.put(`/risk/admin/sensitive-operation-rules/${ruleId}`, payload)),
  // 删除敏感操作规则，业务回到现有硬编码安全校验兜底。
  deleteSensitiveOperationRule: (ruleId: number) => unwrap<void>(http.delete(`/risk/admin/sensitive-operation-rules/${ruleId}`)),
  // 查询 Cloudflare 防火墙本地规则，不包含任何外部密钥。
  cloudflareRules: () => unwrap<CloudflareFirewallRuleItem[]>(http.get('/risk/admin/cloudflare-rules')),
  // 新增 Cloudflare 防火墙规则，只保存本地配置和同步边界。
  createCloudflareRule: (payload: SaveCloudflareFirewallRulePayload) =>
    unwrap<CloudflareFirewallRuleItem>(http.post('/risk/admin/cloudflare-rules', payload)),
  // 更新 Cloudflare 防火墙规则，不触发真实第三方 API 调用。
  updateCloudflareRule: (ruleId: number, payload: SaveCloudflareFirewallRulePayload) =>
    unwrap<CloudflareFirewallRuleItem>(http.put(`/risk/admin/cloudflare-rules/${ruleId}`, payload)),
  // 删除 Cloudflare 防火墙本地规则，不影响外部服务。
  deleteCloudflareRule: (ruleId: number) => unwrap<void>(http.delete(`/risk/admin/cloudflare-rules/${ruleId}`)),
  // 查询上传安全策略，用于后续上传入口选择大小和类型校验边界。
  uploadSecurityPolicies: () => unwrap<UploadSecurityPolicyItem[]>(http.get('/risk/admin/upload-policies')),
  // 新增上传安全策略，编码唯一避免上传入口误用。
  createUploadSecurityPolicy: (payload: SaveUploadSecurityPolicyPayload) =>
    unwrap<UploadSecurityPolicyItem>(http.post('/risk/admin/upload-policies', payload)),
  // 更新上传安全策略，变更只影响后续上传校验。
  updateUploadSecurityPolicy: (policyId: number, payload: SaveUploadSecurityPolicyPayload) =>
    unwrap<UploadSecurityPolicyItem>(http.put(`/risk/admin/upload-policies/${policyId}`, payload)),
  // 删除上传安全策略，删除前应确认没有上传入口继续引用。
  deleteUploadSecurityPolicy: (policyId: number) => unwrap<void>(http.delete(`/risk/admin/upload-policies/${policyId}`)),
  // 查询最近风控事件，用于排查 IP 拦截、限流、降级和敏感操作命中。
  riskEvents: () => unwrap<RiskEventItem[]>(http.get('/risk/admin/events')),
  // 查询后台 VIP 等级配置，包含停用等级，便于运营恢复或调整权益。
  adminVipLevels: () => unwrap<VipLevel[]>(http.get('/vip/admin/levels')),
  // 保存 VIP 等级配置，后端会按 levelNo 幂等新增或更新。
  saveVipLevel: (payload: SaveVipLevelPayload) => unwrap<VipLevel>(http.post('/vip/admin/levels', payload)),
  // 查询后台轮播配置，包含停用资源，方便运营维护首页主推入口，可按语言筛选。
  adminBanners: (language?: string) => unwrap<ContentBanner[]>(http.get('/content/admin/banners', { params: { language } })),
  // 新增首页轮播，是否展示给前台由 enabled 字段控制。
  createBanner: (payload: SaveBannerPayload) => unwrap<ContentBanner>(http.post('/content/admin/banners', payload)),
  // 更新首页轮播，排序、跳转和启停会影响前台首页展示。
  updateBanner: (bannerId: number, payload: SaveBannerPayload) =>
    unwrap<ContentBanner>(http.put(`/content/admin/banners/${bannerId}`, payload)),
  // 查询后台公告配置，包含停用公告，方便运营恢复历史通知，可按语言筛选。
  adminAnnouncements: (language?: string) => unwrap<ContentAnnouncement[]>(http.get('/content/admin/announcements', { params: { language } })),
  // 新增平台公告，是否进入通知栏由 enabled 字段控制。
  createAnnouncement: (payload: SaveAnnouncementPayload) =>
    unwrap<ContentAnnouncement>(http.post('/content/admin/announcements', payload)),
  // 更新平台公告，正文、排序和启停会影响前台通知栏。
  updateAnnouncement: (announcementId: number, payload: SaveAnnouncementPayload) =>
    unwrap<ContentAnnouncement>(http.put(`/content/admin/announcements/${announcementId}`, payload)),
  // 查询后台文章配置，包含帮助、协议、隐私和公司介绍等分类内容，可按语言筛选。
  adminArticles: (language?: string) => unwrap<ContentArticle[]>(http.get('/content/admin/articles', { params: { language } })),
  // 新增内容文章，分类决定前台内容入口位置。
  createArticle: (payload: SaveArticlePayload) => unwrap<ContentArticle>(http.post('/content/admin/articles', payload)),
  // 更新内容文章，启停状态决定是否对前台用户开放。
  updateArticle: (articleId: number, payload: SaveArticlePayload) =>
    unwrap<ContentArticle>(http.put(`/content/admin/articles/${articleId}`, payload)),
  // 查询系统配置，后台用它维护站点名称、客服入口、公司信息和协议入口。
  adminSystemConfigs: () => unwrap<SystemConfig[]>(http.get('/content/admin/system-configs')),
  // 保存系统配置，后端会按配置键白名单校验，避免写入无效配置。
  saveSystemConfig: (payload: SaveSystemConfigPayload) =>
    unwrap<SystemConfig>(http.put('/content/admin/system-configs', payload)),
  // 查询机器人配置，Token 只返回脱敏值。
  adminBotConfigs: () => unwrap<BotConfig[]>(http.get('/bots/admin/configs')),
  // 新增机器人配置，Token 必填但只由后端保存。
  createBotConfig: (payload: SaveBotConfigPayload) => unwrap<BotConfig>(http.post('/bots/admin/configs', payload)),
  // 更新机器人配置，Token 为空时保留旧 Token。
  updateBotConfig: (botId: number, payload: SaveBotConfigPayload) =>
    unwrap<BotConfig>(http.put(`/bots/admin/configs/${botId}`, payload)),
  // 删除机器人配置，同时删除其自动回复规则。
  deleteBotConfig: (botId: number) => unwrap<void>(http.delete(`/bots/admin/configs/${botId}`)),
  // 查询自动回复规则，后台按排序值展示。
  adminBotAutoReplies: () => unwrap<BotAutoReply[]>(http.get('/bots/admin/auto-replies')),
  // 新增自动回复规则，回复内容和图片至少填写一项。
  createBotAutoReply: (payload: SaveBotAutoReplyPayload) =>
    unwrap<BotAutoReply>(http.post('/bots/admin/auto-replies', payload)),
  // 更新自动回复规则，启停只影响后续自动回复匹配。
  updateBotAutoReply: (replyId: number, payload: SaveBotAutoReplyPayload) =>
    unwrap<BotAutoReply>(http.put(`/bots/admin/auto-replies/${replyId}`, payload)),
  // 删除自动回复规则，不影响机器人配置。
  deleteBotAutoReply: (replyId: number) => unwrap<void>(http.delete(`/bots/admin/auto-replies/${replyId}`)),
  // 查询后台监管机构配置，包含停用记录，便于运营恢复合规展示内容。
  adminRegulatoryAgencies: () => unwrap<RegulatoryAgency[]>(http.get('/content/admin/regulatory-agencies')),
  // 新增监管机构配置，是否前台展示由 enabled 字段控制。
  createRegulatoryAgency: (payload: SaveRegulatoryAgencyPayload) =>
    unwrap<RegulatoryAgency>(http.post('/content/admin/regulatory-agencies', payload)),
  // 更新监管机构配置，排序、链接和启停会影响前台合规信息展示。
  updateRegulatoryAgency: (agencyId: number, payload: SaveRegulatoryAgencyPayload) =>
    unwrap<RegulatoryAgency>(http.put(`/content/admin/regulatory-agencies/${agencyId}`, payload)),
  // 查询后台会员列表，包含账号状态、VIP、邀请关系和钱包余额。
  adminMembers: (filters?: AdminMemberFilters) => unwrap<AdminMember[]>(http.get('/member/admin/members', { params: filters })),
  // 查询会员管理筛选项，包含 VIP 分组和会员分组。
  memberFilterOptions: () => unwrap<MemberFilterOption[]>(http.get('/member/admin/members/filter-options')),
  // 后台新增普通会员，只创建账号和空钱包，不写入余额。
  createAdminMember: (payload: CreateAdminMemberPayload) => unwrap<AdminMember>(http.post('/member/admin/members', payload)),
  // 查询会员详情，只读展示账变、登录轨迹和直属团队。
  adminMemberDetail: (userId: number) => unwrap<MemberOpsDetail>(http.get(`/member/admin/members/${userId}`)),
  // 更新会员控制项，包含分组、语言、账号状态和业务准入开关。
  updateMemberControls: (userId: number, payload: UpdateMemberControlsPayload) =>
    unwrap<AdminMember>(http.put(`/member/admin/members/${userId}/controls`, payload)),
  // 批量更新会员控制项，不直接改钱、不补单、不写钱包账变。
  batchUpdateMemberControls: (payload: BatchUpdateMemberControlsPayload) =>
    unwrap<BatchUpdateMemberControlsResponse>(http.post('/member/admin/members/batch-controls', payload)),
  // 查询会员运营概览，只读汇总会员规模、状态和钱包余额。
  memberOpsOverview: () => unwrap<MemberOpsOverview>(http.get('/member/admin/ops/overview')),
  // 查询会员运营列表，合并团队、余额和最近登录状态。
  memberOpsMembers: () => unwrap<MemberOpsMember[]>(http.get('/member/admin/ops/members')),
  // 查询单会员运营详情，展示近期账变、登录轨迹和直属团队。
  memberOpsDetail: (userId: number) => unwrap<MemberOpsDetail>(http.get(`/member/admin/ops/members/${userId}`)),
  // 批量调整会员 VIP 等级，只改等级口径，不走购买扣款链路。
  batchUpdateMemberVip: (payload: BatchUpdateMemberVipPayload) =>
    unwrap<BatchUpdateMemberVipResponse>(http.post('/member/admin/members/batch-vip', payload)),
  // 更新会员状态，禁用后用户不能继续登录。
  updateMemberStatus: (userId: number, payload: { status: UserStatus }) =>
    unwrap<AdminMember>(http.put(`/member/admin/members/${userId}/status`, payload)),
  // 更新会员实名状态，后续提现风控会以该状态作为准入判断。
  updateMemberKycStatus: (userId: number, payload: { status: KycStatus }) =>
    unwrap<AdminMember>(http.put(`/member/admin/members/${userId}/kyc-status`, payload)),
  // 查询实名申请列表，后台审核页用它查看材料和审核痕迹。
  adminKycApplications: () => unwrap<KycApplication[]>(http.get('/member/admin/kyc-applications')),
  // 审核实名申请，后端会同步更新用户实名状态作为提现准入口径。
  reviewKycApplication: (applicationId: number, payload: ReviewKycApplicationPayload) =>
    unwrap<KycApplication>(http.post(`/member/admin/kyc-applications/${applicationId}/review`, payload)),
  // 查询后台操作日志，审计页用于追踪管理员审核、配置和资金管理动作。
  adminOperationLogs: () => unwrap<AdminOperationLog[]>(http.get('/audit/admin/operation-logs')),
  // 查询签到配置，后台用它维护每日奖励金额和签到入口启停。
  adminCheckinConfig: () => unwrap<CheckinConfig>(http.get('/checkins/admin/config')),
  // 保存签到配置，配置只影响后续签到，历史记录保留当时奖励快照。
  saveCheckinConfig: (payload: SaveCheckinConfigPayload) => unwrap<CheckinConfig>(http.put('/checkins/admin/config', payload)),
  // 查询签到记录，后台用于核对用户签到和奖励入账业务号。
  adminCheckinRecords: () => unwrap<CheckinRecord[]>(http.get('/checkins/admin/records')),
  // 查询后台分享任务配置，包含启用和停用任务，方便运营调整活动任务。
  adminShareTasks: () => unwrap<ShareTaskItem[]>(http.get('/share-tasks/admin')),
  // 新增分享任务配置，新任务会按状态决定是否出现在前台分享任务页。
  createShareTask: (payload: SaveShareTaskPayload) => unwrap<ShareTaskItem>(http.post('/share-tasks/admin', payload)),
  // 更新分享任务配置，已领取记录仍按领取时快照的奖励等待审核。
  updateShareTask: (taskId: number, payload: SaveShareTaskPayload) =>
    unwrap<ShareTaskItem>(http.put(`/share-tasks/admin/${taskId}`, payload)),
  // 查询分享任务提交记录，后台用于审核用户分享凭证和奖励发放。
  adminShareTaskRecords: () => unwrap<ShareTaskRecordItem[]>(http.get('/share-tasks/admin/records')),
  // 审核通过分享任务记录，后端会给用户钱包入账并写账变。
  approveShareTaskRecord: (recordId: number, payload: { remark?: string }) =>
    unwrap<ShareTaskRecordItem>(http.post(`/share-tasks/admin/records/${recordId}/approve`, payload)),
  // 驳回分享任务记录，后端只记录审核结果不改变余额。
  rejectShareTaskRecord: (recordId: number, payload: { remark?: string }) =>
    unwrap<ShareTaskRecordItem>(http.post(`/share-tasks/admin/records/${recordId}/reject`, payload)),
  // 查询抽奖配置，后台用它维护入口启停和每日免费次数。
  adminLotteryConfig: () => unwrap<LotteryConfig>(http.get('/lottery/admin/config')),
  // 保存抽奖配置，配置只影响后续抽奖，不改写历史中奖记录。
  saveLotteryConfig: (payload: SaveLotteryConfigPayload) => unwrap<LotteryConfig>(http.put('/lottery/admin/config', payload)),
  // 查询抽奖奖品配置，包含停用奖品和库存信息，方便运营维护奖池。
  adminLotteryPrizes: () => unwrap<LotteryPrizeItem[]>(http.get('/lottery/admin/prizes')),
  // 新增抽奖奖品，启用后会进入前台抽奖奖池。
  createLotteryPrize: (payload: SaveLotteryPrizePayload) => unwrap<LotteryPrizeItem>(http.post('/lottery/admin/prizes', payload)),
  // 更新抽奖奖品，奖品库存和启停只影响后续抽奖。
  updateLotteryPrize: (prizeId: number, payload: SaveLotteryPrizePayload) =>
    unwrap<LotteryPrizeItem>(http.put(`/lottery/admin/prizes/${prizeId}`, payload)),
  // 查询抽奖记录，后台用于核对中奖结果和余额奖品入账业务号。
  adminLotteryRecords: () => unwrap<LotteryRecordItem[]>(http.get('/lottery/admin/records')),
  // 查询指定中奖记录，后台用于核对指定中奖是否被用户下一次抽奖消费。
  adminLotteryDesignatedPrizes: () => unwrap<LotteryDesignatedPrizeItem[]>(http.get('/lottery/admin/designated-prizes')),
  // 指定用户下一次中奖，真正中奖和发奖仍由用户抽奖链路执行。
  designateLotteryPrize: (payload: DesignateLotteryPrizePayload) =>
    unwrap<LotteryDesignatedPrizeItem>(http.post('/lottery/admin/designated-prizes', payload)),
  // 查询排行榜总览，后台可核对真实榜单和前台展示混排效果。
  rankingOverview: () => unwrap<RankingOverview>(http.get('/rankings/overview')),
  // 查询运营榜单展示数据，后台只维护展示表，不修改真实业务榜单。
  adminOperationRankingEntries: () => unwrap<OperationRankingEntryItem[]>(http.get('/rankings/admin/operation-entries')),
  // 新增运营榜单展示数据，数据不会进入钱包流水或真实报表。
  createOperationRankingEntry: (payload: SaveOperationRankingEntryPayload) =>
    unwrap<OperationRankingEntryItem>(http.post('/rankings/admin/operation-entries', payload)),
  // 更新运营榜单展示数据，排序、启停和金额只影响前台展示。
  updateOperationRankingEntry: (entryId: number, payload: SaveOperationRankingEntryPayload) =>
    unwrap<OperationRankingEntryItem>(http.put(`/rankings/admin/operation-entries/${entryId}`, payload)),
  // 删除运营榜单展示数据，删除不影响真实资金、充值和任务记录。
  deleteOperationRankingEntry: (entryId: number) => unwrap<void>(http.delete(`/rankings/admin/operation-entries/${entryId}`)),
  // 查询后台待审订单提醒，提醒实时来自充值/提现订单状态，不额外落提醒表。
  adminNotificationOverview: () => unwrap<AdminNotificationOverview>(http.get('/notifications/admin/overview')),
  // 查询后台弹窗配置，包含停用、未生效和已过期配置。
  adminNotificationPopups: () => unwrap<NotificationPopupItem[]>(http.get('/notifications/admin/popups')),
  // 新增公告弹窗，前台是否展示由启停和时间窗口控制。
  createNotificationPopup: (payload: SaveNotificationPopupPayload) =>
    unwrap<NotificationPopupItem>(http.post('/notifications/admin/popups', payload)),
  // 更新公告弹窗，更新只影响后续展示，不改变用户消息已读状态。
  updateNotificationPopup: (popupId: number, payload: SaveNotificationPopupPayload) =>
    unwrap<NotificationPopupItem>(http.put(`/notifications/admin/popups/${popupId}`, payload)),
  // 删除公告弹窗，删除只移除展示配置，不影响站内信。
  deleteNotificationPopup: (popupId: number) => unwrap<void>(http.delete(`/notifications/admin/popups/${popupId}`)),
  // 查询后台站内信发送记录，用于核对广播、定向、VIP 和角色消息。
  adminStationMessages: () => unwrap<StationMessageItem[]>(http.get('/notifications/admin/messages')),
  // 发送站内信，消息只写通知状态，不触发资金或任务变更。
  sendStationMessage: (payload: SendStationMessagePayload) =>
    unwrap<StationMessageItem>(http.post('/notifications/admin/messages', payload)),
  // 查询会员账号安全状态，后台只查看绑定状态，不读取任何密码哈希或密钥明文。
  adminMemberSecurityOverviews: () => unwrap<AdminMemberSecurity[]>(http.get('/security/admin/member-security')),
  // 查询全站登录日志，用于审计管理员和会员登录成功、失败及来源。
  adminLoginLogs: () => unwrap<LoginLogItem[]>(http.get('/security/admin/login-logs')),
  // 查询密码找回申请，审核通过前不会改变用户登录密码。
  adminPasswordResetRequests: () => unwrap<PasswordResetRequestItem[]>(http.get('/security/admin/password-reset-requests')),
  // 审核通过密码找回申请，后端会在事务内替换用户登录密码并记录审核人。
  approvePasswordReset: (requestId: number, payload: { remark?: string }) =>
    unwrap<PasswordResetRequestItem>(http.post(`/security/admin/password-reset-requests/${requestId}/approve`, payload)),
  // 驳回密码找回申请，后端只记录审核结果，不改变用户当前登录密码。
  rejectPasswordReset: (requestId: number, payload: { remark?: string }) =>
    unwrap<PasswordResetRequestItem>(http.post(`/security/admin/password-reset-requests/${requestId}/reject`, payload)),
  // 后台清空会员资金密码，用户后续提现前必须重新设置资金密码。
  resetMemberFundPassword: (userId: number) => unwrap<AdminMemberSecurity>(http.post(`/security/admin/members/${userId}/reset-fund-password`)),
  // 后台关闭会员 Google Auth，清空旧密钥避免后续二次校验继续信任。
  disableMemberGoogleAuth: (userId: number) => unwrap<AdminMemberSecurity>(http.post(`/security/admin/members/${userId}/disable-google-auth`)),
  // 查询后台全部语言配置，包含停用语言，便于恢复和排序。
  adminI18nLanguages: () => unwrap<I18nLanguage[]>(http.get('/i18n/admin/languages')),
  // 新增语言配置，是否开放给前台由 enabled 字段控制。
  createI18nLanguage: (payload: SaveI18nLanguagePayload) => unwrap<I18nLanguage>(http.post('/i18n/admin/languages', payload)),
  // 更新语言配置，默认语言会影响前台内容和文案回落口径。
  updateI18nLanguage: (languageId: number, payload: SaveI18nLanguagePayload) =>
    unwrap<I18nLanguage>(http.put(`/i18n/admin/languages/${languageId}`, payload)),
  // 查询后台全部文案资源，固定页面入口和提示语在这里集中维护。
  adminI18nMessages: () => unwrap<I18nMessage[]>(http.get('/i18n/admin/messages')),
  // 新增或覆盖文案资源，语言编码和文案键共同确定唯一入口。
  createI18nMessage: (payload: SaveI18nMessagePayload) => unwrap<I18nMessage>(http.post('/i18n/admin/messages', payload)),
  // 更新文案资源，前台下次加载资源包时生效。
  updateI18nMessage: (messageId: number, payload: SaveI18nMessagePayload) =>
    unwrap<I18nMessage>(http.put(`/i18n/admin/messages/${messageId}`, payload)),
  // 查询当前管理员权限和菜单范围，后台布局和路由守卫用它控制可见入口。
  adminAccess: () => unwrap<AdminAccess>(http.get('/rbac/admin/access')),
  // 查询全部后台权限点，角色权限页用它分组展示可分配权限。
  adminPermissions: () => unwrap<AdminPermission[]>(http.get('/rbac/admin/permissions')),
  // 查询后台角色列表，包含每个角色已经绑定的权限点。
  adminRbacRoles: () => unwrap<AdminRbacRole[]>(http.get('/rbac/admin/roles')),
  // 查询可分配后台内部角色的管理员列表，权限管理页不依赖会员管理权限。
  adminRbacUsers: () => unwrap<AdminUserRoleCandidate[]>(http.get('/rbac/admin/users')),
  // 新增后台角色，权限点列表会整体保存。
  createAdminRole: (payload: SaveAdminRolePayload) => unwrap<AdminRbacRole>(http.post('/rbac/admin/roles', payload)),
  // 更新后台角色，权限点列表会整体替换，避免旧授权残留。
  updateAdminRole: (roleId: number, payload: SaveAdminRolePayload) =>
    unwrap<AdminRbacRole>(http.put(`/rbac/admin/roles/${roleId}`, payload)),
  // 删除自定义后台角色，内置角色会由后端拒绝删除。
  deleteAdminRole: (roleId: number) => unwrap<void>(http.delete(`/rbac/admin/roles/${roleId}`)),
  // 查询某个管理员当前绑定的后台内部角色。
  adminUserRoleAssignment: (userId: number) => unwrap<AdminUserRoleAssignment>(http.get(`/rbac/admin/users/${userId}/roles`)),
  // 保存管理员内部角色分配，只有 ADMIN 用户可以被分配。
  assignAdminUserRoles: (userId: number, payload: { roleIds: number[] }) =>
    unwrap<AdminUserRoleAssignment>(http.put(`/rbac/admin/users/${userId}/roles`, payload)),
}
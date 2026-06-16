<template>
  <main class="app-shell with-nav">
    <van-nav-bar title="钱包" fixed placeholder />

    <section class="balance-card">
      <p>可用余额</p>
      <h1>{{ money(session.wallet?.availableBalance ?? 0) }} {{ session.wallet?.currency ?? 'USDT' }}</h1>
      <span>冻结：{{ money(session.wallet?.frozenBalance ?? 0) }}</span>
    </section>

    <section class="kyc-hint" :class="withdrawAllowed ? 'verified' : 'blocked'">
      <div>
        <strong>实名状态：{{ kycText(session.profile?.kycStatus ?? 'UNVERIFIED') }}</strong>
        <p>{{ withdrawAllowed ? '已满足提现实名要求，可正常提交提现申请。' : '提现需要先通过实名审核，未通过前不会进入冻结和出款流程。' }}</p>
      </div>
      <van-button v-if="!withdrawAllowed" size="small" round plain type="primary" to="/account">查看资料</van-button>
    </section>

    <section class="panel wallet-panel channel-panel">
      <div class="section-heading">
        <h2>支付通道</h2>
        <span>只展示公开通道参数</span>
      </div>
      <van-cell-group inset>
        <van-cell v-for="channel in rechargeChannels" :key="`recharge-${channel.id}`" :title="channel.name" :label="channel.depositAddress || '后台未配置充值地址'">
          <template #value>
            <strong>{{ channel.network }}</strong>
            <small>最低 {{ money(channel.minRechargeAmount) }}</small>
          </template>
        </van-cell>
      </van-cell-group>
      <van-empty v-if="!rechargeChannels.length" description="暂无可用充值通道" />
    </section>

    <van-grid :column-num="2" gutter="12">
      <van-grid-item text="充值" icon="gold-coin-o" @click="showRecharge = true" />
      <van-grid-item text="提现" icon="cash-back-record" @click="openWithdraw" />
      <van-grid-item text="站内转账" icon="exchange" @click="showTransfer = true" />
      <van-grid-item text="刷新余额" icon="replay" @click="reload" />
    </van-grid>

    <section class="panel wallet-panel">
      <van-tabs v-model:active="activeTab" shrink>
        <van-tab title="充值" name="recharge">
          <van-cell-group inset>
            <van-cell v-for="order in rechargeOrders" :key="order.id" :title="order.orderNo" :label="order.createdAt">
              <template #value>
                <strong>{{ money(order.amount) }} {{ order.currency }}</strong>
                <small :class="['status-text', order.status.toLowerCase()]">{{ statusText(order.status) }}</small>
              </template>
            </van-cell>
          </van-cell-group>
          <van-empty v-if="!rechargeOrders.length" description="暂无充值记录" />
        </van-tab>

        <van-tab title="提现" name="withdraw">
          <van-cell-group inset>
            <van-cell v-for="order in withdrawOrders" :key="order.id" :title="order.orderNo" :label="order.address">
              <template #value>
                <strong>{{ money(order.amount) }} {{ order.currency }}</strong>
                <small :class="['status-text', order.status.toLowerCase()]">{{ statusText(order.status) }}</small>
              </template>
            </van-cell>
          </van-cell-group>
          <van-empty v-if="!withdrawOrders.length" description="暂无提现记录" />
        </van-tab>

        <van-tab title="转账" name="transfer">
          <van-cell-group inset>
            <van-cell v-for="order in transferOrders" :key="order.id" :title="order.orderNo" :label="order.createdAt">
              <template #value>
                <strong :class="order.fromUserId === session.profile?.id ? 'debit' : 'money'">
                  {{ order.fromUserId === session.profile?.id ? '-' : '+' }}{{ money(order.amount) }} {{ order.currency }}
                </strong>
                <small>{{ order.fromUserId === session.profile?.id ? `转给 #${order.toUserId}` : `来自 #${order.fromUserId}` }}</small>
              </template>
            </van-cell>
          </van-cell-group>
          <van-empty v-if="!transferOrders.length" description="暂无转账记录" />
        </van-tab>

        <van-tab title="支付订单" name="payment">
          <van-cell-group inset>
            <van-cell v-for="order in paymentOrders" :key="order.id" :title="order.orderNo" :label="order.remark || order.createdAt">
              <template #value>
                <strong>{{ paymentTypeText(order.orderType) }} {{ money(order.amount) }}</strong>
                <small>{{ paymentStatusText(order.status) }}</small>
              </template>
            </van-cell>
          </van-cell-group>
          <van-empty v-if="!paymentOrders.length" description="暂无支付订单" />
        </van-tab>

        <van-tab title="账变" name="ledger">
          <van-cell-group inset>
            <van-cell v-for="ledger in ledgers" :key="ledger.id" :title="ledger.remark ?? ledger.bizType" :label="ledger.createdAt">
              <template #value>
                <strong :class="ledger.direction === 'IN' || ledger.direction === 'UNFREEZE' ? 'money' : 'debit'">
                  {{ ledger.direction === 'IN' || ledger.direction === 'UNFREEZE' ? '+' : '-' }}{{ money(ledger.amount) }}
                </strong>
                <small>余额 {{ money(ledger.balanceAfter) }}</small>
              </template>
            </van-cell>
          </van-cell-group>
          <van-empty v-if="!ledgers.length" description="暂无账变流水" />
        </van-tab>
      </van-tabs>
    </section>

    <van-popup v-model:show="showRecharge" round position="bottom">
      <section class="wallet-form">
        <h2>提交充值订单</h2>
        <van-form @submit="submitRecharge">
          <van-field v-model="rechargeForm.amount" name="amount" label="金额" type="number" placeholder="请输入充值金额" :rules="[{ required: true, message: '请输入充值金额' }]" />
          <van-field v-model="rechargeForm.network" name="network" label="网络" placeholder="TRC20 / ERC20" :rules="[{ required: true, message: '请输入网络' }]" />
          <van-field v-model="rechargeForm.txHash" name="txHash" label="交易哈希" placeholder="选填" />
          <van-field v-model="rechargeForm.remark" name="remark" label="备注" placeholder="选填" />
          <van-button block round type="primary" native-type="submit" :loading="submitting">提交</van-button>
        </van-form>
      </section>
    </van-popup>

    <van-popup v-model:show="showWithdraw" round position="bottom">
      <section class="wallet-form">
        <h2>提交提现订单</h2>
        <div v-if="withdrawChannels.length" class="channel-note">
          可用通道：{{ withdrawChannels.map(channel => `${channel.network} 最低 ${money(channel.minWithdrawAmount)}`).join(' / ') }}
        </div>
        <van-form @submit="submitWithdraw">
          <van-field v-model="withdrawForm.amount" name="amount" label="金额" type="number" placeholder="请输入提现金额" :rules="[{ required: true, message: '请输入提现金额' }]" />
          <van-field v-model="withdrawForm.network" name="network" label="网络" placeholder="TRC20 / ERC20" :rules="[{ required: true, message: '请输入网络' }]" />
          <van-field v-model="withdrawForm.address" name="address" label="地址" placeholder="请输入收款地址" :rules="[{ required: true, message: '请输入收款地址' }]" />
          <van-field v-model="withdrawForm.fundPassword" name="fundPassword" label="资金密码" type="password" placeholder="请输入资金密码" :rules="[{ required: true, message: '请输入资金密码' }]" />
          <van-field v-model="withdrawForm.remark" name="remark" label="备注" placeholder="选填" />
          <van-button block round type="primary" native-type="submit" :loading="submitting">提交</van-button>
        </van-form>
      </section>
    </van-popup>

    <van-popup v-model:show="showTransfer" round position="bottom">
      <section class="wallet-form">
        <h2>站内转账</h2>
        <van-form @submit="submitTransfer">
          <van-field v-model="transferForm.toUserId" name="toUserId" label="收款用户ID" type="digit" placeholder="请输入收款用户 ID" :rules="[{ required: true, message: '请输入收款用户 ID' }]" />
          <van-field v-model="transferForm.amount" name="amount" label="金额" type="number" placeholder="请输入转账金额" :rules="[{ required: true, message: '请输入转账金额' }]" />
          <van-field v-model="transferForm.fundPassword" name="fundPassword" label="资金密码" type="password" placeholder="请输入资金密码" :rules="[{ required: true, message: '请输入资金密码' }]" />
          <van-field v-model="transferForm.remark" name="remark" label="备注" placeholder="选填" />
          <van-button block round type="primary" native-type="submit" :loading="submitting">确认转账</van-button>
        </van-form>
      </section>
    </van-popup>

    <BottomNav />
  </main>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { showFailToast, showSuccessToast } from 'vant'
import { api, type KycStatus, type PaymentChannelItem, type PaymentOrderItem, type PaymentOrderStatus, type PaymentOrderType, type RechargeOrder, type TransferOrderItem, type WalletLedger, type WalletOrderStatus, type WithdrawOrder } from '../api'
import BottomNav from '../components/BottomNav.vue'
import { useSessionStore } from '../stores/session'

const session = useSessionStore()
const activeTab = ref('recharge')
const showRecharge = ref(false)
const showWithdraw = ref(false)
const showTransfer = ref(false)
const submitting = ref(false)
const rechargeOrders = ref<RechargeOrder[]>([])
const withdrawOrders = ref<WithdrawOrder[]>([])
const transferOrders = ref<TransferOrderItem[]>([])
const paymentOrders = ref<PaymentOrderItem[]>([])
const ledgers = ref<WalletLedger[]>([])
const rechargeChannels = ref<PaymentChannelItem[]>([])
const withdrawChannels = ref<PaymentChannelItem[]>([])
const withdrawAllowed = computed(() => session.profile?.kycStatus === 'VERIFIED')

const rechargeForm = reactive({ amount: '', network: 'TRC20', txHash: '', remark: '' })
const withdrawForm = reactive({ amount: '', network: 'TRC20', address: '', fundPassword: '', remark: '' })
const transferForm = reactive({ toUserId: '', amount: '', fundPassword: '', remark: '' })

// 统一展示 8 位小数，和后端账务精度保持一致。
const money = (value: number) => Number(value).toFixed(8)

// 将实名状态转换为用户可理解的文案，提现准入提示和账户资料保持同一口径。
const kycText = (status: KycStatus) => ({ UNVERIFIED: '未实名', PENDING: '审核中', VERIFIED: '已通过', REJECTED: '已驳回' })[status]

// 将后端订单状态转换成用户能理解的中文状态。
const statusText = (status: WalletOrderStatus) => ({ PENDING: '待审核', APPROVED: '已通过', REJECTED: '已驳回' })[status]

// 将支付订单类型转换成前台可读文案，强调它是支付适配订单而非钱包流水。
const paymentTypeText = (type: PaymentOrderType) => ({ RECHARGE: '充值', WITHDRAW: '提现' })[type]

// 将支付订单状态转换成前台可读文案，支付订单终态不等于钱包已变动。
const paymentStatusText = (status: PaymentOrderStatus) => ({ PENDING: '待处理', PROCESSING: '处理中', COMPLETED: '已完成', FAILED: '失败', CANCELLED: '已取消' })[status]

// 同步刷新余额、通道、订单和账变，避免提交订单后页面展示旧资金状态。
const reload = async () => {
  await Promise.all([session.loadOverview(), loadRecords(), loadChannels()])
}

// 并行拉取资金记录，钱包页统一展示用户完整资金轨迹。
const loadRecords = async () => {
  const [recharges, withdraws, transfers, payments, ledgerRows] = await Promise.all([
    api.rechargeOrders(),
    api.withdrawOrders(),
    api.transferOrders(),
    api.paymentOrders(),
    api.walletLedgers(),
  ])
  rechargeOrders.value = recharges
  withdrawOrders.value = withdraws
  transferOrders.value = transfers
  paymentOrders.value = payments
  ledgers.value = ledgerRows
}

// 拉取公开支付通道。通道信息只用于展示和提交提示，不包含任何第三方凭据。
const loadChannels = async () => {
  const [recharges, withdraws] = await Promise.all([
    api.rechargePaymentChannels(),
    api.withdrawPaymentChannels(),
  ])
  rechargeChannels.value = recharges
  withdrawChannels.value = withdraws
}

// 打开提现表单前先提示实名准入要求，减少用户提交后才被后端拦截的挫败感。
const openWithdraw = () => {
  if (!withdrawAllowed.value) {
    showFailToast('完成实名审核后才能提现')
    return
  }
  showWithdraw.value = true
}

// 提交充值订单后不直接改余额，等待后台审核通过后由后端入账。
const submitRecharge = async () => {
  try {
    submitting.value = true
    await api.createRechargeOrder({ amount: Number(rechargeForm.amount), network: rechargeForm.network, txHash: rechargeForm.txHash || undefined, remark: rechargeForm.remark || undefined })
    showSuccessToast('充值订单已提交')
    showRecharge.value = false
    rechargeForm.amount = ''
    rechargeForm.txHash = ''
    rechargeForm.remark = ''
    activeTab.value = 'recharge'
    await reload()
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '提交失败')
  } finally {
    submitting.value = false
  }
}

// 提交提现订单前必须携带资金密码。后端会先校验资金密码，再进入实名校验和余额冻结。
const submitWithdraw = async () => {
  try {
    submitting.value = true
    await api.createWithdrawOrder({ amount: Number(withdrawForm.amount), network: withdrawForm.network, address: withdrawForm.address, fundPassword: withdrawForm.fundPassword, remark: withdrawForm.remark || undefined })
    showSuccessToast('提现订单已提交')
    showWithdraw.value = false
    withdrawForm.amount = ''
    withdrawForm.address = ''
    withdrawForm.fundPassword = ''
    withdrawForm.remark = ''
    activeTab.value = 'withdraw'
    await reload()
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '提交失败')
  } finally {
    submitting.value = false
  }
}

// 提交站内转账。后端按固定顺序锁定双方钱包，并分别写转出和转入流水。
const submitTransfer = async () => {
  try {
    submitting.value = true
    await api.createTransferOrder({ toUserId: Number(transferForm.toUserId), amount: Number(transferForm.amount), fundPassword: transferForm.fundPassword, remark: transferForm.remark || undefined })
    showSuccessToast('转账已完成')
    showTransfer.value = false
    transferForm.toUserId = ''
    transferForm.amount = ''
    transferForm.fundPassword = ''
    transferForm.remark = ''
    activeTab.value = 'transfer'
    await reload()
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '转账失败')
  } finally {
    submitting.value = false
  }
}

// 进入钱包页时拉取最新资金状态，避免依赖上一次缓存的会话数据。
onMounted(reload)
</script>
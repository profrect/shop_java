<template>
  <main class="app-shell with-nav">
    <van-nav-bar title="排行榜" fixed placeholder />

    <section class="ranking-hero">
      <span class="eyebrow">RANKING</span>
      <h1>收益与充值榜单</h1>
      <p>真实榜单来自平台业务聚合，运营展示数据只用于页面氛围展示，不进入钱包账务。</p>
      <div class="ranking-feed" v-if="overview?.homeEarningFeed.length">
        <span>收益动态</span>
        <van-notice-bar :scrollable="true" :text="feedText" background="transparent" color="#fff" />
      </div>
    </section>

    <van-tabs v-model:active="activeTab" sticky offset-top="46px" class="ranking-tabs">
      <van-tab title="收益榜" name="EARNING">
        <RankingList :items="earningRanking" empty-text="暂无收益排行" />
      </van-tab>
      <van-tab title="充值榜" name="RECHARGE">
        <RankingList :items="rechargeRanking" empty-text="暂无充值排行" />
      </van-tab>
      <van-tab title="任务榜" name="TASK_REWARD">
        <RankingList :items="taskRewardRanking" empty-text="暂无任务收益排行" />
      </van-tab>
    </van-tabs>

    <section class="panel ranking-note-panel">
      <h2>榜单口径</h2>
      <p>收益榜统计收入方向钱包流水，充值榜统计已审核通过充值订单，任务榜统计已结算任务记录。</p>
      <p>运营展示项会标记为“运营展示”，仅用于前台展示，不影响余额、流水和后台真实报表。</p>
      <van-button block round type="primary" :loading="loading" @click="loadOverview">刷新榜单</van-button>
    </section>

    <BottomNav />
  </main>
</template>

<script setup lang="ts">
import { computed, defineComponent, h, onMounted, ref } from 'vue'
import { showFailToast } from 'vant'
import { api, type RankingItem, type RankingOverview, type RankingType } from '../api'
import BottomNav from '../components/BottomNav.vue'

const activeTab = ref<RankingType>('EARNING')
const overview = ref<RankingOverview | null>(null)
const loading = ref(false)

// 首页滚动收益名单来自独立运营展示数据，展示时不把它当成真实钱包收益。
const feedText = computed(() => overview.value?.homeEarningFeed
  .map(item => `${item.displayName} 获得 ${money(item.amount)} USDT`)
  .join('   ·   ') ?? '')

// 收益榜使用服务端返回的真实数据和运营展示混排结果。
const earningRanking = computed(() => overview.value?.earningRanking ?? [])

// 充值榜使用已审核通过充值订单聚合，运营展示项只参与前台混排。
const rechargeRanking = computed(() => overview.value?.rechargeRanking ?? [])

// 任务榜使用已结算任务记录聚合，避免未结算任务提前进入展示收益。
const taskRewardRanking = computed(() => overview.value?.taskRewardRanking ?? [])

// 统一展示 8 位金额精度，排行榜金额和钱包、任务、充值金额保持同一显示口径。
const money = (value: number) => Number(value).toFixed(8)

// 拉取排行榜总览，前台不自行拼装真实口径，避免榜单和后端报表不一致。
const loadOverview = async () => {
  try {
    loading.value = true
    overview.value = await api.rankingOverview()
  } catch (error) {
    showFailToast(error instanceof Error ? error.message : '排行榜加载失败')
  } finally {
    loading.value = false
  }
}

const RankingList = defineComponent({
  props: {
    items: {
      type: Array<RankingItem>,
      required: true,
    },
    emptyText: {
      type: String,
      required: true,
    },
  },
  setup(props) {
    // 渲染榜单列表时保留数据来源标签，让用户能区分真实聚合和运营展示。
    return () => h('section', { class: 'panel ranking-list-panel' }, [
      props.items.length
        ? h('div', { class: 'ranking-list' }, props.items.map(item => h('div', { key: `${item.source}-${item.displayName}-${item.rankNo}`, class: 'ranking-row' }, [
          h('span', { class: ['ranking-no', item.rankNo && item.rankNo <= 3 ? 'top' : ''] }, item.rankNo ? `#${item.rankNo}` : '-'),
          h('div', { class: 'ranking-user' }, [
            h('strong', item.displayName),
            h('small', item.source === 'REAL' ? '真实业务聚合' : '运营展示'),
          ]),
          h('div', { class: 'ranking-amount' }, [
            h('strong', `${money(item.amount)} USDT`),
            h('small', item.source === 'REAL' ? 'REAL' : 'OPERATION'),
          ]),
        ])))
        : h('div', { class: 'ranking-empty' }, props.emptyText),
    ])
  },
})

// 进入排行榜页后读取总览，展示口径全部以后端返回为准。
onMounted(loadOverview)
</script>
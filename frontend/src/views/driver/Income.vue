<template>
  <div>
    <div class="page-head">
      <div>
        <h1>收益统计</h1>
        <p>平台按订单金额的 80% 结算司机收入，每日 18:00 前可申请提现</p>
      </div>
      <el-button :icon="Wallet" @click="withdraw">申请提现</el-button>
    </div>

    <div class="grid grid-4 section-gap">
      <div class="card card-pad kpi">
        <div class="k-label">今日收入</div>
        <div class="k-num">¥ {{ money(stats.incomeToday) }}</div>
        <div class="k-sub"><span class="up">今日 {{ stats.ordersToday }} 单</span></div>
      </div>
      <div class="card card-pad kpi">
        <div class="k-label">累计收入</div>
        <div class="k-num">¥ {{ money(stats.incomeTotal) }}</div>
        <div class="k-sub muted">自入驻以来累计结算</div>
      </div>
      <div class="card card-pad kpi">
        <div class="k-label">可提现余额</div>
        <div class="k-num">¥ {{ money(stats.balance) }}</div>
        <div class="k-sub muted">T+1 到账</div>
      </div>
      <div class="card card-pad kpi">
        <div class="k-label">完成订单</div>
        <div class="k-num">{{ stats.totalOrders }} <em>单</em></div>
        <div class="k-sub muted">评分 {{ stats.rating }} 分</div>
      </div>
    </div>

    <div class="card card-pad section-gap">
      <div class="card-title">
        <span>近 7 日收入趋势</span>
        <span class="sub">单位：元 / 单</span>
      </div>
      <ChartBox :option="trendOption" height="300px" />
    </div>

    <div class="grid grid-2">
      <div class="card card-pad">
        <div class="card-title"><span>收入构成</span></div>
        <ChartBox :option="pieOption" height="260px" />
      </div>
      <div class="card card-pad">
        <div class="card-title"><span>结算说明</span></div>
        <div class="rules">
          <div class="rule"><span class="idx">1</span><div><b>平台服务费</b><p>平台按订单实付金额收取 20% 服务费，其余 80% 计入司机收入。</p></div></div>
          <div class="rule"><span class="idx">2</span><div><b>结算时间</b><p>乘客支付成功后即时入账，订单取消不产生收入。</p></div></div>
          <div class="rule"><span class="idx">3</span><div><b>提现规则</b><p>单笔提现不低于 100 元，每日可提现一次，手续费全免。</p></div></div>
          <div class="rule"><span class="idx">4</span><div><b>服务考核</b><p>评分低于 4.5 分将影响派单优先级，请保持良好服务。</p></div></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Wallet } from '@element-plus/icons-vue'
import http from '../../api/http'
import ChartBox from '../../components/ChartBox.vue'
import { money } from '../../utils/format'

const stats = ref({})
const trend = ref([])

const trendOption = computed(() => ({
  grid: { left: 46, right: 20, top: 30, bottom: 30 },
  tooltip: { trigger: 'axis' },
  legend: { data: ['收入', '订单量'], right: 0, top: 0, icon: 'roundRect', itemWidth: 10, itemHeight: 10, textStyle: { color: '#8792a5', fontSize: 12 } },
  xAxis: {
    type: 'category',
    data: trend.value.map((t) => t.day),
    axisLine: { lineStyle: { color: '#e9edf4' } },
    axisTick: { show: false },
    axisLabel: { color: '#8792a5', fontSize: 12 }
  },
  yAxis: [
    { type: 'value', name: '元', nameTextStyle: { color: '#b6c0d0', fontSize: 11 }, splitLine: { lineStyle: { color: '#f1f4f9' } }, axisLabel: { color: '#8792a5', fontSize: 12 } },
    { type: 'value', name: '单', nameTextStyle: { color: '#b6c0d0', fontSize: 11 }, splitLine: { show: false }, axisLabel: { color: '#8792a5', fontSize: 12 } }
  ],
  series: [
    {
      name: '收入',
      type: 'bar',
      barWidth: 18,
      data: trend.value.map((t) => Number(t.amount).toFixed(2)),
      itemStyle: { borderRadius: [6, 6, 0, 0], color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: '#4d8bff' }, { offset: 1, color: '#b9cdfb' }] } }
    },
    {
      name: '订单量',
      type: 'line',
      yAxisIndex: 1,
      smooth: true,
      symbolSize: 7,
      data: trend.value.map((t) => t.orders),
      lineStyle: { width: 2.5, color: '#ff8a3d' },
      itemStyle: { color: '#ff8a3d' },
      areaStyle: { color: 'rgba(255,138,61,.10)' }
    }
  ]
}))

const pieOption = computed(() => {
  const total = Number(stats.value.incomeTotal || 0)
  const service = total / 0.8 - total
  return {
    tooltip: { trigger: 'item', formatter: '{b}：¥{c}（{d}%）' },
    legend: { bottom: 0, icon: 'circle', itemWidth: 8, textStyle: { color: '#8792a5', fontSize: 12 } },
    series: [
      {
        type: 'pie',
        radius: ['52%', '74%'],
        center: ['50%', '44%'],
        avoidLabelOverlap: true,
        itemStyle: { borderColor: '#fff', borderWidth: 3 },
        label: { show: false },
        data: [
          { value: total.toFixed(2), name: '司机收入（80%）', itemStyle: { color: '#2e6bf6' } },
          { value: service.toFixed(2), name: '平台服务费（20%）', itemStyle: { color: '#ffb26b' } }
        ]
      }
    ]
  }
})

function withdraw() {
  ElMessage.info('提现申请已提交，预计 T+1 个工作日到账（演示环境不产生真实资金流转）')
}

onMounted(async () => {
  stats.value = await http.get('/driver/stats')
  trend.value = await http.get('/driver/trend', { params: { days: 7 } })
})
</script>

<style scoped>
.kpi { display: flex; flex-direction: column; }
.k-label { font-size: 12.5px; color: var(--muted); }
.k-num { font-size: 27px; font-weight: 700; margin: 10px 0 8px; letter-spacing: -0.6px; }
.k-num em { font-size: 13px; font-style: normal; color: var(--muted); }
.k-sub { font-size: 12px; margin-top: auto; }
.up { color: var(--success); }
.rules { display: flex; flex-direction: column; gap: 14px; }
.rule { display: flex; gap: 12px; }
.idx { width: 22px; height: 22px; flex: 0 0 auto; border-radius: 50%; background: var(--primary-soft); color: var(--primary); font-size: 12px; display: grid; place-items: center; font-weight: 600; }
.rule b { font-size: 13.5px; }
.rule p { font-size: 12.5px; color: var(--muted); line-height: 1.7; margin: 3px 0 0; }
</style>

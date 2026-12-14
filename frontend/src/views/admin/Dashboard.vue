<template>
  <div>
    <div class="page-head">
      <div>
        <h1>数据看板</h1>
        <p>平台运营核心指标概览 · 数据更新于 {{ now }}</p>
      </div>
      <div class="head-actions">
        <el-button @click="exportReport">导出 Excel 报表</el-button>
        <el-button :icon="Refresh" @click="load">刷新数据</el-button>
      </div>
    </div>

    <!-- KPI -->
    <div class="grid grid-4 section-gap">
      <div class="card kpi">
        <div class="k-top">
          <div>
            <div class="k-label">累计订单</div>
            <div class="k-num">{{ d.orderCount }}</div>
          </div>
          <div class="k-ico i-blue"><el-icon><Tickets /></el-icon></div>
        </div>
        <div class="k-foot">
          <span class="pill">今日 +{{ d.orderToday }}</span>
          <span class="muted">已完成 {{ d.statusCount?.finished || 0 }} 单</span>
        </div>
      </div>

      <div class="card kpi">
        <div class="k-top">
          <div>
            <div class="k-label">今日成交额</div>
            <div class="k-num"><em>¥</em>{{ money(d.amountToday) }}</div>
          </div>
          <div class="k-ico i-orange"><el-icon><Money /></el-icon></div>
        </div>
        <div class="k-foot">
          <span class="muted">本月 ¥{{ money(d.amountMonth) }}</span>
          <span class="muted">抽成 ¥{{ money(d.amountMonth * 0.2) }}</span>
        </div>
      </div>

      <div class="card kpi">
        <div class="k-top">
          <div>
            <div class="k-label">注册乘客</div>
            <div class="k-num">{{ d.passengerCount }}</div>
          </div>
          <div class="k-ico i-green"><el-icon><User /></el-icon></div>
        </div>
        <div class="k-foot">
          <span class="muted">月活跃 {{ Math.round(d.passengerCount * 0.8) }} 人</span>
        </div>
      </div>

      <div class="card kpi">
        <div class="k-top">
          <div>
            <div class="k-label">认证司机</div>
            <div class="k-num">{{ d.driverApproved }}<span class="unit">/{{ d.driverCount }}</span></div>
          </div>
          <div class="k-ico i-purple"><el-icon><Van /></el-icon></div>
        </div>
        <div class="k-foot">
          <span class="pill warn" v-if="d.driverPending">待审核 {{ d.driverPending }}</span>
          <span class="muted">服务评分 {{ d.avgScore }}</span>
        </div>
      </div>
    </div>

    <!-- 趋势 + 状态分布 -->
    <div class="row-main section-gap">
      <div class="card card-pad">
        <div class="card-title">
          <span>近 14 日订单与成交趋势</span>
          <div class="legend-tip">
            <span><i class="dot-b"></i>订单量</span>
            <span><i class="dot-o"></i>成交额</span>
          </div>
        </div>
        <ChartBox :option="trendOption" height="286px" />
      </div>

      <div class="card card-pad">
        <div class="card-title"><span>订单状态分布</span></div>
        <ChartBox :option="statusOption" height="230px" />
        <div class="status-list">
          <div><span class="status-dot st-wait">待接单</span><b>{{ d.statusCount?.waiting || 0 }}</b></div>
          <div><span class="status-dot st-accept">司机接驾</span><b>{{ d.statusCount?.accepted || 0 }}</b></div>
          <div><span class="status-dot st-run">行程中</span><b>{{ d.statusCount?.running || 0 }}</b></div>
          <div><span class="status-dot st-done">已完成</span><b>{{ d.statusCount?.finished || 0 }}</b></div>
          <div><span class="status-dot st-cancel">已取消</span><b>{{ d.statusCount?.canceled || 0 }}</b></div>
        </div>
      </div>
    </div>

    <!-- 车型 + 司机排行 -->
    <div class="row-main section-gap">
      <div class="card card-pad">
        <div class="card-title"><span>车型订单占比</span><span class="sub">按历史订单统计</span></div>
        <ChartBox :option="carTypeOption" height="260px" />
      </div>
      <div class="card card-pad">
        <div class="card-title"><span>司机流水排行 TOP6</span><span class="sub">单位：元</span></div>
        <ChartBox :option="topOption" height="260px" />
      </div>
    </div>

    <!-- 热门起点 + 最近订单 -->
    <div class="row-main">
      <div class="card card-pad">
        <div class="card-title"><span>热门上车点 TOP5</span></div>
        <div class="hot-list">
          <div v-for="(h, i) in d.hotStarts || []" :key="h.name" class="hot">
            <span class="rank" :class="'r' + (i + 1)">{{ i + 1 }}</span>
            <span class="hot-name">{{ h.name }}</span>
            <div class="bar"><i :style="{ width: (h.c / (d.hotStarts[0]?.c || 1)) * 100 + '%' }"></i></div>
            <span class="hot-c">{{ h.c }} 单</span>
          </div>
        </div>
      </div>

      <div class="card card-pad">
        <div class="card-title">
          <span>最新订单</span>
          <el-button text type="primary" size="small" @click="$router.push('/admin/orders')">查看全部</el-button>
        </div>
        <el-table :data="latest" style="width: 100%" size="small">
          <el-table-column prop="orderNo" label="订单号" width="140">
            <template #default="{ row }"><span class="mono">{{ row.orderNo }}</span></template>
          </el-table-column>
          <el-table-column label="行程" min-width="200">
            <template #default="{ row }">
              <div class="tiny-route">{{ row.startAddr }} → {{ row.endAddr }}</div>
            </template>
          </el-table-column>
          <el-table-column label="金额" width="96" align="right">
            <template #default="{ row }"><span class="price">¥{{ money(row.actualPrice || row.estimatedPrice) }}</span></template>
          </el-table-column>
          <el-table-column label="状态" width="92">
            <template #default="{ row }">
              <span class="status-dot" :class="statusCls(row.status)">{{ statusText(row.status) }}</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import http from '../../api/http'
import ChartBox from '../../components/ChartBox.vue'
import { money, statusCls, statusText } from '../../utils/format'

const d = ref({ statusCount: {}, trend: [], carTypeStat: [], topDrivers: [], hotStarts: [] })
const latest = ref([])
const d0 = new Date()
const pad = (n) => String(n).padStart(2, '0')
const now = `${d0.getFullYear()}/${d0.getMonth() + 1}/${d0.getDate()} ${pad(d0.getHours())}:${pad(d0.getMinutes())}`

const trendOption = computed(() => ({
  grid: { left: 48, right: 46, top: 24, bottom: 28 },
  tooltip: { trigger: 'axis' },
  xAxis: {
    type: 'category',
    data: (d.value.trend || []).map((t) => t.day),
    axisLine: { lineStyle: { color: '#e9edf4' } },
    axisTick: { show: false },
    axisLabel: { color: '#8792a5', fontSize: 11.5 }
  },
  yAxis: [
    { type: 'value', splitLine: { lineStyle: { color: '#f1f4f9' } }, axisLabel: { color: '#8792a5', fontSize: 11.5 } },
    { type: 'value', splitLine: { show: false }, axisLabel: { color: '#8792a5', fontSize: 11.5 } }
  ],
  series: [
    {
      name: '订单量',
      type: 'bar',
      barWidth: 13,
      data: (d.value.trend || []).map((t) => t.orders),
      itemStyle: {
        borderRadius: [5, 5, 0, 0],
        color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: '#6d9bff' }, { offset: 1, color: '#d3e0ff' }] }
      }
    },
    {
      name: '成交额',
      type: 'line',
      yAxisIndex: 1,
      smooth: true,
      symbol: 'circle',
      symbolSize: 6,
      data: (d.value.trend || []).map((t) => Number(t.amount).toFixed(0)),
      lineStyle: { width: 2.4, color: '#ff8a3d' },
      itemStyle: { color: '#ff8a3d' }
    }
  ]
}))

const statusOption = computed(() => {
  const s = d.value.statusCount || {}
  return {
    tooltip: { trigger: 'item' },
    series: [
      {
        type: 'pie',
        radius: ['58%', '80%'],
        center: ['50%', '46%'],
        label: { show: false },
        itemStyle: { borderColor: '#fff', borderWidth: 3 },
        data: [
          { value: s.finished || 0, name: '已完成', itemStyle: { color: '#12b76a' } },
          { value: s.running || 0, name: '行程中', itemStyle: { color: '#7a5af8' } },
          { value: s.accepted || 0, name: '接驾中', itemStyle: { color: '#2e6bf6' } },
          { value: s.waiting || 0, name: '待接单', itemStyle: { color: '#f5a623' } },
          { value: s.canceled || 0, name: '已取消', itemStyle: { color: '#d7dde8' } }
        ]
      }
    ]
  }
})

const carTypeOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}：{c} 单（{d}%）' },
  legend: { orient: 'vertical', right: 10, top: 'center', icon: 'circle', itemWidth: 8, itemHeight: 8, textStyle: { color: '#8792a5', fontSize: 12 } },
  series: [
    {
      type: 'pie',
      radius: ['46%', '68%'],
      center: ['34%', '50%'],
      label: { show: false },
      itemStyle: { borderColor: '#fff', borderWidth: 2 },
      data: (d.value.carTypeStat || []).map((c, i) => ({
        name: c.name,
        value: c.total,
        itemStyle: { color: ['#2e6bf6', '#6d9bff', '#a9c3ff', '#ffb26b', '#ff8a3d'][i % 5] }
      }))
    }
  ]
}))

const topOption = computed(() => {
  const arr = [...(d.value.topDrivers || [])].reverse()
  return {
    grid: { left: 62, right: 46, top: 10, bottom: 10 },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    xAxis: { type: 'value', splitLine: { lineStyle: { color: '#f1f4f9' } }, axisLabel: { color: '#8792a5', fontSize: 11 } },
    yAxis: { type: 'category', data: arr.map((t) => t.name), axisLine: { show: false }, axisTick: { show: false }, axisLabel: { color: '#5b6779', fontSize: 12 } },
    series: [
      {
        type: 'bar',
        barWidth: 12,
        data: arr.map((t) => Number(t.amount).toFixed(0)),
        label: { show: true, position: 'right', fontSize: 11, color: '#8792a5', formatter: '¥{c}' },
        itemStyle: {
          borderRadius: [0, 6, 6, 0],
          color: { type: 'linear', x: 0, y: 0, x2: 1, y2: 0, colorStops: [{ offset: 0, color: '#ffc48f' }, { offset: 1, color: '#ff8a3d' }] }
        }
      }
    ]
  }
})

async function load() {
  d.value = await http.get('/admin/dashboard')
  const res = await http.get('/admin/orders', { params: { page: 1, size: 5 } })
  latest.value = res.rows
}

async function exportReport() {
  try {
    const token = localStorage.getItem('nc_token')
    const res = await fetch('/api/admin/report/export', {
      headers: token ? { Authorization: `Bearer ${token}` } : {}
    })
    if (!res.ok) throw new Error('HTTP ' + res.status)
    const blob = await res.blob()
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = '悠悠网约车运营报表.xlsx'
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    URL.revokeObjectURL(url)
    ElMessage.success('运营报表已导出')
  } catch (e) {
    ElMessage.error('导出失败：' + e.message)
  }
}

onMounted(load)
</script>

<style scoped>
.kpi { padding: 18px 20px; }
.k-top { display: flex; justify-content: space-between; align-items: flex-start; }
.k-label { font-size: 12.5px; color: var(--muted); }
.k-num { font-size: 28px; font-weight: 700; margin-top: 8px; letter-spacing: -0.8px; }
.k-num em { font-size: 15px; font-style: normal; margin-right: 2px; }
.k-num .unit { font-size: 14px; color: #b6c0d0; font-weight: 500; }
.k-ico { width: 40px; height: 40px; border-radius: 11px; display: grid; place-items: center; font-size: 18px; }
.i-blue { background: #ebf1ff; color: #2e6bf6; }
.i-orange { background: #fff2e8; color: #ff8a3d; }
.i-green { background: #e9f8f0; color: #12b76a; }
.i-purple { background: #f2eeff; color: #7a5af8; }
.k-foot { display: flex; align-items: center; gap: 10px; margin-top: 14px; font-size: 12px; }
.pill { background: #e9f8f0; color: #0e9f5c; padding: 2px 8px; border-radius: 6px; font-size: 11.5px; }
.pill.warn { background: #fff6e6; color: #d97706; }

.row-main { display: grid; grid-template-columns: minmax(0, 1.55fr) minmax(0, 1fr); gap: 16px; }

.legend-tip { display: flex; gap: 14px; font-size: 12px; color: var(--muted); font-weight: 400; }
.legend-tip i { display: inline-block; width: 8px; height: 8px; border-radius: 3px; margin-right: 5px; }
.dot-b { background: #6d9bff; }
.dot-o { background: #ff8a3d; }

.status-list { display: flex; flex-direction: column; gap: 8px; margin-top: 6px; }
.status-list > div { display: flex; justify-content: space-between; font-size: 13px; padding: 4px 2px; border-bottom: 1px dashed #f0f3f8; }
.status-list > div:last-child { border: none; }

.hot-list { display: flex; flex-direction: column; gap: 13px; }
.hot { display: flex; align-items: center; gap: 12px; font-size: 13px; }
.rank { width: 20px; height: 20px; border-radius: 6px; display: grid; place-items: center; font-size: 11px; font-weight: 700; background: #f1f4f9; color: #8c97a9; }
.rank.r1 { background: #fff1e6; color: #e8730d; }
.rank.r2 { background: #f0f4ff; color: #2e6bf6; }
.rank.r3 { background: #e9f8f0; color: #12b76a; }
.hot-name { width: 190px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; color: #33405a; }
.bar { flex: 1; height: 6px; background: #f1f4f9; border-radius: 6px; overflow: hidden; }
.bar i { display: block; height: 100%; border-radius: 6px; background: linear-gradient(90deg, #b9cdfb, #2e6bf6); }
.hot-c { width: 52px; text-align: right; color: var(--muted); font-size: 12px; }

.tiny-route { font-size: 12.5px; color: #4a5770; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

@media (max-width: 1360px) {
  .row-main { grid-template-columns: 1fr; }
}
</style>

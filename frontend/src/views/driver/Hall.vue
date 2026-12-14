<template>
  <div>
    <div class="page-head">
      <div>
        <h1>接单大厅</h1>
        <p>出车后即可接收平台派单，接单后请尽快前往乘客上车点</p>
      </div>
      <div class="online-box">
        <span class="label">{{ stats.online === 1 ? '出车中' : '已收车' }}</span>
        <el-switch v-model="online" :active-value="1" :inactive-value="0" size="large" @change="toggleOnline" />
      </div>
    </div>

    <div class="grid grid-4 section-gap">
      <div class="card card-pad mini">
        <div class="m-icon i1"><el-icon><Money /></el-icon></div>
        <div>
          <div class="m-label">今日收入</div>
          <div class="m-num">¥ {{ money(stats.incomeToday) }}</div>
        </div>
      </div>
      <div class="card card-pad mini">
        <div class="m-icon i2"><el-icon><Tickets /></el-icon></div>
        <div>
          <div class="m-label">今日完成</div>
          <div class="m-num">{{ stats.ordersToday }} <em>单</em></div>
        </div>
      </div>
      <div class="card card-pad mini">
        <div class="m-icon i3"><el-icon><Star /></el-icon></div>
        <div>
          <div class="m-label">服务评分</div>
          <div class="m-num">{{ stats.rating }} <em>分</em></div>
        </div>
      </div>
      <div class="card card-pad mini">
        <div class="m-icon i4"><el-icon><Wallet /></el-icon></div>
        <div>
          <div class="m-label">账户余额</div>
          <div class="m-num">¥ {{ money(stats.balance) }}</div>
        </div>
      </div>
    </div>

    <!-- 进行中订单 -->
    <div class="card card-pad section-gap current" v-if="currentOrder">
      <div class="cur-head">
        <div class="cur-title">
          <span class="pulse"></span>
          {{ currentOrder.status === 1 ? '乘客等待接驾' : '行程进行中' }}
        </div>
        <span class="mono muted">{{ currentOrder.orderNo }}</span>
      </div>

      <div class="cur-body">
        <div class="cur-route">
          <div class="cr-line">
            <i class="dot green"></i>
            <div>
              <div class="cr-label">上车点</div>
              <div class="cr-addr">{{ currentOrder.startAddr }}</div>
            </div>
          </div>
          <div class="cr-line">
            <i class="dot orange"></i>
            <div>
              <div class="cr-label">目的地</div>
              <div class="cr-addr">{{ currentOrder.endAddr }}</div>
            </div>
          </div>
        </div>
        <div class="cur-side">
          <div class="cs-row"><span class="muted">乘客</span><span>{{ currentOrder.passengerName }}</span></div>
          <div class="cs-row"><span class="muted">车型</span><span>{{ currentOrder.carTypeName }}</span></div>
          <div class="cs-row"><span class="muted">里程</span><span>{{ currentOrder.distance }} 公里</span></div>
          <div class="cs-price price">¥ {{ money(currentOrder.estimatedPrice) }}</div>
        </div>
      </div>

      <div class="cur-actions">
        <el-button v-if="currentOrder.status === 1" type="primary" size="large" @click="start">
          乘客已上车，开始行程
        </el-button>
        <el-button v-if="currentOrder.status === 2" type="primary" size="large" @click="finish">
          到达目的地，结束行程
        </el-button>
        <el-button size="large" @click="callPassenger">联系乘客</el-button>
      </div>
    </div>

    <!-- 待接单列表 -->
    <div class="card card-pad">
      <div class="card-title">
        <span>附近的订单</span>
        <span class="sub">共 {{ pending.length }} 单，按下单时间排序</span>
      </div>

      <div class="pending" v-loading="loading">
        <div v-for="o in pending" :key="o.id" class="p-card">
          <div class="p-top">
            <el-tag size="small" effect="light" type="warning">待接单</el-tag>
            <span class="p-time muted">{{ dt(o.createTime) }}</span>
            <span class="p-price price">¥ {{ money(o.estimatedPrice) }}</span>
          </div>
          <div class="p-route">
            <div class="pr-line"><i class="dot green"></i>{{ o.startAddr }}</div>
            <div class="pr-line"><i class="dot orange"></i>{{ o.endAddr }}</div>
          </div>
          <div class="p-meta">
            <span>{{ o.carTypeName }}</span>
            <span>{{ o.distance }} 公里</span>
            <span>约 {{ o.duration }} 分钟</span>
          </div>
          <el-button type="primary" class="p-btn" :disabled="!!currentOrder" @click="accept(o)">
            {{ currentOrder ? '有进行中订单' : '立即接单' }}
          </el-button>
        </div>
        <el-empty v-if="!loading && !pending.length" description="暂无待接单，请稍候刷新" :image-size="90" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, onUnmounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../../api/http'
import { dt, money } from '../../utils/format'

const stats = ref({})
const online = ref(1)
const pending = ref([])
const currentOrder = ref(null)
const loading = ref(false)
let timer = null

async function loadAll() {
  loading.value = true
  try {
    stats.value = await http.get('/driver/stats')
    online.value = stats.value.online
    pending.value = await http.get('/orders/pending')
    currentOrder.value = await http.get('/orders/current')
  } finally {
    loading.value = false
  }
}

async function toggleOnline(v) {
  await http.post('/driver/online', { online: v })
  ElMessage.success(v === 1 ? '已出车，开始接收订单' : '已收车')
}

async function accept(o) {
  await http.post(`/orders/${o.id}/accept`)
  ElMessage.success('接单成功，请前往上车点')
  loadAll()
}

async function start() {
  await http.post(`/orders/${currentOrder.value.id}/start`)
  ElMessage.success('行程已开始')
  loadAll()
}

async function finish() {
  await ElMessageBox.confirm('确认已到达目的地并结束行程？系统将自动结算车费。', '结束行程')
  const res = await http.post(`/orders/${currentOrder.value.id}/finish`)
  ElMessageBox.alert(
    `本次行程车费 ¥${money(res.price)}，${res.payStatus === 1 ? '已从乘客账户自动扣除，您将获得 80% 收入。' : '乘客余额不足，等待乘客补付。'}`,
    '行程结束',
    { confirmButtonText: '知道了' }
  )
  loadAll()
}

function callPassenger() {
  ElMessage.info(`正在呼叫乘客 ${currentOrder.value.passengerPhone}`)
}

onMounted(() => {
  loadAll()
  timer = setInterval(() => {
    if (!currentOrder.value) loadAll()
  }, 15000)
})

onUnmounted(() => timer && clearInterval(timer))
</script>

<style scoped>
.online-box { display: flex; align-items: center; gap: 12px; background: #fff; border: 1px solid var(--line); border-radius: 12px; padding: 8px 16px; }
.online-box .label { font-size: 13px; font-weight: 600; }

.mini { display: flex; align-items: center; gap: 14px; }
.m-icon { width: 42px; height: 42px; border-radius: 12px; display: grid; place-items: center; font-size: 18px; }
.i1 { background: #fff2e8; color: #ff8a3d; }
.i2 { background: #ebf1ff; color: #2e6bf6; }
.i3 { background: #fdf4e3; color: #d99b21; }
.i4 { background: #e9f8f0; color: #12b76a; }
.m-label { font-size: 12px; color: var(--muted); }
.m-num { font-size: 20px; font-weight: 700; margin-top: 3px; letter-spacing: -0.4px; }
.m-num em { font-size: 12px; font-style: normal; color: var(--muted); }

.current { border: 1px solid #cddcfd; background: linear-gradient(135deg, #fbfdff, #f4f8ff); }
.cur-head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.cur-title { display: flex; align-items: center; gap: 9px; font-size: 15px; font-weight: 600; }
.pulse { width: 9px; height: 9px; border-radius: 50%; background: var(--primary); box-shadow: 0 0 0 0 rgba(46, 107, 246, 0.5); animation: pulse 1.8s infinite; }
@keyframes pulse { 0% { box-shadow: 0 0 0 0 rgba(46,107,246,.45);} 70% { box-shadow: 0 0 0 10px rgba(46,107,246,0);} 100% { box-shadow: 0 0 0 0 rgba(46,107,246,0);} }
.cur-body { display: flex; gap: 26px; }
.cur-route { flex: 1; }
.cr-line { display: flex; gap: 10px; padding: 7px 0; }
.dot { width: 8px; height: 8px; border-radius: 50%; margin-top: 5px; flex: 0 0 auto; }
.dot.green { background: #12b76a; }
.dot.orange { background: #ff8a3d; }
.cr-label { font-size: 11px; color: var(--muted); }
.cr-addr { font-size: 14px; margin-top: 2px; }
.cur-side { width: 220px; border-left: 1px dashed #d6e2f8; padding-left: 24px; }
.cs-row { display: flex; justify-content: space-between; font-size: 13px; padding: 5px 0; }
.cs-price { font-size: 24px; text-align: right; margin-top: 8px; }
.cur-actions { margin-top: 18px; display: flex; gap: 10px; }

.pending { display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); gap: 14px; min-height: 120px; }
.p-card { border: 1px solid var(--line); border-radius: 13px; padding: 16px; transition: all 0.16s; }
.p-card:hover { border-color: #c9d8f8; box-shadow: 0 8px 20px rgba(46,107,246,.07); }
.p-top { display: flex; align-items: center; gap: 10px; margin-bottom: 12px; }
.p-time { font-size: 11.5px; margin-left: auto; }
.p-price { font-size: 17px; }
.pr-line { display: flex; align-items: center; gap: 8px; font-size: 13px; padding: 4px 0; }
.p-meta { display: flex; gap: 14px; font-size: 12px; color: var(--muted); margin: 10px 0 14px; }
.p-btn { width: 100%; border-radius: 9px; }
</style>

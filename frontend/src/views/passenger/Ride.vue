<template>
  <div class="ride">
    <!-- 地图区 -->
    <div class="map-wrap">
      <MapCanvas
        :start-label="activeOrder ? activeOrder.startAddr : startName"
        :end-label="activeOrder ? activeOrder.endAddr : endName"
        :distance="activeOrder ? activeOrder.distance : activePrice?.distance" />
      <div class="float-card">
        <div class="fc-title">附近运力</div>
        <div class="fc-row">
          <div class="fc-num">{{ onlineDrivers }}</div>
          <div class="fc-label">在线司机</div>
        </div>
        <div class="fc-split"></div>
        <div class="fc-row">
          <div class="fc-num">{{ prices.length }}</div>
          <div class="fc-label">可选车型</div>
        </div>
      </div>
    </div>

    <!-- 右侧面板 -->
    <aside class="panel">
      <!-- 无进行中订单：叫车表单 -->
      <template v-if="!activeOrder">
        <div class="panel-head">
          <h2>您要去哪儿？</h2>
          <el-tag round effect="plain" size="small">现在用车</el-tag>
        </div>

        <div class="addr-box">
          <div class="addr-line">
            <span class="dot green"></span>
            <el-select v-model="startName" filterable placeholder="选择上车点" class="addr-select">
              <el-option v-for="p in places" :key="p.name" :label="p.name" :value="p.name" />
            </el-select>
          </div>
          <div class="addr-divider"></div>
          <div class="addr-line">
            <span class="dot orange"></span>
            <el-select v-model="endName" filterable placeholder="选择目的地" class="addr-select">
              <el-option v-for="p in places" :key="p.name" :label="p.name" :value="p.name" />
            </el-select>
          </div>
          <div class="swap" @click="swap"><el-icon><Switch /></el-icon></div>
        </div>

        <div class="car-list" v-loading="loadingPrice">
          <div class="car-head">
            <span>选择车型</span>
            <span class="muted" v-if="activePrice">
              约 {{ activePrice.distance }} 公里 · {{ activePrice.duration }} 分钟
            </span>
          </div>
          <div
            v-for="item in prices"
            :key="item.carTypeId"
            class="car-item"
            :class="{ selected: selected === item.carTypeId }"
            @click="selected = item.carTypeId"
          >
            <div class="car-ico" :class="'ico-' + item.icon">
              <svg v-if="item.icon === 'share'" viewBox="0 0 24 24" width="22" height="22">
                <path d="M8 11a3 3 0 100-6 3 3 0 000 6zm8 0a3 3 0 100-6 3 3 0 000 6zM2 19c0-3 2.7-5 6-5s6 2 6 5v1H2v-1zm12.5-5c3 0 5.5 1.8 5.5 4.6V20h-5v-1c0-1.7-.7-3.2-1.8-4.3.4-.1.8-.2 1.3-.2z" fill="currentColor"/>
              </svg>
              <svg v-else viewBox="0 0 24 24" width="24" height="24">
                <path d="M5 11l1.5-4.2A2 2 0 018.4 5.5h7.2a2 2 0 011.9 1.3L19 11h.5a1.5 1.5 0 011.5 1.5V17a1 1 0 01-1 1h-1.2a2.3 2.3 0 01-4.6 0H9.8a2.3 2.3 0 01-4.6 0H4a1 1 0 01-1-1v-4.5A1.5 1.5 0 014.5 11H5zm2.2-.5h9.6l-1-2.8a.6.6 0 00-.5-.4H8.7a.6.6 0 00-.6.4l-.9 2.8zM6.9 16.4a.9.9 0 100-1.8.9.9 0 000 1.8zm10.2 0a.9.9 0 100-1.8.9.9 0 000 1.8z" fill="currentColor"/>
              </svg>
            </div>
            <div class="car-info">
              <div class="car-name">
                {{ item.name }}
                <el-tag v-if="item.icon === 'luxury'" size="small" type="warning" effect="light" round>豪华</el-tag>
              </div>
              <div class="car-desc">{{ item.description }}</div>
            </div>
            <div class="car-price">
              <span class="cur">¥</span>{{ Number(item.price).toFixed(2) }}
            </div>
          </div>
        </div>

        <div class="fee-line" v-if="activePrice">
          <span>预计费用 <b class="price">¥ {{ Number(activePrice.price).toFixed(2) }}</b></span>
          <el-tooltip content="起步价含3公里，超出部分按里程计费；23:00-06:00 实行夜间加价" placement="top">
            <el-icon class="q"><QuestionFilled /></el-icon>
          </el-tooltip>
        </div>

        <el-button type="primary" size="large" class="call-btn" :loading="calling" @click="call">
          立即叫车
        </el-button>
        <p class="tips">下单即表示同意《平台计价规则》与《乘客服务协议》</p>
      </template>

      <!-- 有进行中订单：行程状态 -->
      <template v-else>
        <div class="trip-head">
          <div class="trip-status">
            <span class="pulse" :class="'p' + activeOrder.status"></span>
            {{ statusText }}
          </div>
          <span class="order-no mono">{{ activeOrder.orderNo }}</span>
        </div>

        <div class="trip-progress">
          <div class="step" :class="{ on: activeOrder.status >= 0 }">
            <i></i><span>等待接单</span>
          </div>
          <div class="step" :class="{ on: activeOrder.status >= 1 }">
            <i></i><span>司机接驾</span>
          </div>
          <div class="step" :class="{ on: activeOrder.status >= 2 }">
            <i></i><span>行程中</span>
          </div>
          <div class="step" :class="{ on: activeOrder.status >= 3 }">
            <i></i><span>已完成</span>
          </div>
        </div>

        <div class="driver-card" v-if="activeOrder.driverName">
          <el-avatar :size="44" class="d-avatar">{{ activeOrder.driverName?.slice(0, 1) }}</el-avatar>
          <div class="d-info">
            <div class="d-name">
              {{ activeOrder.driverName }}
              <span class="d-score"><el-icon><StarFilled /></el-icon>{{ activeOrder.driverRating }}</span>
            </div>
            <div class="d-car">{{ activeOrder.plateNo }} · {{ activeOrder.brand }} {{ activeOrder.color }}</div>
          </div>
          <div class="d-call"><el-icon><PhoneFilled /></el-icon></div>
        </div>

        <div class="route-info">
          <div class="ri-line">
            <span class="dot green"></span>
            <div>
              <div class="ri-label">上车点</div>
              <div class="ri-addr">{{ activeOrder.startAddr }}</div>
            </div>
          </div>
          <div class="ri-line">
            <span class="dot orange"></span>
            <div>
              <div class="ri-label">目的地</div>
              <div class="ri-addr">{{ activeOrder.endAddr }}</div>
            </div>
          </div>
        </div>

        <div class="amount">
          <div class="am-row"><span class="muted">预估里程</span><span>{{ activeOrder.distance }} 公里</span></div>
          <div class="am-row"><span class="muted">预估时长</span><span>{{ activeOrder.duration }} 分钟</span></div>
          <div class="am-row"><span class="muted">车型</span><span>{{ activeOrder.carTypeName }}</span></div>
          <div class="am-total">
            <span>预估费用</span>
            <b class="price">¥ {{ Number(activeOrder.estimatedPrice).toFixed(2) }}</b>
          </div>
        </div>

        <div class="trip-actions">
          <el-button v-if="activeOrder.status === 0" class="ghost" @click="cancel">取消叫车</el-button>
          <el-button v-if="activeOrder.status === 1" class="ghost" @click="cancel">取消订单</el-button>
          <el-button v-if="activeOrder.status === 3" type="primary" @click="$router.push('/passenger/orders')">
            查看行程并支付
          </el-button>
          <div v-if="activeOrder.status === 2" class="running-tip">
            司机正在送您前往目的地，到达后费用将自动结算
          </div>
        </div>
      </template>
    </aside>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../../api/http'
import MapCanvas from '../../components/MapCanvas.vue'

const places = ref([])
const startName = ref('')
const endName = ref('')
const prices = ref([])
const selected = ref(null)
const loadingPrice = ref(false)
const calling = ref(false)
const activeOrder = ref(null)
const onlineDrivers = ref(3)
let timer = null

const startPlace = computed(() => places.value.find((p) => p.name === startName.value))
const endPlace = computed(() => places.value.find((p) => p.name === endName.value))
const activePrice = computed(() => prices.value.find((p) => p.carTypeId === selected.value))

const statusText = computed(() => {
  const s = activeOrder.value?.status
  return ['正在为您寻找附近的司机…', '司机已接单，正在赶来', '行程进行中', '行程已结束', '订单已取消'][s] || ''
})

async function loadPlaces() {
  places.value = await http.get('/public/places')
  startName.value = '珠江新城花城汇'
  endName.value = '广州塔售票处'
}

async function loadPrices() {
  if (!startPlace.value || !endPlace.value) return
  loadingPrice.value = true
  try {
    prices.value = await http.get('/public/price-list', {
      params: {
        sLng: startPlace.value.lng,
        sLat: startPlace.value.lat,
        eLng: endPlace.value.lng,
        eLat: endPlace.value.lat
      }
    })
    if (!prices.value.some((p) => p.carTypeId === selected.value)) {
      selected.value = prices.value[0]?.carTypeId
    }
  } finally {
    loadingPrice.value = false
  }
}

async function loadActive() {
  const res = await http.get('/orders/mine', { params: { page: 1, size: 8 } })
  const running = res.rows.find((o) => [0, 1, 2].includes(o.status))
  if (running) {
    const detail = await http.get(`/orders/${running.id}`)
    activeOrder.value = detail
    startPolling()
  } else {
    activeOrder.value = null
  }
}

function startPolling() {
  stopPolling()
  timer = setInterval(async () => {
    if (!activeOrder.value) return
    try {
      const d = await http.get(`/orders/${activeOrder.value.id}`)
      activeOrder.value = d
      if ([2, 3, 4].includes(d.status)) {
        stopPolling()
      }
    } catch (e) {
      stopPolling()
    }
  }, 5000)
}

function stopPolling() {
  if (timer) clearInterval(timer)
  timer = null
}

async function call() {
  if (!startPlace.value || !endPlace.value) {
    ElMessage.warning('请选择上车点和目的地')
    return
  }
  if (startName.value === endName.value) {
    ElMessage.warning('上车点与目的地不能相同')
    return
  }
  calling.value = true
  try {
    const order = await http.post('/orders', {
      carTypeId: selected.value,
      startAddr: startPlace.value.name,
      startLng: startPlace.value.lng,
      startLat: startPlace.value.lat,
      endAddr: endPlace.value.name,
      endLng: endPlace.value.lng,
      endLat: endPlace.value.lat
    })
    activeOrder.value = order
    startPolling()
    ElMessage.success('下单成功，正在为您派单')
  } finally {
    calling.value = false
  }
}

async function cancel() {
  await ElMessageBox.confirm('确定要取消本次叫车吗？', '取消订单', { type: 'warning' })
  await http.post(`/orders/${activeOrder.value.id}/cancel`, { reason: '乘客主动取消' })
  activeOrder.value = null
  stopPolling()
  ElMessage.success('订单已取消')
}

function swap() {
  const t = startName.value
  startName.value = endName.value
  endName.value = t
}

watch([startName, endName], loadPrices)

onMounted(async () => {
  await loadPlaces()
  await loadPrices()
  await loadActive()
})

onUnmounted(stopPolling)
</script>

<style scoped>
.ride {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 392px;
  gap: 16px;
  height: calc(100vh - 64px - 54px);
}

.map-wrap {
  position: relative;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: var(--shadow);
}

.float-card {
  position: absolute;
  left: 16px;
  top: 16px;
  background: rgba(255, 255, 255, 0.94);
  backdrop-filter: blur(10px);
  border-radius: 14px;
  padding: 14px 18px;
  display: flex;
  align-items: center;
  gap: 18px;
  box-shadow: 0 8px 22px rgba(18, 26, 38, 0.1);
}

.fc-title {
  font-size: 12px;
  color: var(--muted);
  margin-bottom: 3px;
}

.fc-num {
  font-size: 19px;
  font-weight: 700;
  letter-spacing: -0.5px;
}

.fc-label {
  font-size: 11.5px;
  color: var(--muted);
}

.fc-split {
  width: 1px;
  height: 30px;
  background: var(--line);
}

.panel {
  background: #fff;
  border-radius: 16px;
  padding: 22px;
  box-shadow: var(--shadow);
  overflow-y: auto;
  display: flex;
  flex-direction: column;
}

.panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;
}

.panel-head h2 {
  font-size: 19px;
  margin: 0;
  letter-spacing: -0.3px;
}

.addr-box {
  position: relative;
  background: #f7f9fd;
  border: 1px solid var(--line);
  border-radius: 12px;
  padding: 6px 14px;
}

.addr-line {
  display: flex;
  align-items: center;
  gap: 10px;
  height: 46px;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  flex: 0 0 auto;
}

.dot.green { background: #12b76a; box-shadow: 0 0 0 3px rgba(18, 183, 106, 0.14); }
.dot.orange { background: #ff8a3d; box-shadow: 0 0 0 3px rgba(255, 138, 61, 0.16); }

.addr-divider {
  height: 1px;
  background: var(--line);
  margin-left: 18px;
}

.addr-select {
  flex: 1;
}

.addr-select :deep(.el-select__wrapper) {
  box-shadow: none;
  background: transparent;
  padding-left: 0;
  font-size: 13.5px;
}

.swap {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: #fff;
  border: 1px solid var(--line);
  display: grid;
  place-items: center;
  color: #6b7890;
  cursor: pointer;
  transition: all 0.16s;
}

.swap:hover {
  color: var(--primary);
  border-color: #b9cdfb;
  transform: translateY(-50%) rotate(180deg);
}

.car-list {
  margin-top: 20px;
  flex: 1;
}

.car-head {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 10px;
}

.car-head .muted {
  font-weight: 400;
  font-size: 12px;
}

.car-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 12px;
  border-radius: 12px;
  border: 1.5px solid transparent;
  cursor: pointer;
  transition: all 0.16s;
  margin-bottom: 6px;
}

.car-item:hover {
  background: #f8fafd;
}

.car-item.selected {
  border-color: #b9cdfb;
  background: var(--primary-soft);
}

.car-ico {
  width: 42px;
  height: 42px;
  border-radius: 11px;
  display: grid;
  place-items: center;
  background: #eef2f9;
  color: #5a6a85;
  flex: 0 0 auto;
}

.car-item.selected .car-ico {
  background: #fff;
  color: var(--primary);
}

.ico-luxury { color: #b8832a; background: #fdf4e3; }
.ico-business { color: #4b5f86; }
.ico-share { color: #12946a; background: #e9f8f0; }

.car-info {
  flex: 1;
  min-width: 0;
}

.car-name {
  font-size: 14px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 6px;
}

.car-desc {
  font-size: 11.5px;
  color: var(--muted);
  margin-top: 3px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.car-price {
  font-size: 17px;
  font-weight: 700;
  font-family: "DIN Alternate", "Helvetica Neue", sans-serif;
  color: var(--ink);
}

.car-price .cur {
  font-size: 12px;
  margin-right: 1px;
  color: var(--muted);
}

.fee-line {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 2px 6px;
  font-size: 13px;
  color: #55617a;
}

.fee-line b {
  font-size: 18px;
  margin-left: 6px;
}

.q {
  color: #b6c0d0;
  cursor: help;
}

.call-btn {
  height: 48px;
  font-size: 16px;
  letter-spacing: 2px;
  border-radius: 12px;
  margin-top: 8px;
  background: linear-gradient(135deg, #2e6bf6, #4d8bff);
  border: none;
  box-shadow: 0 10px 24px rgba(46, 107, 246, 0.26);
}

.tips {
  font-size: 11.5px;
  color: #a6b0c0;
  text-align: center;
  margin: 10px 0 0;
}

/* ---------- 行程状态 ---------- */
.trip-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.trip-status {
  display: flex;
  align-items: center;
  gap: 9px;
  font-size: 15px;
  font-weight: 600;
}

.order-no {
  font-size: 11.5px;
  color: var(--muted);
}

.pulse {
  width: 9px;
  height: 9px;
  border-radius: 50%;
  background: #f5921b;
  box-shadow: 0 0 0 0 rgba(245, 146, 27, 0.5);
  animation: pulse 1.8s infinite;
}

.pulse.p1 { background: #2e6bf6; }
.pulse.p2 { background: #7a5af8; }
.pulse.p3 { background: #12b76a; animation: none; }

@keyframes pulse {
  0% { box-shadow: 0 0 0 0 rgba(46, 107, 246, 0.45); }
  70% { box-shadow: 0 0 0 10px rgba(46, 107, 246, 0); }
  100% { box-shadow: 0 0 0 0 rgba(46, 107, 246, 0); }
}

.trip-progress {
  display: flex;
  align-items: flex-start;
  margin: 4px 0 22px;
}

.step {
  flex: 1;
  text-align: center;
  position: relative;
  font-size: 11.5px;
  color: #aab4c4;
}

.step i {
  display: block;
  width: 9px;
  height: 9px;
  border-radius: 50%;
  background: #dfe5ee;
  margin: 0 auto 7px;
  position: relative;
  z-index: 1;
}

.step::before {
  content: "";
  position: absolute;
  top: 4px;
  left: -50%;
  width: 100%;
  height: 2px;
  background: #eef1f6;
}

.step:first-child::before { display: none; }

.step.on { color: var(--primary); font-weight: 600; }
.step.on i { background: var(--primary); }
.step.on::before { background: #cddcfd; }

.driver-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
  border-radius: 13px;
  background: linear-gradient(135deg, #f4f8ff, #eef4ff);
  border: 1px solid #e0eaff;
  margin-bottom: 18px;
}

.d-avatar {
  background: linear-gradient(135deg, #2e6bf6, #6d9bff);
  font-size: 16px;
}

.d-info { flex: 1; }

.d-name {
  font-size: 14.5px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
}

.d-score {
  font-size: 11.5px;
  color: #f5a623;
  display: inline-flex;
  align-items: center;
  gap: 2px;
  font-weight: 500;
}

.d-car {
  font-size: 12.5px;
  color: #65728a;
  margin-top: 4px;
}

.d-call {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #fff;
  color: var(--success);
  display: grid;
  place-items: center;
  box-shadow: var(--shadow-sm);
  cursor: pointer;
}

.route-info {
  padding: 4px 0 14px;
}

.ri-line {
  display: flex;
  gap: 10px;
  padding: 8px 0;
}

.ri-line .dot { margin-top: 5px; }

.ri-label {
  font-size: 11px;
  color: var(--muted);
}

.ri-addr {
  font-size: 13.5px;
  margin-top: 2px;
}

.amount {
  border-top: 1px dashed var(--line);
  padding-top: 12px;
}

.am-row {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  padding: 5px 0;
}

.am-total {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
  padding-top: 10px;
  border-top: 1px dashed var(--line);
  font-size: 13.5px;
}

.am-total b {
  font-size: 21px;
}

.trip-actions {
  margin-top: auto;
  padding-top: 16px;
}

.ghost {
  width: 100%;
  height: 42px;
  border-radius: 11px;
}

.running-tip {
  font-size: 12px;
  color: var(--muted);
  text-align: center;
  line-height: 1.7;
}
</style>

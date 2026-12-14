<template>
  <div>
    <div class="page-head">
      <div>
        <h1>我的行程</h1>
        <p>查看历史行程、支付车费并评价司机服务</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="$router.push('/passenger/ride')">去叫车</el-button>
    </div>

    <div class="card card-pad section-gap">
      <el-radio-group v-model="status" @change="load">
        <el-radio-button :value="null">全部</el-radio-button>
        <el-radio-button :value="0">待接单</el-radio-button>
        <el-radio-button :value="1">司机接驾</el-radio-button>
        <el-radio-button :value="2">行程中</el-radio-button>
        <el-radio-button :value="3">已完成</el-radio-button>
        <el-radio-button :value="4">已取消</el-radio-button>
      </el-radio-group>
    </div>

    <div v-loading="loading" class="list">
      <div v-for="o in rows" :key="o.id" class="order card" @click="open(o)">
        <div class="o-left">
          <div class="o-top">
            <span class="st" :class="statusCls(o.status)">{{ statusText(o.status) }}</span>
            <span class="o-time">{{ dt(o.createTime) }}</span>
            <span class="o-no mono">{{ o.orderNo }}</span>
          </div>
          <div class="o-route">
            <div class="o-line">
              <i class="dot green"></i>
              <span>{{ o.startAddr }}</span>
            </div>
            <div class="o-line">
              <i class="dot orange"></i>
              <span>{{ o.endAddr }}</span>
            </div>
          </div>
          <div class="o-meta">
            <span><el-icon><Van /></el-icon>{{ o.carTypeName }}</span>
            <span v-if="o.driverName"><el-icon><User /></el-icon>{{ o.driverName }}</span>
            <span><el-icon><Odometer /></el-icon>{{ o.distance }} 公里</span>
          </div>
        </div>
        <div class="o-right">
          <div class="o-price price">¥ {{ money(o.status === 3 ? o.actualPrice : o.estimatedPrice) }}</div>
          <div class="o-actions" @click.stop>
            <el-button v-if="o.status === 3 && o.payStatus !== 1" size="small" type="primary" plain @click="pay(o)">去支付</el-button>
            <el-button v-if="o.status === 3 && o.evalStatus !== 1" size="small" @click="open(o, true)">去评价</el-button>
            <el-button v-if="o.status === 3 && o.evalStatus === 1" size="small" text disabled>已评价</el-button>
            <el-button v-if="[0, 1].includes(o.status)" size="small" text type="danger" @click="cancel(o)">取消</el-button>
            <el-button size="small" text @click="open(o)">详情</el-button>
          </div>
        </div>
      </div>

      <el-empty v-if="!loading && !rows.length" description="暂无行程记录" />
      <div class="pager" v-if="total > size">
        <el-pagination layout="prev, pager, next" :total="total" :page-size="size" v-model:current-page="page" @current-change="load" />
      </div>
    </div>

    <!-- 详情抽屉 -->
    <el-drawer v-model="drawer" size="460px" :title="current ? '行程详情' : ''">
      <div v-if="current" class="detail">
        <div class="d-status">
          <div class="ds-text" :class="statusCls(current.status)">{{ statusText(current.status) }}</div>
          <div class="ds-no mono">{{ current.orderNo }}</div>
        </div>

        <div class="d-route card">
          <div class="o-line"><i class="dot green"></i><span>{{ current.startAddr }}</span></div>
          <div class="d-divider"></div>
          <div class="o-line"><i class="dot orange"></i><span>{{ current.endAddr }}</span></div>
        </div>

        <div class="d-block">
          <div class="d-title">行程信息</div>
          <div class="d-row"><span class="muted">下单时间</span><span>{{ dt(current.createTime) }}</span></div>
          <div class="d-row"><span class="muted">接单时间</span><span>{{ dt(current.acceptTime) }}</span></div>
          <div class="d-row" v-if="current.startTime"><span class="muted">上车时间</span><span>{{ dt(current.startTime) }}</span></div>
          <div class="d-row" v-if="current.finishTime"><span class="muted">完成时间</span><span>{{ dt(current.finishTime) }}</span></div>
          <div class="d-row"><span class="muted">车型</span><span>{{ current.carTypeName }}</span></div>
          <div class="d-row"><span class="muted">里程 / 时长</span><span>{{ current.distance }} 公里 / {{ current.duration }} 分钟</span></div>
          <div class="d-row" v-if="current.driverName"><span class="muted">司机</span><span>{{ current.driverName }} · {{ current.plateNo }}</span></div>
          <div class="d-row" v-if="current.cancelReason"><span class="muted">取消原因</span><span>{{ current.cancelReason }}</span></div>
        </div>

        <div class="d-block">
          <div class="d-title">费用明细</div>
          <div class="d-row"><span class="muted">起步价 + 里程费 + 时长费</span><span>¥ {{ money(current.estimatedPrice) }}</span></div>
          <div class="d-row total"><span>实付金额</span><b class="price">¥ {{ money(current.status === 3 ? current.actualPrice : current.estimatedPrice) }}</b></div>
          <el-tag :type="current.payStatus === 1 ? 'success' : 'warning'" size="small" effect="light">
            {{ current.payStatus === 1 ? '已支付' : '待支付' }}
          </el-tag>
        </div>

        <!-- 评价区 -->
        <div class="d-block" v-if="current.status === 3">
          <div class="d-title">评价司机</div>
          <template v-if="current.evalStatus !== 1">
            <el-rate v-model="evalForm.score" :texts="['很差', '较差', '一般', '满意', '非常满意']" show-text />
            <div class="tags">
              <el-check-tag
                v-for="t in tagOptions"
                :key="t"
                :checked="evalForm.tag === t"
                @change="evalForm.tag = t"
                class="tag"
              >{{ t }}</el-check-tag>
            </div>
            <el-input v-model="evalForm.content" type="textarea" :rows="2" placeholder="说说这次行程的感受…" class="mt8" />
            <el-button type="primary" class="mt8 w100" @click="submitEval">提交评价</el-button>
          </template>
          <div v-else class="muted">您已完成本次行程的评价，感谢反馈。</div>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import http from '../../api/http'
import { dt, money, statusCls, statusText } from '../../utils/format'

const rows = ref([])
const total = ref(0)
const page = ref(1)
const size = 8
const status = ref(null)
const loading = ref(false)
const drawer = ref(false)
const current = ref(null)

const tagOptions = ['准时到达', '车内整洁', '驾驶平稳', '服务热情', '路线熟悉']
const evalForm = reactive({ score: 5, tag: '准时到达', content: '' })

async function load() {
  loading.value = true
  try {
    const res = await http.get('/orders/mine', { params: { page: page.value, size, status: status.value } })
    rows.value = res.rows
    total.value = res.total
  } finally {
    loading.value = false
  }
}

async function open(o, focusEval) {
  current.value = await http.get(`/orders/${o.id}`)
  evalForm.score = 5
  evalForm.tag = '准时到达'
  evalForm.content = ''
  drawer.value = true
}

async function pay(o) {
  await ElMessageBox.confirm(`确认使用余额支付 ¥${money(o.actualPrice || o.estimatedPrice)} 吗？`, '支付车费')
  await http.post(`/orders/${o.id}/pay`)
  ElMessage.success('支付成功')
  load()
}

async function cancel(o) {
  await ElMessageBox.confirm('确定要取消该订单吗？', '取消订单', { type: 'warning' })
  await http.post(`/orders/${o.id}/cancel`, { reason: '乘客主动取消' })
  ElMessage.success('订单已取消')
  load()
}

async function submitEval() {
  await http.post(`/orders/${current.value.id}/evaluate`, evalForm)
  ElMessage.success('评价成功，感谢您的反馈')
  current.value = await http.get(`/orders/${current.value.id}`)
  load()
}

onMounted(load)
</script>

<style scoped>
.list { display: flex; flex-direction: column; gap: 12px; min-height: 200px; }

.order {
  display: flex;
  justify-content: space-between;
  padding: 18px 20px;
  cursor: pointer;
  transition: all 0.16s;
}

.order:hover { border-color: #c9d8f8; box-shadow: 0 8px 22px rgba(46, 107, 246, 0.08); }

.o-left { flex: 1; min-width: 0; }

.o-top { display: flex; align-items: center; gap: 12px; font-size: 12px; color: var(--muted); }

.st { font-weight: 600; font-size: 13px; }

.o-route { margin: 12px 0 10px; }

.o-line { display: flex; align-items: center; gap: 9px; font-size: 13.5px; padding: 3px 0; }

.dot { width: 7px; height: 7px; border-radius: 50%; flex: 0 0 auto; }
.dot.green { background: #12b76a; }
.dot.orange { background: #ff8a3d; }

.o-meta { display: flex; gap: 18px; font-size: 12px; color: var(--muted); }

.o-meta span { display: inline-flex; align-items: center; gap: 4px; }

.o-right { text-align: right; display: flex; flex-direction: column; justify-content: space-between; }

.o-price { font-size: 19px; }

.o-actions { display: flex; gap: 4px; justify-content: flex-end; margin-top: 8px; }

.pager { display: flex; justify-content: flex-end; padding: 6px 0; }

.detail { font-size: 13.5px; }

.d-status { text-align: center; padding: 6px 0 18px; }

.ds-text { font-size: 19px; font-weight: 700; }

.ds-no { font-size: 11.5px; color: var(--muted); margin-top: 4px; }

.d-route { padding: 14px 16px; margin-bottom: 18px; background: #f8fafe; border: 1px solid var(--line); }

.d-divider { height: 1px; background: var(--line); margin: 6px 0 6px 16px; }

.d-block { padding: 14px 0; border-top: 1px solid var(--line); }

.d-title { font-weight: 600; margin-bottom: 10px; }

.d-row { display: flex; justify-content: space-between; padding: 5px 0; }

.d-row.total { padding-top: 10px; margin-top: 6px; border-top: 1px dashed var(--line); }

.d-row.total b { font-size: 20px; }

.tags { display: flex; flex-wrap: wrap; gap: 8px; margin: 12px 0 10px; }

.tag { font-size: 12px; }

.mt8 { margin-top: 8px; }

.w100 { width: 100%; }
</style>

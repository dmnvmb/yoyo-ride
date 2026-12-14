<template>
  <div>
    <div class="page-head">
      <div>
        <h1>订单管理</h1>
        <p>全平台订单查询与状态跟踪</p>
      </div>
    </div>

    <div class="card card-pad section-gap">
      <div class="filters">
        <el-radio-group v-model="status" @change="reload">
          <el-radio-button :value="null">全部订单</el-radio-button>
          <el-radio-button :value="0">待接单</el-radio-button>
          <el-radio-button :value="1">接驾中</el-radio-button>
          <el-radio-button :value="2">行程中</el-radio-button>
          <el-radio-button :value="3">已完成</el-radio-button>
          <el-radio-button :value="4">已取消</el-radio-button>
        </el-radio-group>
        <el-input v-model="keyword" placeholder="搜索订单号 / 地址" clearable style="width: 250px"
                  :prefix-icon="Search" @keyup.enter="reload" @clear="reload" />
      </div>
    </div>

    <div class="card card-pad">
      <el-table :data="rows" v-loading="loading" style="width: 100%">
        <el-table-column prop="orderNo" label="订单号" width="165">
          <template #default="{ row }"><span class="mono">{{ row.orderNo }}</span></template>
        </el-table-column>
        <el-table-column label="行程" min-width="250">
          <template #default="{ row }">
            <div class="r-line"><i class="dot green"></i>{{ row.startAddr }}</div>
            <div class="r-line"><i class="dot orange"></i>{{ row.endAddr }}</div>
          </template>
        </el-table-column>
        <el-table-column label="乘客" width="120">
          <template #default="{ row }">{{ row.passengerName }}</template>
        </el-table-column>
        <el-table-column label="司机" width="110">
          <template #default="{ row }">{{ row.driverName || '待分配' }}</template>
        </el-table-column>
        <el-table-column prop="carTypeName" label="车型" width="90" />
        <el-table-column label="金额" width="100" align="right">
          <template #default="{ row }">
            <span class="price">¥{{ money(row.status === 3 ? row.actualPrice : row.estimatedPrice) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <span class="status-dot" :class="statusCls(row.status)">{{ statusText(row.status) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="下单时间" width="150">
          <template #default="{ row }">{{ dt(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ row }">
            <el-button size="small" text type="primary" @click="open(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination layout="total, prev, pager, next" :total="total" :page-size="size"
                       v-model:current-page="page" @current-change="load" />
      </div>
    </div>

    <el-drawer v-model="drawer" size="440px" title="订单详情">
      <div v-if="current" class="detail">
        <div class="d-top">
          <span class="status-dot" :class="statusCls(current.status)">{{ statusText(current.status) }}</span>
          <span class="mono muted">{{ current.orderNo }}</span>
        </div>
        <div class="d-route">
          <div class="r-line"><i class="dot green"></i>{{ current.startAddr }}</div>
          <div class="r-line"><i class="dot orange"></i>{{ current.endAddr }}</div>
        </div>
        <div class="d-rows">
          <div class="d-row"><span class="muted">乘客</span><span>{{ current.passengerName }} · {{ current.passengerPhone }}</span></div>
          <div class="d-row"><span class="muted">司机</span><span>{{ current.driverName || '待分配' }}<template v-if="current.plateNo"> · {{ current.plateNo }}</template></span></div>
          <div class="d-row"><span class="muted">车型</span><span>{{ current.carTypeName }}</span></div>
          <div class="d-row"><span class="muted">里程 / 时长</span><span>{{ current.distance }} 公里 / {{ current.duration }} 分钟</span></div>
          <div class="d-row"><span class="muted">预估费用</span><span>¥{{ money(current.estimatedPrice) }}</span></div>
          <div class="d-row"><span class="muted">实付费用</span><span class="price">¥{{ money(current.actualPrice) }}</span></div>
          <div class="d-row"><span class="muted">支付状态</span><span>{{ current.payStatus === 1 ? '已支付' : '待支付' }}</span></div>
        </div>
        <el-divider>行程时间轴</el-divider>
        <el-timeline>
          <el-timeline-item :timestamp="dt(current.createTime)" type="primary">乘客下单</el-timeline-item>
          <el-timeline-item v-if="current.acceptTime" :timestamp="dt(current.acceptTime)" type="primary">司机接单</el-timeline-item>
          <el-timeline-item v-if="current.startTime" :timestamp="dt(current.startTime)" type="warning">乘客上车，行程开始</el-timeline-item>
          <el-timeline-item v-if="current.finishTime" :timestamp="dt(current.finishTime)" type="success">行程结束并结算</el-timeline-item>
          <el-timeline-item v-if="current.cancelTime" :timestamp="dt(current.cancelTime)" type="danger">
            订单取消（{{ current.cancelReason }}）
          </el-timeline-item>
        </el-timeline>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { Search } from '@element-plus/icons-vue'
import http from '../../api/http'
import { dt, money, statusCls, statusText } from '../../utils/format'

const rows = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const status = ref(null)
const keyword = ref('')
const loading = ref(false)
const drawer = ref(false)
const current = ref(null)

async function load() {
  loading.value = true
  try {
    const res = await http.get('/admin/orders', {
      params: { page: page.value, size, status: status.value, keyword: keyword.value }
    })
    rows.value = res.rows
    total.value = res.total
  } finally {
    loading.value = false
  }
}

function reload() {
  page.value = 1
  load()
}

async function open(row) {
  current.value = await http.get(`/orders/${row.id}`)
  drawer.value = true
}

onMounted(load)
</script>

<style scoped>
.filters { display: flex; align-items: center; justify-content: space-between; gap: 16px; }
.r-line { display: flex; align-items: center; gap: 8px; font-size: 12.5px; padding: 2px 0; color: #3d4a63; }
.dot { width: 6px; height: 6px; border-radius: 50%; flex: 0 0 auto; }
.dot.green { background: #12b76a; }
.dot.orange { background: #ff8a3d; }
.pager { display: flex; justify-content: flex-end; padding-top: 14px; }
.d-top { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.d-route { background: #f8fafe; border: 1px solid var(--line); border-radius: 11px; padding: 12px 14px; margin-bottom: 16px; }
.d-rows { font-size: 13px; }
.d-row { display: flex; justify-content: space-between; padding: 6px 0; border-bottom: 1px dashed #f0f3f8; }
</style>

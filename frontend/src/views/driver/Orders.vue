<template>
  <div>
    <div class="page-head">
      <div>
        <h1>我的行程</h1>
        <p>您承接的全部订单记录与结算情况</p>
      </div>
    </div>

    <div class="card card-pad section-gap">
      <el-radio-group v-model="status" @change="reload">
        <el-radio-button :value="null">全部</el-radio-button>
        <el-radio-button :value="1">待接驾</el-radio-button>
        <el-radio-button :value="2">行程中</el-radio-button>
        <el-radio-button :value="3">已完成</el-radio-button>
        <el-radio-button :value="4">已取消</el-radio-button>
      </el-radio-group>
    </div>

    <div class="card card-pad">
      <el-table :data="rows" v-loading="loading" style="width: 100%">
        <el-table-column prop="orderNo" label="订单号" width="170">
          <template #default="{ row }"><span class="mono">{{ row.orderNo }}</span></template>
        </el-table-column>
        <el-table-column label="行程" min-width="280">
          <template #default="{ row }">
            <div class="cell-route">
              <span>{{ row.startAddr }}</span>
              <el-icon class="arw"><Right /></el-icon>
              <span>{{ row.endAddr }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="乘客" width="130">
          <template #default="{ row }">
            <div class="cell-user">
              <el-avatar :size="24" class="ava">{{ row.passengerName?.slice(0, 1) }}</el-avatar>
              {{ row.passengerName }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="carTypeName" label="车型" width="90" />
        <el-table-column label="里程" width="90">
          <template #default="{ row }">{{ row.distance }} km</template>
        </el-table-column>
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
      </el-table>
      <div class="pager" v-if="total > size">
        <el-pagination layout="total, prev, pager, next" :total="total" :page-size="size" v-model:current-page="page" @current-change="load" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import http from '../../api/http'
import { dt, money, statusCls, statusText } from '../../utils/format'

const rows = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const status = ref(null)
const loading = ref(false)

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

function reload() {
  page.value = 1
  load()
}

onMounted(load)
</script>

<style scoped>
.cell-route { display: flex; align-items: center; gap: 8px; font-size: 13px; }
.arw { color: #c3ccd9; font-size: 12px; }
.cell-user { display: flex; align-items: center; gap: 8px; font-size: 13px; }
.ava { background: #eef3fd; color: var(--primary); font-size: 11px; }
.pager { display: flex; justify-content: flex-end; padding-top: 14px; }
</style>

<template>
  <div>
    <div class="page-head">
      <div>
        <h1>乘客管理</h1>
        <p>查看乘客注册信息、余额与账户状态</p>
      </div>
      <el-input v-model="keyword" placeholder="搜索昵称 / 手机号" clearable style="width: 250px"
                :prefix-icon="Search" @keyup.enter="reload" @clear="reload" />
    </div>

    <div class="grid grid-3 section-gap">
      <div class="card card-pad sum">
        <div class="s-ico i1"><el-icon><User /></el-icon></div>
        <div>
          <div class="s-label">注册乘客</div>
          <div class="s-num">{{ total }}</div>
        </div>
      </div>
      <div class="card card-pad sum">
        <div class="s-ico i2"><el-icon><Wallet /></el-icon></div>
        <div>
          <div class="s-label">账户余额合计</div>
          <div class="s-num">¥ {{ money(totalBalance) }}</div>
        </div>
      </div>
      <div class="card card-pad sum">
        <div class="s-ico i3"><el-icon><CircleCheck /></el-icon></div>
        <div>
          <div class="s-label">正常账户</div>
          <div class="s-num">{{ rows.filter(r => r.status === 1).length }} / {{ rows.length }}</div>
        </div>
      </div>
    </div>

    <div class="card card-pad">
      <el-table :data="rows" v-loading="loading" style="width: 100%">
        <el-table-column label="乘客" width="210">
          <template #default="{ row }">
            <div class="cell-user">
              <el-avatar :size="34" class="ava">{{ (row.nickname || 'U').slice(0, 1) }}</el-avatar>
              <div>
                <div class="u-name">{{ row.nickname }}</div>
                <div class="u-sub mono">{{ row.phone }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="真实姓名" width="120">
          <template #default="{ row }">{{ row.realName || '未实名' }}</template>
        </el-table-column>
        <el-table-column label="性别" width="80">
          <template #default="{ row }">{{ row.gender === 1 ? '男' : '女' }}</template>
        </el-table-column>
        <el-table-column label="账户余额" width="120" align="right">
          <template #default="{ row }"><span class="price">¥{{ money(row.balance) }}</span></template>
        </el-table-column>
        <el-table-column label="账户状态" width="110">
          <template #default="{ row }">
            <el-tag size="small" :type="row.status === 1 ? 'success' : 'danger'" effect="light">
              {{ row.status === 1 ? '正常' : '已冻结' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="160">
          <template #default="{ row }">{{ dt(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" fixed="right">
          <template #default="{ row }">
            <el-button size="small" text :type="row.status === 1 ? 'danger' : 'success'" @click="toggle(row)">
              {{ row.status === 1 ? '冻结账户' : '解除冻结' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination layout="total, prev, pager, next" :total="total" :page-size="size"
                       v-model:current-page="page" @current-change="load" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import http from '../../api/http'
import { dt, money } from '../../utils/format'

const rows = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const keyword = ref('')
const loading = ref(false)

const totalBalance = computed(() => rows.value.reduce((s, r) => s + Number(r.balance || 0), 0))

async function load() {
  loading.value = true
  try {
    const res = await http.get('/admin/passengers', { params: { page: page.value, size, keyword: keyword.value } })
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

async function toggle(row) {
  const next = row.status === 1 ? 0 : 1
  await ElMessageBox.confirm(
    next === 0 ? `确定冻结「${row.nickname}」的账户吗？冻结后该乘客将无法登录与叫车。` : `确定解除「${row.nickname}」的冻结状态吗？`,
    '账户状态变更',
    { type: 'warning' }
  )
  await http.post(`/admin/passengers/${row.id}/status`, { status: next })
  ElMessage.success('操作成功')
  load()
}

onMounted(load)
</script>

<style scoped>
.sum { display: flex; align-items: center; gap: 14px; }
.s-ico { width: 42px; height: 42px; border-radius: 12px; display: grid; place-items: center; font-size: 18px; }
.i1 { background: #ebf1ff; color: #2e6bf6; }
.i2 { background: #fff2e8; color: #ff8a3d; }
.i3 { background: #e9f8f0; color: #12b76a; }
.s-label { font-size: 12px; color: var(--muted); }
.s-num { font-size: 21px; font-weight: 700; margin-top: 3px; letter-spacing: -0.4px; }
.cell-user { display: flex; align-items: center; gap: 10px; }
.ava { background: #eef3fd; color: var(--primary); font-size: 13px; }
.u-name { font-size: 13.5px; font-weight: 600; }
.u-sub { font-size: 11.5px; color: var(--muted); margin-top: 2px; }
.pager { display: flex; justify-content: flex-end; padding-top: 14px; }
</style>

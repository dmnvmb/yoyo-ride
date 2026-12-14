<template>
  <div>
    <div class="page-head">
      <div>
        <h1>司机管理</h1>
        <p>审核司机资质、查看服务评分与接单情况</p>
      </div>
    </div>

    <div class="card card-pad section-gap">
      <div class="filters">
        <el-radio-group v-model="status" @change="reload">
          <el-radio-button :value="null">全部司机</el-radio-button>
          <el-radio-button :value="0">待审核</el-radio-button>
          <el-radio-button :value="1">已通过</el-radio-button>
          <el-radio-button :value="2">已驳回</el-radio-button>
          <el-radio-button :value="3">已封禁</el-radio-button>
        </el-radio-group>
        <el-input v-model="keyword" placeholder="搜索姓名 / 手机号 / 车牌" clearable style="width: 250px"
                  :prefix-icon="Search" @keyup.enter="reload" @clear="reload" />
      </div>
    </div>

    <div class="card card-pad">
      <el-table :data="rows" v-loading="loading" style="width: 100%">
        <el-table-column label="司机" width="190">
          <template #default="{ row }">
            <div class="cell-user">
              <el-avatar :size="34" class="ava">{{ row.realName?.slice(0, 1) }}</el-avatar>
              <div>
                <div class="u-name">{{ row.realName }}</div>
                <div class="u-sub mono">{{ row.phone }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="车辆" width="200">
          <template #default="{ row }">
            <div class="u-name">{{ row.plateNo || '未登记' }}</div>
            <div class="u-sub">{{ row.carTypeName || '-' }}</div>
          </template>
        </el-table-column>
        <el-table-column label="证件" width="200">
          <template #default="{ row }">
            <div class="u-sub">身份证 {{ mask(row.idCard) }}</div>
            <div class="u-sub">驾驶证 {{ mask(row.licenseNo) }}</div>
          </template>
        </el-table-column>
        <el-table-column label="服务评分" width="150">
          <template #default="{ row }">
            <el-rate :model-value="Number(row.rating)" disabled size="small" />
            <span class="rate-num">{{ row.rating }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="totalOrders" label="累计订单" width="100" align="center" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="st(row.status).type" size="small" effect="light">{{ st(row.status).text }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="150">
          <template #default="{ row }">{{ dt(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="170" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button size="small" type="primary" @click="openAudit(row, 1)">通过</el-button>
              <el-button size="small" @click="openAudit(row, 2)">驳回</el-button>
            </template>
            <template v-else>
              <el-button size="small" text type="primary" @click="openAudit(row, row.status)">查看</el-button>
              <el-button v-if="row.status === 1" size="small" text type="danger" @click="openAudit(row, 3)">封禁</el-button>
              <el-button v-if="row.status === 3" size="small" text type="success" @click="openAudit(row, 1)">解封</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination layout="total, prev, pager, next" :total="total" :page-size="size"
                       v-model:current-page="page" @current-change="load" />
      </div>
    </div>

    <el-dialog v-model="dialog" :title="auditTitle" width="480px">
      <div class="audit-user" v-if="current">
        <el-avatar :size="42" class="ava">{{ current.realName?.slice(0, 1) }}</el-avatar>
        <div>
          <div class="u-name">{{ current.realName }} · {{ current.plateNo || '未登记车辆' }}</div>
          <div class="u-sub mono">{{ current.phone }}</div>
        </div>
      </div>
      <el-form label-position="top" class="mt14">
        <el-form-item label="审核结果">
          <el-radio-group v-model="auditStatus">
            <el-radio :value="1">审核通过</el-radio>
            <el-radio :value="2">驳回资料</el-radio>
            <el-radio :value="3">封禁账号</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核意见">
          <el-input v-model="remark" type="textarea" :rows="3"
                    placeholder="填写审核意见，驳回或封禁时请说明原因，将同步告知司机" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="submitAudit">提交审核</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import http from '../../api/http'
import { dt, DRIVER_STATUS } from '../../utils/format'

const rows = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const status = ref(null)
const keyword = ref('')
const loading = ref(false)
const dialog = ref(false)
const current = ref(null)
const auditStatus = ref(1)
const remark = ref('')

const st = (s) => DRIVER_STATUS[s] || { text: '-', type: 'info' }
const auditTitle = computed(() => (current.value?.status === 0 ? '司机资质审核' : '司机信息与状态'))

function mask(v) {
  if (!v) return '未填写'
  return v.slice(0, 6) + '********' + v.slice(-4)
}

async function load() {
  loading.value = true
  try {
    const res = await http.get('/admin/drivers', {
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

function openAudit(row, s) {
  current.value = row
  auditStatus.value = s
  remark.value = row.auditRemark || ''
  dialog.value = true
}

async function submitAudit() {
  await http.post(`/admin/drivers/${current.value.id}/audit`, { status: auditStatus.value, remark: remark.value })
  ElMessage.success('审核结果已保存')
  dialog.value = false
  load()
}

onMounted(load)
</script>

<style scoped>
.filters { display: flex; align-items: center; justify-content: space-between; gap: 16px; }
.cell-user { display: flex; align-items: center; gap: 10px; }
.ava { background: linear-gradient(135deg, #2e6bf6, #6d9bff); font-size: 13px; }
.u-name { font-size: 13.5px; font-weight: 600; }
.u-sub { font-size: 11.5px; color: var(--muted); margin-top: 2px; }
.rate-num { font-size: 12px; color: #f5a623; margin-left: 4px; font-weight: 600; }
.pager { display: flex; justify-content: flex-end; padding-top: 14px; }
.audit-user { display: flex; align-items: center; gap: 12px; padding: 12px; background: #f8fafd; border-radius: 11px; }
.mt14 { margin-top: 14px; }
</style>

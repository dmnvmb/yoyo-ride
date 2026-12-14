<template>
  <div>
    <div class="page-head">
      <div>
        <h1>投诉处理</h1>
        <p>及时响应乘客反馈，处理结果将同步至乘客端</p>
      </div>
    </div>

    <div class="card card-pad section-gap">
      <el-radio-group v-model="status" @change="reload">
        <el-radio-button :value="null">全部</el-radio-button>
        <el-radio-button :value="0">待处理</el-radio-button>
        <el-radio-button :value="1">处理中</el-radio-button>
        <el-radio-button :value="2">已处理</el-radio-button>
      </el-radio-group>
    </div>

    <div class="card card-pad">
      <el-table :data="rows" v-loading="loading" style="width: 100%">
        <el-table-column label="投诉人" width="130">
          <template #default="{ row }">{{ row.passengerName }}</template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="140" />
        <el-table-column label="投诉内容" min-width="280">
          <template #default="{ row }">
            <div class="content">{{ row.content }}</div>
            <div class="muted order" v-if="row.orderNo">关联订单 {{ row.orderNo }}</div>
          </template>
        </el-table-column>
        <el-table-column label="被投诉司机" width="110">
          <template #default="{ row }">{{ row.driverName || '-' }}</template>
        </el-table-column>
        <el-table-column label="提交时间" width="150">
          <template #default="{ row }">{{ dt(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="['warning', 'primary', 'success'][row.status]" effect="light">
              {{ ['待处理', '处理中', '已处理'][row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="110" fixed="right">
          <template #default="{ row }">
            <el-button size="small" :text="row.status === 2" :type="row.status === 2 ? 'primary' : 'primary'"
                       @click="openReply(row)">
              {{ row.status === 2 ? '查看回复' : '处理' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination layout="total, prev, pager, next" :total="total" :page-size="size"
                       v-model:current-page="page" @current-change="load" />
      </div>
    </div>

    <el-dialog v-model="dialog" title="处理投诉" width="540px">
      <div class="ticket" v-if="current">
        <div class="t-head">
          <el-tag size="small" effect="light">{{ current.type }}</el-tag>
          <span class="muted">{{ dt(current.createTime) }}</span>
        </div>
        <div class="t-content">{{ current.content }}</div>
        <div class="t-meta muted">
          投诉人：{{ current.passengerName }}
          <template v-if="current.driverName"> · 司机：{{ current.driverName }}</template>
          <template v-if="current.orderNo"> · 订单：{{ current.orderNo }}</template>
        </div>
      </div>
      <el-form label-position="top" class="mt14">
        <el-form-item label="处理回复">
          <el-input v-model="reply" type="textarea" :rows="4"
                    placeholder="请填写核实情况与处理结果，回复后乘客可在 App 内查看" />
        </el-form-item>
        <div class="quick">
          <span class="muted">快捷回复：</span>
          <el-tag
            v-for="q in quickReplies"
            :key="q"
            size="small"
            effect="plain"
            class="q-tag"
            @click="reply = q"
          >{{ q }}</el-tag>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="submit">提交处理结果</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../../api/http'
import { dt } from '../../utils/format'

const rows = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const status = ref(null)
const loading = ref(false)
const dialog = ref(false)
const current = ref(null)
const reply = ref('')

const quickReplies = [
  '已核实行程轨迹，确认存在绕路行为，已向乘客退还差额并扣除司机服务分。',
  '已联系司机核实，对其服务态度进行批评教育并记入考核。',
  '已通知司机完成车辆清洁整改，感谢您的反馈。'
]

async function load() {
  loading.value = true
  try {
    const res = await http.get('/admin/complaints', { params: { page: page.value, size, status: status.value } })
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

function openReply(row) {
  current.value = row
  reply.value = row.reply || ''
  dialog.value = true
}

async function submit() {
  if (!reply.value.trim()) {
    ElMessage.warning('请填写处理回复')
    return
  }
  await http.post(`/admin/complaints/${current.value.id}/reply`, { reply: reply.value })
  ElMessage.success('处理结果已提交')
  dialog.value = false
  load()
}

onMounted(load)
</script>

<style scoped>
.content { font-size: 13px; line-height: 1.7; color: #3a4760; }
.order { font-size: 11.5px; margin-top: 3px; }
.pager { display: flex; justify-content: flex-end; padding-top: 14px; }
.ticket { background: #f8fafd; border: 1px solid var(--line); border-radius: 11px; padding: 14px 16px; }
.t-head { display: flex; align-items: center; justify-content: space-between; font-size: 12px; margin-bottom: 10px; }
.t-content { font-size: 13.5px; line-height: 1.8; color: #33405a; }
.t-meta { font-size: 11.5px; margin-top: 10px; }
.mt14 { margin-top: 14px; }
.quick { display: flex; flex-wrap: wrap; gap: 8px; align-items: center; font-size: 12px; }
.q-tag { cursor: pointer; max-width: 100%; }
</style>

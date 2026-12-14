<template>
  <div>
    <div class="page-head">
      <div>
        <h1>投诉建议</h1>
        <p>行程中遇到问题？提交后平台客服将在 24 小时内处理</p>
      </div>
    </div>

    <div class="grid cols">
      <div class="card card-pad">
        <div class="card-title"><span>提交问题反馈</span></div>
        <el-form label-position="top">
          <el-form-item label="问题类型">
            <el-select v-model="form.type" placeholder="请选择问题类型" style="width: 100%">
              <el-option v-for="t in types" :key="t" :label="t" :value="t" />
            </el-select>
          </el-form-item>
          <el-form-item label="关联订单（选填）">
            <el-select v-model="form.orderId" placeholder="选择相关行程" clearable style="width: 100%">
              <el-option
                v-for="o in orders"
                :key="o.id"
                :label="`${o.orderNo} · ${o.startAddr} → ${o.endAddr}`"
                :value="o.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="问题描述">
            <el-input v-model="form.content" type="textarea" :rows="5" maxlength="300" show-word-limit
                      placeholder="请详细描述遇到的问题，便于我们快速核实处理" />
          </el-form-item>
          <el-button type="primary" class="submit" :loading="submitting" @click="submit">提交反馈</el-button>
        </el-form>
      </div>

      <div class="card card-pad">
        <div class="card-title">
          <span>我的反馈记录</span>
          <span class="sub">共 {{ list.length }} 条</span>
        </div>
        <div class="records">
          <div v-for="c in list" :key="c.id" class="rec">
            <div class="rec-head">
              <el-tag size="small" effect="light" :type="tagType(c.status)">{{ statusText(c.status) }}</el-tag>
              <span class="rec-type">{{ c.type }}</span>
              <span class="rec-time muted">{{ dt(c.createTime) }}</span>
            </div>
            <div class="rec-content">{{ c.content }}</div>
            <div class="rec-order muted" v-if="c.orderNo">关联订单：{{ c.orderNo }}</div>
            <div class="rec-reply" v-if="c.reply">
              <div class="rr-title"><el-icon><Service /></el-icon>平台回复</div>
              <div class="rr-text">{{ c.reply }}</div>
              <div class="rr-time muted">{{ dt(c.replyTime) }}</div>
            </div>
          </div>
          <el-empty v-if="!list.length" description="暂无反馈记录" :image-size="80" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../../api/http'
import { dt } from '../../utils/format'

const types = ['司机服务态度', '绕路多收费', '车内卫生', '行程安全', '平台计费疑问', '其他']
const form = reactive({ type: types[0], orderId: null, content: '' })
const list = ref([])
const orders = ref([])
const submitting = ref(false)

const statusText = (s) => ['待处理', '处理中', '已处理'][s] || '-'
const tagType = (s) => ['warning', 'primary', 'success'][s] || 'info'

async function load() {
  list.value = await http.get('/orders/complaints')
  const res = await http.get('/orders/mine', { params: { page: 1, size: 30 } })
  orders.value = res.rows
}

async function submit() {
  if (!form.content.trim()) {
    ElMessage.warning('请填写问题描述')
    return
  }
  submitting.value = true
  try {
    const order = orders.value.find((o) => o.id === form.orderId)
    await http.post('/orders/complaints', { ...form, driverId: order?.driverId })
    ElMessage.success('提交成功，客服将尽快处理')
    form.content = ''
    form.orderId = null
    load()
  } finally {
    submitting.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.cols { grid-template-columns: 420px minmax(0, 1fr); align-items: start; }
.submit { width: 100%; height: 42px; border-radius: 10px; }
.records { display: flex; flex-direction: column; gap: 12px; max-height: 560px; overflow-y: auto; padding-right: 4px; }
.rec { border: 1px solid var(--line); border-radius: 12px; padding: 14px 16px; }
.rec-head { display: flex; align-items: center; gap: 10px; font-size: 12.5px; }
.rec-type { font-weight: 600; }
.rec-time { margin-left: auto; font-size: 11.5px; }
.rec-content { font-size: 13.5px; line-height: 1.7; margin: 10px 0 6px; color: #33405a; }
.rec-order { font-size: 11.5px; }
.rec-reply { margin-top: 10px; background: #f6f9ff; border-left: 3px solid var(--primary); border-radius: 0 8px 8px 0; padding: 10px 12px; }
.rr-title { font-size: 12.5px; color: var(--primary); display: flex; align-items: center; gap: 5px; font-weight: 600; }
.rr-text { font-size: 13px; line-height: 1.7; margin: 6px 0 4px; color: #3b4860; }
.rr-time { font-size: 11px; }
@media (max-width: 1200px) { .cols { grid-template-columns: 1fr; } }
</style>

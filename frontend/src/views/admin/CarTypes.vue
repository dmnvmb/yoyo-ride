<template>
  <div>
    <div class="page-head">
      <div>
        <h1>车型与计价</h1>
        <p>车型等级决定预估价，调整后立即对新订单生效</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openEdit(null)">新增车型</el-button>
    </div>

    <div class="grid grid-3 section-gap">
      <div v-for="c in rows" :key="c.id" class="card car-card">
        <div class="cc-head">
          <div class="cc-name">{{ c.name }}</div>
          <el-tag size="small" :type="c.status === 1 ? 'success' : 'info'" effect="light">
            {{ c.status === 1 ? '启用中' : '已停用' }}
          </el-tag>
        </div>
        <div class="cc-desc muted">{{ c.description }}</div>
        <div class="cc-price">
          <span class="cur">¥</span>{{ money(c.basePrice) }}
          <span class="cc-unit">起步价（含 {{ c.baseKm }} 公里）</span>
        </div>
        <div class="cc-rules">
          <div><span class="muted">里程费</span><b>¥{{ money(c.pricePerKm) }}/km</b></div>
          <div><span class="muted">时长费</span><b>¥{{ money(c.pricePerMin) }}/min</b></div>
          <div><span class="muted">夜间系数</span><b>×{{ c.nightRate }}</b></div>
        </div>
        <div class="cc-foot">
          <el-button size="small" text type="primary" @click="openEdit(c)">编辑规则</el-button>
          <el-button size="small" text :type="c.status === 1 ? 'danger' : 'success'" @click="toggle(c)">
            {{ c.status === 1 ? '停用' : '启用' }}
          </el-button>
        </div>
      </div>
    </div>

    <div class="card card-pad">
      <div class="card-title"><span>计价规则说明</span></div>
      <div class="formula">
        <div class="f-item">
          <div class="f-title">预估费用</div>
          <div class="f-body">
            起步价 + max(0, 里程 − 起步里程) × 里程单价 + 时长 × 时长单价
            <span class="f-note">（23:00 - 06:00 再乘以夜间系数）</span>
          </div>
        </div>
        <div class="f-item">
          <div class="f-title">里程估算</div>
          <div class="f-body">按起终点经纬度计算球面距离，乘以 1.35 的道路折损系数</div>
        </div>
        <div class="f-item">
          <div class="f-title">时长估算</div>
          <div class="f-body">按平均时速 25 km/h 折算，另加 3 分钟上车等待时间</div>
        </div>
        <div class="f-item">
          <div class="f-title">收入分成</div>
          <div class="f-body">订单完成后平台抽取 20% 服务费，其余 80% 计入司机账户</div>
        </div>
      </div>
    </div>

    <el-dialog v-model="dialog" :title="form.id ? '编辑车型计价' : '新增车型'" width="520px">
      <el-form :model="form" label-width="92px">
        <el-form-item label="车型名称"><el-input v-model="form.name" placeholder="如：经济型" /></el-form-item>
        <el-form-item label="车型说明"><el-input v-model="form.description" placeholder="一句话描述该车型" /></el-form-item>
        <div class="form-row">
          <el-form-item label="起步价"><el-input-number v-model="form.basePrice" :min="0" :step="1" /></el-form-item>
          <el-form-item label="起步里程"><el-input-number v-model="form.baseKm" :min="0" :step="0.5" /></el-form-item>
        </div>
        <div class="form-row">
          <el-form-item label="里程单价"><el-input-number v-model="form.pricePerKm" :min="0" :step="0.1" :precision="2" /></el-form-item>
          <el-form-item label="时长单价"><el-input-number v-model="form.pricePerMin" :min="0" :step="0.05" :precision="2" /></el-form-item>
        </div>
        <div class="form-row">
          <el-form-item label="夜间系数"><el-input-number v-model="form.nightRate" :min="1" :step="0.1" :precision="2" /></el-form-item>
          <el-form-item label="排序号"><el-input-number v-model="form.sort" :min="1" /></el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import http from '../../api/http'
import { money } from '../../utils/format'

const rows = ref([])
const dialog = ref(false)
const form = reactive({
  id: null, name: '', description: '', basePrice: 8, baseKm: 3,
  pricePerKm: 1.8, pricePerMin: 0.35, nightRate: 1.2, sort: 1, status: 1, icon: 'economy'
})

async function load() {
  rows.value = await http.get('/admin/car-types')
}

function openEdit(c) {
  if (c) {
    Object.assign(form, c)
  } else {
    Object.assign(form, {
      id: null, name: '', description: '', basePrice: 8, baseKm: 3,
      pricePerKm: 1.8, pricePerMin: 0.35, nightRate: 1.2, sort: rows.value.length + 1, status: 1, icon: 'economy'
    })
  }
  dialog.value = true
}

async function save() {
  if (!form.name) {
    ElMessage.warning('请填写车型名称')
    return
  }
  if (form.id) {
    await http.put(`/admin/car-types/${form.id}`, form)
  } else {
    await http.post('/admin/car-types', form)
  }
  ElMessage.success('保存成功')
  dialog.value = false
  load()
}

async function toggle(c) {
  const next = c.status === 1 ? 0 : 1
  await ElMessageBox.confirm(`确定${next === 1 ? '启用' : '停用'}「${c.name}」吗？`, '状态变更', { type: 'warning' })
  await http.post(`/admin/car-types/${c.id}/status`, { status: next })
  ElMessage.success('操作成功')
  load()
}

onMounted(load)
</script>

<style scoped>
.car-card { padding: 18px 20px; display: flex; flex-direction: column; }
.cc-head { display: flex; align-items: center; justify-content: space-between; }
.cc-name { font-size: 16px; font-weight: 700; }
.cc-desc { font-size: 12px; margin: 6px 0 14px; }
.cc-price { font-size: 26px; font-weight: 700; color: var(--accent); letter-spacing: -0.6px; }
.cc-price .cur { font-size: 14px; }
.cc-unit { font-size: 11.5px; color: var(--muted); font-weight: 400; margin-left: 6px; }
.cc-rules { display: flex; flex-direction: column; gap: 6px; margin: 14px 0; padding: 12px 0; border-top: 1px dashed var(--line); border-bottom: 1px dashed var(--line); }
.cc-rules > div { display: flex; justify-content: space-between; font-size: 12.5px; }
.cc-foot { display: flex; justify-content: space-between; margin-top: auto; }
.formula { display: grid; grid-template-columns: repeat(2, 1fr); gap: 16px; }
.f-item { background: #f8fafd; border-radius: 11px; padding: 14px 16px; }
.f-title { font-size: 12.5px; font-weight: 600; color: var(--primary); margin-bottom: 6px; }
.f-body { font-size: 12.5px; line-height: 1.8; color: #4a5770; }
.f-note { color: var(--muted); }
.form-row { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
</style>

<template>
  <div>
    <div class="page-head">
      <div>
        <h1>我的钱包</h1>
        <p>余额可用于支付行程车费，充值实时到账</p>
      </div>
    </div>

    <div class="grid grid-3 section-gap">
      <div class="balance-card">
        <div class="bc-label">账户余额（元）</div>
        <div class="bc-amount">{{ money(wallet.balance) }}</div>
        <div class="bc-foot">
          <span>累计消费 ¥{{ money(wallet.totalConsume) }}</span>
          <el-button class="bc-btn" size="small" @click="dialog = true">立即充值</el-button>
        </div>
        <svg class="bc-deco" viewBox="0 0 200 120">
          <circle cx="170" cy="20" r="60" fill="rgba(255,255,255,.08)" />
          <circle cx="150" cy="100" r="45" fill="rgba(255,255,255,.06)" />
        </svg>
      </div>

      <div class="card card-pad stat">
        <div class="s-label">本月行程</div>
        <div class="s-num">{{ monthOrders }}<em>单</em></div>
        <div class="s-foot muted">平均单次 ¥{{ avgPrice }}</div>
      </div>

      <div class="card card-pad stat">
        <div class="s-label">累计节省</div>
        <div class="s-num">¥ {{ money(wallet.totalConsume * 0.05) }}</div>
        <div class="s-foot muted">会员折扣与优惠券累计</div>
      </div>
    </div>

    <div class="card card-pad">
      <div class="card-title">
        <span>账单流水</span>
        <span class="sub">最近 20 条</span>
      </div>
      <el-table :data="wallet.records" style="width: 100%">
        <el-table-column prop="createTime" label="时间" width="170">
          <template #default="{ row }">{{ dt(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="类型" width="110">
          <template #default="{ row }">
            <el-tag size="small" :type="typeMap[row.type].type" effect="light">{{ typeMap[row.type].text }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="说明" />
        <el-table-column prop="orderNo" label="关联订单" width="170">
          <template #default="{ row }"><span class="mono muted">{{ row.orderNo || '-' }}</span></template>
        </el-table-column>
        <el-table-column label="金额" width="120" align="right">
          <template #default="{ row }">
            <span :class="row.amount > 0 ? 'in' : 'out'">{{ row.amount > 0 ? '+' : '' }}{{ money(row.amount) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="余额" width="110" align="right">
          <template #default="{ row }">{{ money(row.balanceAfter) }}</template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialog" title="账户充值" width="420px">
      <div class="amounts">
        <div
          v-for="a in [50, 100, 200, 500]"
          :key="a"
          class="amt"
          :class="{ on: amount === a }"
          @click="amount = a"
        >
          <span class="amt-num">{{ a }}</span>
          <span class="amt-unit">元</span>
          <span v-if="a >= 200" class="amt-tip">送 {{ a / 20 }} 元券</span>
        </div>
      </div>
      <el-input-number v-model="amount" :min="1" :step="10" style="width: 100%" class="mt12" />
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="recharge">确认充值</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../../api/http'
import { dt, money } from '../../utils/format'

const wallet = ref({ balance: 0, totalConsume: 0, records: [] })
const dialog = ref(false)
const amount = ref(100)
const monthOrders = ref(0)

const typeMap = {
  1: { text: '充值', type: 'success' },
  2: { text: '消费', type: 'primary' },
  3: { text: '收入', type: 'success' },
  4: { text: '退款', type: 'warning' },
  5: { text: '提现', type: 'info' }
}

const avgPrice = computed(() => {
  const consume = wallet.value.records.filter((r) => r.type === 2)
  if (!consume.length) return '0.00'
  return money(consume.reduce((s, r) => s + Math.abs(r.amount), 0) / consume.length)
})

async function load() {
  wallet.value = await http.get('/orders/wallet')
  const res = await http.get('/orders/mine', { params: { page: 1, size: 50 } })
  monthOrders.value = res.rows.filter((o) => o.status === 3).length
}

async function recharge() {
  await http.post('/orders/recharge', { amount: amount.value })
  ElMessage.success(`充值成功 ¥${amount.value}`)
  dialog.value = false
  load()
}

onMounted(load)
</script>

<style scoped>
.balance-card {
  position: relative;
  overflow: hidden;
  border-radius: var(--radius);
  padding: 22px 24px;
  color: #fff;
  background: linear-gradient(135deg, #1b54d6 0%, #2e6bf6 55%, #5b8dff 100%);
  box-shadow: 0 12px 30px rgba(46, 107, 246, 0.28);
  display: flex;
  flex-direction: column;
}

.bc-label { font-size: 12.5px; opacity: 0.82; }
.bc-amount { font-size: 38px; font-weight: 700; letter-spacing: -1px; margin: 8px 0 2px; font-family: "DIN Alternate", sans-serif; }
.bc-foot { margin-top: auto; display: flex; align-items: center; justify-content: space-between; font-size: 12px; opacity: 0.9; }
.bc-btn { background: rgba(255, 255, 255, 0.16); border: 1px solid rgba(255, 255, 255, 0.4); color: #fff; }
.bc-deco { position: absolute; right: -20px; top: -10px; width: 200px; height: 120px; }

.stat { display: flex; flex-direction: column; }
.s-label { font-size: 12.5px; color: var(--muted); }
.s-num { font-size: 30px; font-weight: 700; margin: 10px 0 4px; letter-spacing: -0.5px; }
.s-num em { font-size: 13px; font-style: normal; color: var(--muted); margin-left: 4px; }
.s-foot { font-size: 12px; margin-top: auto; }

.in { color: var(--success); font-weight: 600; }
.out { color: var(--ink); font-weight: 600; }

.amounts { display: grid; grid-template-columns: repeat(2, 1fr); gap: 10px; }
.amt { position: relative; border: 1.5px solid var(--line); border-radius: 11px; padding: 14px; cursor: pointer; text-align: center; transition: all 0.16s; }
.amt.on { border-color: var(--primary); background: var(--primary-soft); }
.amt-num { font-size: 20px; font-weight: 700; }
.amt-unit { font-size: 12px; color: var(--muted); margin-left: 2px; }
.amt-tip { position: absolute; top: -8px; right: 8px; font-size: 10.5px; background: var(--accent); color: #fff; padding: 1px 6px; border-radius: 6px; }
.mt12 { margin-top: 12px; }
</style>

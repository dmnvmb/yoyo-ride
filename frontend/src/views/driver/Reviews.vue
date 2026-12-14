<template>
  <div>
    <div class="page-head">
      <div>
        <h1>乘客评价</h1>
        <p>乘客对您服务的真实反馈，评分将影响平台派单优先级</p>
      </div>
      <div class="score-box">
        <div class="sb-num">{{ avg }}</div>
        <div class="sb-info">
          <el-rate :model-value="Number(avg)" disabled allow-half />
          <div class="muted">共 {{ list.length }} 条评价</div>
        </div>
      </div>
    </div>

    <div class="reviews">
      <div v-for="r in list" :key="r.id" class="card review">
        <div class="r-head">
          <el-avatar :size="38" class="ava">{{ r.passengerName?.slice(0, 1) }}</el-avatar>
          <div class="r-user">
            <div class="r-name">{{ r.passengerName }}</div>
            <div class="muted r-time">{{ dt(r.createTime) }}</div>
          </div>
          <el-rate :model-value="r.score" disabled />
        </div>
        <div class="r-tags" v-if="r.tag">
          <el-tag size="small" effect="plain" round>{{ r.tag }}</el-tag>
        </div>
        <p class="r-content">{{ r.content || '乘客未填写评价内容' }}</p>
        <div class="r-order muted">订单号 {{ r.orderNo }}</div>
      </div>
      <el-empty v-if="!list.length" description="暂无评价" />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import http from '../../api/http'
import { dt } from '../../utils/format'

const list = ref([])

const avg = computed(() => {
  if (!list.value.length) return '5.0'
  return (list.value.reduce((s, r) => s + r.score, 0) / list.value.length).toFixed(1)
})

onMounted(async () => {
  list.value = await http.get('/orders/driver-evaluations')
})
</script>

<style scoped>
.score-box { display: flex; align-items: center; gap: 16px; background: #fff; border: 1px solid var(--line); border-radius: 13px; padding: 10px 20px; }
.sb-num { font-size: 30px; font-weight: 700; color: #f5a623; letter-spacing: -1px; }
.sb-info { font-size: 12px; }
.reviews { display: grid; grid-template-columns: repeat(auto-fill, minmax(340px, 1fr)); gap: 14px; }
.review { padding: 18px 20px; }
.r-head { display: flex; align-items: center; gap: 10px; }
.ava { background: #eef3fd; color: var(--primary); font-size: 14px; }
.r-user { flex: 1; }
.r-name { font-size: 14px; font-weight: 600; }
.r-time { font-size: 11.5px; }
.r-tags { margin: 12px 0 8px; }
.r-content { font-size: 13.5px; line-height: 1.8; color: #33405a; margin: 0 0 10px; }
.r-order { font-size: 11px; }
</style>

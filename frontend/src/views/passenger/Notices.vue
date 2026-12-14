<template>
  <div>
    <div class="page-head">
      <div>
        <h1>平台公告</h1>
        <p>计价规则调整、服务规范与运营活动通知</p>
      </div>
    </div>

    <div class="grid cols">
      <div class="card card-pad list">
        <div
          v-for="(n, i) in notices"
          :key="n.id"
          class="notice"
          :class="{ active: current && current.id === n.id }"
          @click="current = n"
        >
          <div class="n-left">
            <span class="n-idx">{{ String(i + 1).padStart(2, '0') }}</span>
            <div>
              <div class="n-title">{{ n.title }}</div>
              <div class="n-meta muted">{{ dt(n.createTime) }} · {{ n.publisher }}</div>
            </div>
          </div>
          <el-icon class="n-arrow"><ArrowRight /></el-icon>
        </div>
      </div>

      <div class="card card-pad article" v-if="current">
        <div class="a-tag">平台公告</div>
        <h2>{{ current.title }}</h2>
        <div class="a-meta muted">{{ current.publisher }} · {{ dt(current.createTime) }}</div>
        <el-divider />
        <p class="a-content">{{ current.content }}</p>
        <div class="a-foot muted">悠悠网约车运营团队</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import http from '../../api/http'
import { dt } from '../../utils/format'

const notices = ref([])
const current = ref(null)

onMounted(async () => {
  notices.value = await http.get('/public/notices')
  current.value = notices.value[0] || null
})
</script>

<style scoped>
.cols { grid-template-columns: 420px minmax(0, 1fr); align-items: start; }
.list { padding: 10px; }
.notice { display: flex; align-items: center; justify-content: space-between; padding: 14px; border-radius: 11px; cursor: pointer; transition: all 0.16s; }
.notice:hover { background: #f7f9fd; }
.notice.active { background: var(--primary-soft); }
.n-left { display: flex; align-items: center; gap: 14px; }
.n-idx { font-size: 13px; font-weight: 700; color: #c2cbd9; font-family: "DIN Alternate", sans-serif; }
.notice.active .n-idx { color: var(--primary); }
.n-title { font-size: 14px; font-weight: 600; margin-bottom: 4px; }
.n-meta { font-size: 11.5px; }
.n-arrow { color: #c6cedb; font-size: 13px; }
.article { min-height: 480px; }
.a-tag { display: inline-block; font-size: 11.5px; color: var(--primary); background: var(--primary-soft); padding: 3px 10px; border-radius: 20px; margin-bottom: 14px; }
.article h2 { font-size: 22px; margin: 0 0 10px; letter-spacing: -0.3px; line-height: 1.5; }
.a-meta { font-size: 12.5px; }
.a-content { font-size: 14.5px; line-height: 2; color: #33405a; white-space: pre-wrap; }
.a-foot { font-size: 12.5px; text-align: right; margin-top: 30px; }
@media (max-width: 1200px) { .cols { grid-template-columns: 1fr; } }
</style>

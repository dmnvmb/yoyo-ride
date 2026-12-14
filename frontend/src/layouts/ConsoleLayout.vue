<template>
  <div class="layout">
    <aside class="side">
      <div class="brand" @click="$router.push('/')">
        <div class="logo">
          <svg viewBox="0 0 32 32" width="26" height="26">
            <path d="M16 3C10.5 3 6 7.4 6 12.8c0 6.6 8.4 14.6 9.2 15.3.4.4 1.2.4 1.6 0 .8-.7 9.2-8.7 9.2-15.3C26 7.4 21.5 3 16 3z" fill="#fff" opacity=".18"/>
            <path d="M16 5.2C11.6 5.2 8 8.6 8 12.8c0 5.2 6.2 11.7 8 13.5 1.8-1.8 8-8.3 8-13.5 0-4.2-3.6-7.6-8-7.6z" fill="#fff"/>
            <circle cx="16" cy="12.8" r="3.4" fill="#2e6bf6"/>
          </svg>
        </div>
        <div class="brand-text">
          <strong>悠悠网约车</strong>
          <span>YoYo Ride Platform</span>
        </div>
      </div>

      <div class="role-tag">
        <span class="dot"></span>{{ roleLabel }}
      </div>

      <nav class="menu">
        <router-link
          v-for="item in menus"
          :key="item.path"
          :to="item.path"
          class="menu-item"
          active-class="active"
        >
          <el-icon><component :is="item.meta.icon" /></el-icon>
          <span>{{ item.meta.title }}</span>
        </router-link>
      </nav>

      <div class="side-foot">
        <div class="help">
          <div class="help-title">需要帮助？</div>
          <div class="help-sub">客服热线 400-888-6666</div>
        </div>
      </div>
    </aside>

    <main class="main">
      <header class="topbar">
        <div class="crumb">
          <span class="muted">{{ roleLabel }}</span>
          <el-icon class="sep"><ArrowRight /></el-icon>
          <span>{{ currentTitle }}</span>
        </div>
        <div class="top-right">
          <span class="clock">{{ today }}</span>
          <el-popover placement="bottom-end" :width="200" trigger="click">
            <template #reference>
              <div class="user">
                <el-avatar :size="32" class="avatar">{{ avatarText }}</el-avatar>
                <span class="uname">{{ user.realName || user.nickname || user.username }}</span>
                <el-icon><ArrowDown /></el-icon>
              </div>
            </template>
            <div class="pop">
              <div class="pop-row">
                <span class="muted">账号</span>
                <span>{{ user.phone || user.username }}</span>
              </div>
              <div class="pop-row">
                <span class="muted">角色</span>
                <span>{{ roleLabel }}</span>
              </div>
              <el-button class="logout" size="small" @click="logout">退出登录</el-button>
            </div>
          </el-popover>
        </div>
      </header>

      <section class="content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </section>
    </main>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { ElNotification } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'
import http from '../api/http'

const route = useRoute()
const router = useRouter()
const user = ref({})

const menus = computed(() =>
  router.options.routes
    .find((r) => r.path === '/' + localStorage.getItem('nc_role'))
    ?.children.filter((c) => c.meta && c.meta.menu)
    .map((c) => ({ path: '/' + localStorage.getItem('nc_role') + '/' + c.path, meta: c.meta })) || []
)

const roleLabel = computed(() => {
  const r = localStorage.getItem('nc_role')
  return { passenger: '乘客端', driver: '司机端', admin: '管理后台' }[r] || ''
})

const currentTitle = computed(() => route.meta.title || '')
const avatarText = computed(() => {
  const n = user.value.realName || user.value.nickname || 'U'
  return n.slice(0, 1)
})

const today = new Date().toLocaleDateString('zh-CN', {
  year: 'numeric',
  month: 'long',
  day: 'numeric',
  weekday: 'long'
})

const wsTitles = {
  NEW_ORDER: '接到新订单', ORDER_ACCEPTED: '司机已接单', TRIP_STARTED: '行程开始',
  TRIP_FINISHED: '行程结束', ORDER_CANCELED: '订单已取消', ORDER_TIMEOUT: '订单超时', TEST: '测试通知'
}
let socket = null
let reconnectTimer = null

function connectWs() {
  const role = localStorage.getItem('nc_role')
  let uid = null
  try {
    const u = JSON.parse(localStorage.getItem('nc_user') || '{}')
    uid = u.id || u.userId
  } catch (e) { /* 忽略 */ }
  if (!role || !uid || socket) return
  const proto = location.protocol === 'https:' ? 'wss' : 'ws'
  socket = new WebSocket(`${proto}://${location.host}/ws/notify?role=${role}&uid=${uid}`)
  socket.onmessage = (e) => {
    try {
      const m = JSON.parse(e.data)
      if (!m.type || m.type === 'PONG') return
      ElNotification({
        title: wsTitles[m.type] || '系统通知',
        message: m.content || '你有一条新消息',
        type: m.type === 'ORDER_CANCELED' || m.type === 'ORDER_TIMEOUT' ? 'warning' : 'info',
        duration: 4500
      })
    } catch (err) { /* 忽略非法消息 */ }
  }
  socket.onclose = () => {
    socket = null
    if (localStorage.getItem('nc_token')) {
      reconnectTimer = setTimeout(connectWs, 3000)
    }
  }
  socket.onerror = () => socket && socket.close()
}

onMounted(async () => {
  const cached = localStorage.getItem('nc_user')
  if (cached) user.value = JSON.parse(cached)
  try {
    const me = await http.get('/auth/me')
    user.value = me
    localStorage.setItem('nc_user', JSON.stringify(me))
  } catch (e) {
    /* 忽略 */
  }
  connectWs()
})

onUnmounted(() => {
  clearTimeout(reconnectTimer)
  if (socket) socket.close()
})

function logout() {
  clearTimeout(reconnectTimer)
  if (socket) socket.close()
  localStorage.clear()
  router.push('/login')
}
</script>

<style scoped>
.layout {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.side {
  width: 232px;
  flex: 0 0 232px;
  background: linear-gradient(180deg, #101a2b 0%, #16233a 100%);
  color: #cdd6e4;
  display: flex;
  flex-direction: column;
  padding: 22px 16px 16px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 0 6px 20px;
}

.logo {
  width: 38px;
  height: 38px;
  border-radius: 11px;
  background: linear-gradient(135deg, #2e6bf6, #6d9bff);
  display: grid;
  place-items: center;
}

.brand-text strong {
  display: block;
  color: #fff;
  font-size: 16px;
  letter-spacing: 0.5px;
}

.brand-text span {
  font-size: 11px;
  color: #7d8ba3;
  letter-spacing: 1px;
}

.role-tag {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  margin: 0 6px 18px;
  padding: 6px 12px;
  font-size: 12px;
  border-radius: 20px;
  background: rgba(46, 107, 246, 0.16);
  color: #9dbcff;
  width: fit-content;
}

.role-tag .dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #4d8bff;
  box-shadow: 0 0 0 3px rgba(77, 139, 255, 0.18);
}

.menu {
  display: flex;
  flex-direction: column;
  gap: 4px;
  overflow-y: auto;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 11px 13px;
  border-radius: 10px;
  font-size: 14px;
  color: #aab6c8;
  transition: all 0.18s;
}

.menu-item:hover {
  background: rgba(255, 255, 255, 0.06);
  color: #fff;
}

.menu-item.active {
  background: linear-gradient(90deg, #2e6bf6, #4d8bff);
  color: #fff;
  box-shadow: 0 6px 18px rgba(46, 107, 246, 0.35);
}

.side-foot {
  margin-top: auto;
}

.help {
  border-radius: 12px;
  padding: 14px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.07);
}

.help-title {
  font-size: 13px;
  color: #fff;
  margin-bottom: 4px;
}

.help-sub {
  font-size: 12px;
  color: #7d8ba3;
}

.main {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.topbar {
  height: 64px;
  flex: 0 0 64px;
  background: #fff;
  border-bottom: 1px solid var(--line);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 26px;
}

.crumb {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}

.sep {
  font-size: 11px;
  color: #c4ccda;
}

.top-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.clock {
  font-size: 12px;
  color: var(--muted);
}

.user {
  display: flex;
  align-items: center;
  gap: 9px;
  cursor: pointer;
  padding: 5px 10px 5px 5px;
  border-radius: 24px;
  transition: background 0.18s;
}

.user:hover {
  background: #f4f6fa;
}

.avatar {
  background: linear-gradient(135deg, #2e6bf6, #6d9bff);
  font-size: 13px;
}

.uname {
  font-size: 13px;
  font-weight: 500;
}

.pop-row {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  padding: 5px 0;
}

.logout {
  width: 100%;
  margin-top: 10px;
}

.content {
  flex: 1;
  overflow-y: auto;
  padding: 24px 26px 30px;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.16s ease, transform 0.16s ease;
}

.fade-enter-from {
  opacity: 0;
  transform: translateY(6px);
}

.fade-leave-to {
  opacity: 0;
}
</style>

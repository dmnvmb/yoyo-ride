<template>
  <div class="login">
    <!-- 左侧品牌区 -->
    <section class="brand-side">
      <svg class="bg-lines" viewBox="0 0 700 900" preserveAspectRatio="xMidYMid slice">
        <defs>
          <linearGradient id="g1" x1="0" y1="0" x2="1" y2="1">
            <stop offset="0" stop-color="#2e6bf6" stop-opacity=".55" />
            <stop offset="1" stop-color="#2e6bf6" stop-opacity="0" />
          </linearGradient>
        </defs>
        <path d="M-40 640 C 140 600 210 460 380 430 S 640 330 760 250" stroke="url(#g1)" stroke-width="2" fill="none" stroke-dasharray="7 9" />
        <path d="M-40 720 C 180 690 250 540 430 520 S 660 430 780 360" stroke="rgba(255,255,255,.13)" stroke-width="1.6" fill="none" />
        <path d="M120 900 C 180 700 330 640 420 470 S 520 200 610 60" stroke="rgba(255,255,255,.08)" stroke-width="1.4" fill="none" />
        <circle cx="380" cy="430" r="7" fill="#fff" />
        <circle cx="380" cy="430" r="18" fill="#fff" opacity=".16" />
        <circle cx="560" cy="300" r="5" fill="#ff8a3d" />
        <circle cx="560" cy="300" r="13" fill="#ff8a3d" opacity=".2" />
      </svg>
      <div class="brand-inner">
        <div class="logo-row">
          <div class="logo">
            <svg viewBox="0 0 32 32" width="24" height="24">
              <path d="M16 4C11 4 7 8 7 12.9c0 6 8 13.6 8.6 14.2.2.2.6.2.8 0C17.6 26.5 25 19 25 12.9 25 8 21 4 16 4z" fill="#fff" />
              <circle cx="16" cy="12.9" r="3.2" fill="#2e6bf6" />
            </svg>
          </div>
          <span>悠悠网约车 · YoYo Ride</span>
        </div>
        <h1>让每一次出行<br />都准时抵达</h1>
        <p class="slogan">
          覆盖乘客叫车、司机接单、平台调度与运营管理的全流程解决方案，
          实时计价、智能派单、行程可追溯。
        </p>
        <div class="metrics">
          <div>
            <strong>189</strong>
            <span>累计订单</span>
          </div>
          <div>
            <strong>4.3<em>分</em></strong>
            <span>平均服务评分</span>
          </div>
          <div>
            <strong>20<em>%</em></strong>
            <span>平台服务费率</span>
          </div>
        </div>
      </div>
    </section>

    <!-- 右侧登录区 -->
    <section class="form-side">
      <div class="form-box">
        <h2>欢迎回来</h2>
        <p class="welcome">请选择身份并登录，体验完整业务闭环</p>

        <div class="role-tabs">
          <div
            v-for="r in roles"
            :key="r.value"
            class="role-tab"
            :class="{ active: form.role === r.value }"
            @click="form.role = r.value"
          >
            <el-icon><component :is="r.icon" /></el-icon>
            <span>{{ r.label }}</span>
          </div>
        </div>

        <el-form :model="form" label-position="top" @submit.prevent>
          <el-form-item :label="form.role === 'admin' ? '管理员账号' : '手机号'">
            <el-input v-model="form.account" size="large" :placeholder="placeholder" :prefix-icon="User" />
          </el-form-item>
          <el-form-item label="登录密码">
            <el-input
              v-model="form.password"
              size="large"
              type="password"
              show-password
              placeholder="请输入密码"
              :prefix-icon="Lock"
              @keyup.enter="submit"
            />
          </el-form-item>
        </el-form>

        <div class="row-between">
          <el-checkbox v-model="remember">记住登录状态</el-checkbox>
          <a class="link" @click="msg('请联系平台客服 400-888-6666 重置密码')">忘记密码？</a>
        </div>

        <el-button type="primary" size="large" class="submit" :loading="loading" @click="submit">
          登 录
        </el-button>

        <div class="demo">
          <div class="demo-title">演示账号（点击自动填充）</div>
          <div class="demo-list">
            <div class="demo-item" @click="fill('13800000001', 'passenger')">
              <span class="badge badge-p">乘客</span>13800000001
            </div>
            <div class="demo-item" @click="fill('13700000001', 'driver')">
              <span class="badge badge-d">司机</span>13700000001
            </div>
            <div class="demo-item" @click="fill('admin', 'admin')">
              <span class="badge badge-a">管理</span>admin
            </div>
          </div>
          <div class="demo-pwd">统一密码：123456</div>
        </div>

        <div class="register" v-if="form.role === 'passenger'">
          还没有账号？<a class="link" @click="showRegister = true">立即注册</a>
        </div>
      </div>
    </section>

    <el-dialog v-model="showRegister" title="注册乘客账号" width="420px">
      <el-form :model="reg" label-width="76px">
        <el-form-item label="手机号"><el-input v-model="reg.phone" maxlength="11" placeholder="11位手机号" /></el-form-item>
        <el-form-item label="昵称"><el-input v-model="reg.nickname" placeholder="请输入昵称" /></el-form-item>
        <el-form-item label="密码"><el-input v-model="reg.password" type="password" placeholder="请输入密码" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRegister = false">取消</el-button>
        <el-button type="primary" @click="doRegister">注册并登录</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import http from '../api/http'

const router = useRouter()
const loading = ref(false)
const remember = ref(true)
const showRegister = ref(false)

const roles = [
  { value: 'passenger', label: '乘客', icon: 'User' },
  { value: 'driver', label: '司机', icon: 'Van' },
  { value: 'admin', label: '管理员', icon: 'Setting' }
]

const form = reactive({ role: 'passenger', account: '13800000001', password: '123456' })
const reg = reactive({ phone: '', nickname: '', password: '' })

const placeholder = computed(() =>
  form.role === 'admin' ? '请输入管理员账号' : '请输入11位手机号'
)

function msg(text) {
  ElMessage.info(text)
}

function fill(account, role) {
  form.role = role
  form.account = account
  form.password = '123456'
}

async function submit() {
  if (!form.account || !form.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  loading.value = true
  try {
    const data = await http.post('/auth/login', form)
    localStorage.setItem('nc_token', data.token)
    localStorage.setItem('nc_role', data.role)
    localStorage.setItem('nc_user', JSON.stringify(data.user))
    ElMessage.success('登录成功')
    router.push('/' + data.role)
  } finally {
    loading.value = false
  }
}

async function doRegister() {
  if (!reg.phone || !reg.password) {
    ElMessage.warning('手机号和密码不能为空')
    return
  }
  await http.post('/auth/register', reg)
  showRegister.value = false
  form.account = reg.phone
  form.password = reg.password
  await submit()
}
</script>

<style scoped>
.login {
  height: 100vh;
  display: flex;
  background: #fff;
}

.brand-side {
  position: relative;
  flex: 1.15;
  background: radial-gradient(120% 120% at 10% 0%, #1c3a7a 0%, #0e1a30 55%, #0b1424 100%);
  color: #fff;
  overflow: hidden;
  display: flex;
  align-items: center;
}

.bg-lines {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
}

.brand-inner {
  position: relative;
  padding: 0 clamp(40px, 7vw, 96px);
  max-width: 620px;
}

.logo-row {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  letter-spacing: 1px;
  color: #cfdcf5;
  margin-bottom: 46px;
}

.logo {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  background: linear-gradient(135deg, #2e6bf6, #6d9bff);
  display: grid;
  place-items: center;
}

h1 {
  font-size: clamp(32px, 3.2vw, 46px);
  line-height: 1.28;
  margin: 0 0 20px;
  letter-spacing: -0.5px;
}

.slogan {
  font-size: 14.5px;
  line-height: 1.9;
  color: #a9bad6;
  max-width: 460px;
  margin: 0 0 52px;
}

.metrics {
  display: flex;
  gap: 46px;
}

.metrics strong {
  font-size: 28px;
  font-weight: 700;
  display: block;
  letter-spacing: -0.5px;
}

.metrics em {
  font-size: 15px;
  font-style: normal;
  margin-left: 2px;
  color: #8fb2ff;
}

.metrics span {
  font-size: 12.5px;
  color: #8397b5;
}

.form-side {
  width: 520px;
  flex: 0 0 520px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
}

.form-box {
  width: 100%;
  max-width: 368px;
}

h2 {
  font-size: 26px;
  margin: 0 0 8px;
  letter-spacing: -0.4px;
}

.welcome {
  font-size: 13px;
  color: var(--muted);
  margin: 0 0 26px;
}

.role-tabs {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  background: #f4f6fa;
  padding: 5px;
  border-radius: 12px;
  margin-bottom: 22px;
}

.role-tab {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 9px 0;
  font-size: 13.5px;
  border-radius: 9px;
  color: #64718a;
  cursor: pointer;
  transition: all 0.18s;
}

.role-tab.active {
  background: #fff;
  color: var(--primary);
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(18, 26, 38, 0.09);
}

.row-between {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 4px 0 20px;
  font-size: 13px;
}

.link {
  color: var(--primary);
  cursor: pointer;
}

.submit {
  width: 100%;
  height: 46px;
  font-size: 15px;
  letter-spacing: 4px;
  border-radius: 11px;
  background: linear-gradient(135deg, #2e6bf6, #4d8bff);
  border: none;
  box-shadow: 0 10px 24px rgba(46, 107, 246, 0.28);
}

.demo {
  margin-top: 26px;
  padding: 14px 16px;
  background: #f8fafd;
  border: 1px dashed #dde5f2;
  border-radius: 12px;
}

.demo-title {
  font-size: 12px;
  color: var(--muted);
  margin-bottom: 10px;
}

.demo-list {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 6px;
}

.demo-item {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  font-size: 11.5px;
  color: #46536b;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 8px;
  padding: 5px 9px;
  cursor: pointer;
  transition: all 0.16s;
}

.demo-item:hover {
  border-color: #b9cdfb;
  color: var(--primary);
}

.badge {
  font-size: 11px;
  padding: 1px 6px;
  border-radius: 5px;
}

.badge-p { background: var(--primary-soft); color: var(--primary); }
.badge-d { background: #e9f8f0; color: #12b76a; }
.badge-a { background: var(--accent-soft); color: #d97706; }

.demo-pwd {
  font-size: 12px;
  color: var(--muted);
  margin-top: 9px;
}

.register {
  text-align: center;
  font-size: 13px;
  color: var(--muted);
  margin-top: 22px;
}

@media (max-width: 1080px) {
  .brand-side { display: none; }
  .form-side { flex: 1; width: 100%; }
}
</style>

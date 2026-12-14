import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', component: () => import('../views/Login.vue'), meta: { public: true } },

  {
    path: '/passenger',
    component: () => import('../layouts/ConsoleLayout.vue'),
    meta: { role: 'passenger' },
    children: [
      { path: '', redirect: '/passenger/ride' },
      { path: 'ride', component: () => import('../views/passenger/Ride.vue'), meta: { title: '呼叫车辆', icon: 'Van', menu: true } },
      { path: 'orders', component: () => import('../views/passenger/Orders.vue'), meta: { title: '我的行程', icon: 'Tickets', menu: true } },
      { path: 'wallet', component: () => import('../views/passenger/Wallet.vue'), meta: { title: '我的钱包', icon: 'Wallet', menu: true } },
      { path: 'complaints', component: () => import('../views/passenger/Complaints.vue'), meta: { title: '投诉建议', icon: 'ChatLineSquare', menu: true } },
      { path: 'notices', component: () => import('../views/passenger/Notices.vue'), meta: { title: '平台公告', icon: 'Bell', menu: true } }
    ]
  },

  {
    path: '/driver',
    component: () => import('../layouts/ConsoleLayout.vue'),
    meta: { role: 'driver' },
    children: [
      { path: '', redirect: '/driver/hall' },
      { path: 'hall', component: () => import('../views/driver/Hall.vue'), meta: { title: '接单大厅', icon: 'Location', menu: true } },
      { path: 'orders', component: () => import('../views/driver/Orders.vue'), meta: { title: '我的行程', icon: 'Tickets', menu: true } },
      { path: 'income', component: () => import('../views/driver/Income.vue'), meta: { title: '收益统计', icon: 'TrendCharts', menu: true } },
      { path: 'reviews', component: () => import('../views/driver/Reviews.vue'), meta: { title: '乘客评价', icon: 'Star', menu: true } }
    ]
  },

  {
    path: '/admin',
    component: () => import('../layouts/ConsoleLayout.vue'),
    meta: { role: 'admin' },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', component: () => import('../views/admin/Dashboard.vue'), meta: { title: '数据看板', icon: 'DataLine', menu: true } },
      { path: 'drivers', component: () => import('../views/admin/Drivers.vue'), meta: { title: '司机管理', icon: 'Avatar', menu: true } },
      { path: 'passengers', component: () => import('../views/admin/Passengers.vue'), meta: { title: '乘客管理', icon: 'User', menu: true } },
      { path: 'orders', component: () => import('../views/admin/Orders.vue'), meta: { title: '订单管理', icon: 'List', menu: true } },
      { path: 'cartypes', component: () => import('../views/admin/CarTypes.vue'), meta: { title: '车型计价', icon: 'PriceTag', menu: true } },
      { path: 'complaints', component: () => import('../views/admin/Complaints.vue'), meta: { title: '投诉处理', icon: 'ChatDotSquare', menu: true } },
      { path: 'evaluations', component: () => import('../views/admin/Evaluations.vue'), meta: { title: '评价管理', icon: 'Star', menu: true } },
      { path: 'notices', component: () => import('../views/admin/Notices.vue'), meta: { title: '公告管理', icon: 'Bell', menu: true } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const token = localStorage.getItem('nc_token')
  const role = localStorage.getItem('nc_role')
  if (to.meta.public) return true
  if (!token) return '/login'
  const need = to.matched.find((r) => r.meta && r.meta.role)
  if (need && role !== need.meta.role) {
    return '/' + role
  }
  return true
})

export default router

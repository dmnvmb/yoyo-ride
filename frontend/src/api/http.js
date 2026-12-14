import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const http = axios.create({
  baseURL: '/api',
  timeout: 15000
})

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('nc_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (res) => {
    const body = res.data
    if (body && body.code === 0) {
      return body.data
    }
    if (body && body.code === 401) {
      localStorage.clear()
      router.push('/login')
      ElMessage.warning('登录已失效，请重新登录')
      return Promise.reject(body)
    }
    ElMessage.error((body && body.msg) || '请求失败')
    return Promise.reject(body)
  },
  (err) => {
    ElMessage.error('网络异常：' + err.message)
    return Promise.reject(err)
  }
)

export default http

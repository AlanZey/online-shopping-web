import axios from 'axios'
import { useUserStore } from '../store/user'

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 5000
})

// 请求拦截器：自动加上 Token
request.interceptors.request.use(config => {
  const userStore = useUserStore()
  const isAuthRequest = config.url === '/auth/login' || config.url === '/auth/register'
  if (userStore.token && !isAuthRequest) {
    config.headers['Authorization'] = `Bearer ${userStore.token}`
  }
  return config
})

// 响应拦截器：统一处理错误
request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 200) {
      return res.data
    } else {
      alert(res.message || '请求失败')
      return Promise.reject(new Error(res.message))
    }
  },
  error => {
    if (error.response && error.response.status === 401) {
      alert('登录已过期，请重新登录')
      const userStore = useUserStore()
      userStore.logout()
      window.location.href = '/login'
    } else if (error.response && error.response.status === 403) {
      const message = error.response.data?.message
      alert(message || '请求被服务器拒绝，请刷新页面后重试')
    } else if (!error.response) {
      alert('无法连接后端服务，请确认 http://localhost:8080 已启动')
    } else {
      alert(error.message || '网络错误')
    }
    return Promise.reject(error)
  }
)

export default request

import axios from 'axios'
import { ElMessage } from 'element-plus'

let authFailureHandled = false

export const http = axios.create({
  baseURL: '/api',
  timeout: 10000
})

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('mall_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && body.success === false) {
      ElMessage.error(body.message || '请求失败')
      return Promise.reject(new Error(body.message || '请求失败'))
    }
    return body?.data ?? body
  },
  (error) => {
    const status = error.response?.status
    if ((status === 401 || status === 403) && !authFailureHandled) {
      authFailureHandled = true
      localStorage.removeItem('mall_token')
      localStorage.removeItem('mall_user')
      ElMessage.closeAll()
      ElMessage.error(status === 403 ? '登录状态已失效，请重新登录' : '请先登录')
      setTimeout(() => {
        const current = window.location.pathname + window.location.search
        window.location.href = `/login?redirect=${encodeURIComponent(current)}`
      }, 400)
      return Promise.reject(error)
    }
    const message = error.response?.data?.message || (status ? `请求失败，状态码 ${status}` : error.message) || '网络异常'
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

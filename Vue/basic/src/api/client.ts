/**
 * Axios 实例配置
 * - 自动附加 JWT Token 到请求头
 * - 统一处理错误响应
 */
import axios from 'axios'

const apiClient = axios.create({
  baseURL: 'http://localhost:8088/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

/**
 * 请求拦截器：自动附加 Authorization 头
 */
apiClient.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

/**
 * 响应拦截器：统一错误处理
 */
apiClient.interceptors.response.use(
  (response) => response.data, // 直接返回 data，方便调用方使用
  (error) => {
    if (error.response) {
      const { status, data } = error.response
      // 401 未认证 → 跳转登录页
      if (status === 401) {
        localStorage.removeItem('token')
        localStorage.removeItem('userId')
        window.location.href = '/login'
      }
      return Promise.reject(new Error(data?.message || '请求失败'))
    }
    return Promise.reject(new Error('网络错误，请检查连接'))
  }
)

export default apiClient

import axios from 'axios'
import { ElMessage } from 'element-plus/es/components/message/index.mjs'
import router from '@/router'
import { clearAuth, getToken } from '@/utils/auth'

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 10000
})

let isRedirectingToLogin = false

request.interceptors.request.use(
  (config) => {
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

request.interceptors.response.use(
  (response) => {
    const res = response.data

    if (res.code !== 200 && res.code !== 0) {
      if (res.code === 401) {
        handleUnauthorized(res.message)
        return Promise.reject(new Error(res.message || '登录状态已失效'))
      }

      if (res.code === 403) {
        ElMessage.error(res.message || '无权访问')
        return Promise.reject(new Error(res.message || '无权访问'))
      }

      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }

    return res
  },
  (error) => {
    const status = error.response?.status
    const message = error.response?.data?.message || error.message || '网络错误'

    if (status === 401) {
      handleUnauthorized(message)
      return Promise.reject(error)
    }

    if (status === 403) {
      ElMessage.error(message)
      return Promise.reject(error)
    }

    ElMessage.error(message)
    return Promise.reject(error)
  }
)

function handleUnauthorized(message) {
  clearAuth()
  if (!isRedirectingToLogin && router.currentRoute.value.path !== '/login') {
    isRedirectingToLogin = true
    ElMessage.error(message || '登录状态已失效，请重新登录')
    router.push('/login').finally(() => {
      isRedirectingToLogin = false
    })
  }
}

export default request

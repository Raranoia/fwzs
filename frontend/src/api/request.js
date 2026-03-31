import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getToken, removeToken } from '../utils/auth'

const service = axios.create({
  baseURL: 'http://localhost:8080/api',
  timeout: 10000,
})

export const API_BASE_URL = 'http://localhost:8080/api'
export const FILE_BASE_URL = 'http://localhost:8080'

service.interceptors.request.use(
  (config) => {
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error),
)

service.interceptors.response.use(
  (response) => {
    // 文件下载（blob）直接透传
    if (response.config?.responseType === 'blob') {
      return response.data
    }
    const res = response.data
    if (res.code !== 0) {
      ElMessage.error(res.message || '请求失败')
      if (res.code === 401) {
        removeToken()
        window.location.href = '/login'
      }
      return Promise.reject(new Error(res.message || 'Error'))
    }
    return res.data
  },
  (error) => {
    const msg = error.response?.data?.message || error.message || '网络错误'
    ElMessage.error(msg)
    return Promise.reject(error.response?.data ? new Error(msg) : error)
  },
)

export default service


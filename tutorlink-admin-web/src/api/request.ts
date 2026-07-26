/**
 * axios 请求封装：统一 baseURL、satoken 请求头、{code,message,data} 解包
 */
import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const TOKEN_KEY = 'tl_token'
const ADMIN_KEY = 'tl_admin'

export interface AdminInfo {
  id: number
  username: string
  name: string
  role: string
  roleCode: string
  perms: string[] | null
}

export function getToken(): string {
  return localStorage.getItem(TOKEN_KEY) || ''
}

export function getAdmin(): AdminInfo | null {
  const raw = localStorage.getItem(ADMIN_KEY)
  try {
    return raw ? (JSON.parse(raw) as AdminInfo) : null
  } catch {
    return null
  }
}

export function setAuth(token: string, admin: AdminInfo) {
  localStorage.setItem(TOKEN_KEY, token)
  localStorage.setItem(ADMIN_KEY, JSON.stringify(admin))
}

export function clearAuth() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(ADMIN_KEY)
}

const request = axios.create({
  baseURL: '/api/admin',
  timeout: 15000
})

request.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers['satoken'] = token
  }
  return config
})

let redirecting = false

request.interceptors.response.use(
  (res) => {
    const body = res.data
    if (body && body.code === 200) {
      return body.data
    }
    if (body && body.code === 401) {
      clearAuth()
      if (!redirecting) {
        redirecting = true
        ElMessage.error(body.message || '登录已失效，请重新登录')
        router.push('/login').finally(() => (redirecting = false))
      }
    } else if (body && body.code === 403) {
      ElMessage.error(body.message || '无权限访问该功能')
    } else {
      ElMessage.error(body?.message || '请求失败')
    }
    return Promise.reject(new Error(body?.message || '请求失败'))
  },
  (err) => {
    ElMessage.error(err.response?.data?.message || '网络异常，请确认后端服务已启动')
    return Promise.reject(err)
  }
)

/** 解包后的响应：拦截器已返回 data 本体 */
export default request as unknown as {
  get<T = any>(url: string, config?: { params?: Record<string, any> }): Promise<T>
  post<T = any>(url: string, data?: any): Promise<T>
  put<T = any>(url: string, data?: any): Promise<T>
  delete<T = any>(url: string): Promise<T>
}

/*
 * 路径: src/utils/request.ts
 * (!!) 核心修正：解决 TS(2345) 错误
 */
import axios, {
  type AxiosInstance,
  type InternalAxiosRequestConfig,
  type AxiosResponse
} from 'axios'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/store/auth'
import router from '@/router'
import type { ApiResponse } from '@/api/types'

const service: AxiosInstance = axios.create({
  baseURL: 'http://localhost:8080/api/v1',
  timeout: 10000
})

// 2. 请求拦截器 (保持不变)
service.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const authStore = useAuthStore()
    if (authStore.token) {
      config.headers.Authorization = `Bearer ${authStore.token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 3. 响应拦截器
service.interceptors.response.use(
  /**
   * (!!) 核心修正 1: 处理业务错误
   * (!!) 修正 TS(2345): 我们将 onFulfilled 处理函数断言为 'any'
   * 这样它就可以合法地返回 'ApiResponse' (即 res) 而不是 'AxiosResponse'，
   * 从而修复业务代码中的便利性问题，同时满足 TS 编译。
   */
  ((response: AxiosResponse<ApiResponse>) => {
    const res = response.data // res 是 { code: number, message: string, data: T }

    if (res.code === 200 || res.code === 201) { // (!!) 兼容 201 (例如"评论成功")
      // 成功时，返回 'res' (业务数据)
      // 这使 authStore.login 可以直接访问 response.data.token
      return res
    }

    // 业务代码失败 (e.g., code: 400, 500)
    ElMessage({
      message: res.message || '业务处理失败',
      type: 'error',
      duration: 5 * 1000
    })

    return Promise.reject(new Error(res.message || 'Error'))
  }) as any, // <--- (!!) 这里的 'as any' 是解决 TS(2345) 的关键

  /**
   * (!!) 核心修正 2: 统一处理 HTTP 错误
   */
  (error) => {
    const authStore = useAuthStore()
    let message = '发生未知错误'

    if (axios.isCancel(error)) {
        console.log('Request canceled:', error.message);
        return Promise.reject(error);
    }

    if (error.response) {
      const res: ApiResponse | null = error.response.data
      message = res?.message || error.message || '服务器错误'

      if (error.response.status === 401) {
        if (error.config.url !== '/auth/login') {
          message = '认证失败或Token已过期，请重新登录'
          authStore.logout()

          if (router.currentRoute.value.name !== 'Login') {
            router.push('/login')
          }
        }
      }

      if (error.response.status === 403) {
        message = res?.message || '权限不足，禁止访问'
      }

      if (error.response.status === 404) {
        message = res?.message || '请求的资源未找到'
      }

    } else if (error.request) {
      message = '无法连接到服务器，请检查网络或联系管理员'
    } else {
      message = error.message
    }

    ElMessage({
      message: message,
      type: 'error',
      duration: 5 * 1000
    })
    return Promise.reject(error)
  }
)

export default service

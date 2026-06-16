import axios from 'axios'
import type { AxiosError } from 'axios'

export const http = axios.create({
  baseURL: '/api',
  timeout: 10000,
})

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('task_mall_admin_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

export type ApiResponse<T> = {
  success: boolean
  code: string
  message: string
  data: T
  timestamp: string
}

// 统一拆包后端响应。业务失败、权限失败和网络失败都转成可被页面直接展示的 Error。
export const unwrap = async <T>(request: Promise<{ data: ApiResponse<T> }>) => {
  try {
    const response = await request
    if (!response.data.success) {
      throw new Error(response.data.message)
    }
    return response.data.data
  } catch (error) {
    throw new Error(resolveApiErrorMessage(error))
  }
}

// 统一提取后端 ApiResponse.message，权限失败和业务失败都能给后台操作员明确反馈。
const resolveApiErrorMessage = (error: unknown) => {
  if (error instanceof Error && !axios.isAxiosError(error)) {
    return error.message
  }

  const axiosError = error as AxiosError<ApiResponse<unknown>>
  const message = axiosError.response?.data?.message
  if (message) {
    return message
  }

  if (axiosError.response?.status === 401) {
    return '登录已失效，请重新登录'
  }
  if (axiosError.response?.status === 403) {
    return '当前账号没有后台权限'
  }
  return axiosError.message || '请求失败'
}
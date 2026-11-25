/**
 * Axios 请求封装
 * 统一处理请求拦截、响应拦截、错误提示
 */
import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '',
  timeout: 15000
})

// 请求拦截器：可在此添加token等认证信息
request.interceptors.request.use(
  config => config,
  error => Promise.reject(error)
)

// 响应拦截器：统一处理错误提示
request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  error => {
    ElMessage.error(error.message || '网络异常')
    return Promise.reject(error)
  }
)

export default request

import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

// axios 实例：自动注入 token + 统一错误处理
const request = axios.create({
  baseURL: '/',
  timeout: 15000
})

request.interceptors.request.use((config) => {
  const token = localStorage.getItem('tutorhub_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  (resp) => {
    const body = resp.data
    if (body && body.code !== 0) {
      if (body.code === 401) {
        localStorage.removeItem('tutorhub_token')
        router.push('/login')
      }
      ElMessage.error(body.msg || '请求失败')
      return Promise.reject(new Error(body.msg || '请求失败'))
    }
    return body.data
  },
  (error) => {
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export default request

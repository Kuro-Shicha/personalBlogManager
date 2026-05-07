import axios from 'axios'
import { useAuthStore } from '../stores/auth'

const http = axios.create({
  baseURL: '/api',
  timeout: 15000
})

http.interceptors.request.use((config) => {
  const auth = useAuthStore()
  if (auth.state.token) {
    config.headers['X-Auth-Token'] = auth.state.token
  }
  return config
})

http.interceptors.response.use(
  (response) => {
    const { code, msg, data } = response.data
    if (code !== 200) {
      return Promise.reject(new Error(msg || '请求失败'))
    }
    return data
  },
  (error) => Promise.reject(new Error(error.response?.data?.msg || error.message || '网络错误'))
)

export default http

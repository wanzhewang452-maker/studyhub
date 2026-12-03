import axios from 'axios'

export const TOKEN_KEY = 'studyhub_token'
const api = axios.create({ baseURL: '/api', timeout: 25000 })
let onUnauthorized = () => {}

export function setUnauthorizedHandler(handler) {
  onUnauthorized = handler
}

api.interceptors.request.use(config => {
  if (!/^\/(users|tasks|goals|records|statistics)(\/|$)/.test(config.url)) {
    throw new Error('无法识别的服务地址')
  }
  if (!config.publicRequest) {
    const token = localStorage.getItem(TOKEN_KEY)
    if (token) config.headers.set('Authorization', `Bearer ${token}`)
  }
  return config
})

function apiError(status, message, config) {
  if (status === 401 && !config?.publicRequest) {
    onUnauthorized(config?.headers?.get('Authorization'))
  }
  const displayMessage = status >= 500 ? '服务暂时不可用，请稍后重试。'
    : status === 403 ? '你没有权限执行此操作。'
    : message || (status === 401 ? '登录已失效，请重新登录。' : '请求失败，请重试。')
  return Object.assign(new Error(displayMessage), { status })
}

api.interceptors.response.use(response => {
  const result = response.data
  if (result?.code === 200) return result.data
  throw apiError(result?.code || 500, result?.message, response.config)
}, error => {
  if (!error.response) {
    return Promise.reject(new Error(error.code === 'ECONNABORTED'
      ? '请求超时，请稍后重试。' : '无法连接 StudyHub 服务，请检查网络后重试。'))
  }
  const { status, data } = error.response
  return Promise.reject(apiError(status, data?.message, error.config))
})

export function readPage(data) {
  if (!Array.isArray(data?.list) || !Number.isFinite(data?.total)) {
    throw new Error('服务器返回的分页格式有误。')
  }
  return data
}

export default api

import api from './request'

export const login = credentials => api.post('/users/login', credentials, { publicRequest: true })
export const register = account => api.post('/users/register', account, { publicRequest: true })

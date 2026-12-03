import api from './request'

export const getProfile = () => api.get('/users/me')

export function uploadAvatar(file, onUploadProgress) {
  const data = new FormData()
  data.append('file', file)
  return api.put('/users/me/avatar', data, { onUploadProgress })
}

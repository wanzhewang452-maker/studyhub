import api, { readPage } from './request'

export const getTasks = params => api.get('/tasks', { params }).then(readPage)
export const createTask = data => api.post('/tasks', data)
export const updateTask = (id, data) => api.put(`/tasks/${id}`, data)
export const deleteTask = id => api.delete(`/tasks/${id}`)

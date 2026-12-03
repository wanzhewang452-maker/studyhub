import api, { readPage } from './request'

export const getRecords = data => api.post('/records/page', data).then(readPage)
export const createRecord = data => api.post('/records', data)
export const deleteRecord = id => api.delete(`/records/${id}`)

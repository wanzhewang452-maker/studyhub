import api from './request'

export const getStatistics = () => api.get('/statistics/overview')

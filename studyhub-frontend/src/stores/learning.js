import { defineStore } from 'pinia'
import { ref, watch } from 'vue'
import { getStatistics } from '../api/statistics'
import { useUserStore } from './user'

export const useLearningStore = defineStore('learning', () => {
  const user = useUserStore()
  const statistics = ref(null)
  let pending
  let version = 0

  watch(() => user.token, () => {
    statistics.value = null
    pending = null
    version += 1
  }, { flush: 'sync' })

  function loadStatistics({ changed = false } = {}) {
    if (pending && !changed) return pending
    const current = ++version
    const request = getStatistics().then(data => {
      if (current === version) statistics.value = data
      return data
    }).finally(() => {
      if (pending === request) pending = null
    })
    pending = request
    return request
  }

  return { statistics, loadStatistics }
})

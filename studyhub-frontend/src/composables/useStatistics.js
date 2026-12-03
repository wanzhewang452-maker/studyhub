import { onMounted, ref } from 'vue'
import { storeToRefs } from 'pinia'
import { useLearningStore } from '../stores/learning'

export function useStatistics() {
  const store = useLearningStore()
  const { statistics } = storeToRefs(store)
  const loading = ref(true)
  const error = ref('')

  async function reload() {
    loading.value = true
    error.value = ''
    try { await store.loadStatistics() }
    catch (err) { error.value = err.message }
    finally { loading.value = false }
  }

  onMounted(reload)
  return { statistics, loading, error, reload }
}

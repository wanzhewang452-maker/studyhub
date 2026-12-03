import { reactive, onScopeDispose } from 'vue'

export function usePager(fetchPage) {
  let latest = 0
  const pager = reactive({ page: 1, pageSize: 10, total: 0, list: [], loading: true, error: '', load, go, resize })

  async function load(page = pager.page) {
    const request = ++latest
    pager.page = page
    pager.loading = true
    pager.error = ''
    try {
      const response = await fetchPage({ page, pageSize: pager.pageSize })
      if (request !== latest) return
      const last = Math.max(1, Math.ceil(response.total / pager.pageSize))
      if (page > last) return load(last)
      pager.list = response.list
      pager.total = response.total
    } catch (error) {
      if (request === latest) pager.error = error.message
    } finally {
      if (request === latest) pager.loading = false
    }
  }

  function go(page) {
    if (page !== pager.page) return load(page)
  }

  function resize(size) {
    if (size === pager.pageSize) return
    pager.pageSize = size
    return load(1)
  }

  onScopeDispose(() => { latest += 1 })
  return pager
}

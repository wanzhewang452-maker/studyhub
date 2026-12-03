import api, { readPage } from './request'

export const getGoals = data => api.post('/goals/page', data).then(readPage)
export const createGoal = data => api.post('/goals', data)
export const updateGoal = (id, data) => api.put(`/goals/${id}`, data)

export async function getGoalOptions() {
  const pageSize = 100
  const goals = new Map()
  let page = 1
  while (true) {
    const { list, total } = await getGoals({ page, pageSize })
    for (const goal of list) goals.set(goal.id, goal)
    if (list.length < pageSize || page * pageSize >= total) return [...goals.values()]
    page += 1
  }
}

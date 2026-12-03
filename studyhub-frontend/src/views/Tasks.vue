<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Check, List, Plus, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createTask, deleteTask, getTasks, updateTask } from '../api/task'
import { usePager } from '../composables/usePager'
import { dateTime } from '../utils/format'
import PageHeader from '../components/PageHeader.vue'
import ListPanel from '../components/ListPanel.vue'
import EditorDialog from '../components/EditorDialog.vue'

const search = ref('')
const title = ref('')
const done = ref('all')
const totalTasks = ref(null)
const actionId = ref(null)
const pager = usePager(async params => {
  const currentFilter = done.value
  const currentTitle = title.value
  const result = await getTasks({ ...params, title: currentTitle || undefined, done: currentFilter === 'all' ? undefined : currentFilter === 'done' })
  if (currentFilter === 'all' && !currentTitle) totalTasks.value = result.total
  return result
})
const open = ref(false)
const busy = ref(false)
const error = ref('')
const form = reactive({ id: null, title: '' })
const states = [{ value: 'all', label: '全部任务' }, { value: 'done', label: '已完成' }, { value: 'pending', label: '未完成' }]

function applySearch() {
  title.value = search.value.trim()
  pager.load(1)
}

function applyState(value) {
  if (value === done.value) return
  done.value = value
  pager.load(1)
}

function edit(row) {
  Object.assign(form, { id: row?.id ?? null, title: row?.title ?? '' })
  error.value = ''
  open.value = true
}

async function save() {
  if (busy.value) return
  const value = form.title.trim()
  if (!value || value.length > 200) { error.value = '请输入 1–200 个字符的任务标题。'; return }
  busy.value = true
  error.value = ''
  try {
    if (form.id) await updateTask(form.id, { title: value })
    else await createTask({ title: value })
    if (!form.id && totalTasks.value != null) totalTasks.value += 1
    ElMessage.success(form.id ? '任务已更新' : '任务已创建')
    open.value = false
    await pager.load(form.id ? pager.page : 1)
  } catch (err) { error.value = err.message }
  finally { busy.value = false }
}

async function toggle(row) {
  if (actionId.value !== null) return
  actionId.value = row.id
  try {
    await updateTask(row.id, { done: !row.done })
    ElMessage.success(row.done ? '已标记为未完成' : '已完成任务')
    await pager.load()
  } catch (err) { if (err.status !== 401) ElMessage.error(err.message) }
  finally { actionId.value = null }
}

async function remove(row) {
  if (actionId.value !== null) return
  actionId.value = row.id
  try {
    await ElMessageBox.confirm(`确定删除任务「${row.title}」吗？`, '删除任务', { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' })
    await deleteTask(row.id)
    if (totalTasks.value != null) totalTasks.value = Math.max(0, totalTasks.value - 1)
    ElMessage.success('任务已删除')
    await pager.load()
  } catch (err) { if (err instanceof Error && err.status !== 401) ElMessage.error(err.message) }
  finally { actionId.value = null }
}

onMounted(() => pager.load())
</script>

<template>
  <div class="page-stack">
    <PageHeader title="任务管理" description="安排学习待办，逐项完成计划。"><el-button type="primary" :icon="Plus" @click="edit()">新建任务</el-button></PageHeader>
    <div class="surface workload"><span class="feature-icon teal"><List aria-hidden="true" /></span><div><span>任务总数</span><strong>{{ totalTasks ?? '—' }}</strong></div></div>
    <ListPanel title="任务列表" :pager="pager" :empty-title="title || done !== 'all' ? '没有匹配的任务' : '还没有任务'" :empty-description="title || done !== 'all' ? '可以更换关键词或状态。' : '新建第一项学习任务。'">
      <template #filters><div class="filter-bar">
        <div class="segments" aria-label="任务状态"><button v-for="state in states" :key="state.value" type="button" :aria-pressed="done === state.value" @click="applyState(state.value)">{{ state.label }}</button></div>
        <form class="search-form" @submit.prevent="applySearch"><el-input v-model="search" :prefix-icon="Search" aria-label="搜索任务" placeholder="搜索任务标题" clearable @clear="applySearch" /><el-button native-type="submit">搜索</el-button></form>
      </div></template>
      <template #default="{ rows }">
        <ul class="data-list"><li v-for="row in rows" :key="row.id" class="data-row task-row">
          <div class="row-identity"><button type="button" class="task-check" :class="{ checked: row.done }" :aria-pressed="row.done" :disabled="actionId !== null" :aria-label="`${row.done ? '标记未完成' : '完成任务'}：${row.title}`" @click="toggle(row)"><Check v-if="row.done" /></button><span><strong>{{ row.title }}</strong><small>创建于 {{ dateTime(row.createdAt) }}</small></span></div>
          <span class="status-chip" :class="{ complete: row.done }">{{ row.done ? '已完成' : '未完成' }}</span>
          <div class="row-actions"><el-button link type="primary" :disabled="actionId !== null" @click="edit(row)">编辑</el-button><el-button link type="danger" :disabled="actionId !== null" @click="remove(row)">删除</el-button></div>
        </li></ul>
      </template>
    </ListPanel>
    <EditorDialog v-model="open" :title="form.id ? '编辑任务' : '新建任务'" :error="error" :busy="busy" :submit-label="form.id ? '保存' : '创建任务'" @submit="save">
      <label for="task-title">任务标题</label><el-input id="task-title" v-model="form.title" :maxlength="200" :disabled="busy" show-word-limit placeholder="例如：完成 Java 集合练习" />
    </EditorDialog>
  </div>
</template>

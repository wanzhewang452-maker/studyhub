<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Document, Plus, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getGoalOptions } from '../api/goal'
import { createRecord, deleteRecord, getRecords } from '../api/record'
import { usePager } from '../composables/usePager'
import { useLearningStore } from '../stores/learning'
import { dateTime, minutes, positiveInt } from '../utils/format'
import PageHeader from '../components/PageHeader.vue'
import ListPanel from '../components/ListPanel.vue'
import EditorDialog from '../components/EditorDialog.vue'

const route = useRoute()
const router = useRouter()
const learning = useLearningStore()
const search = ref('')
const filters = reactive({ title: '', goalId: undefined })
const goals = ref([])
const goalsLoading = ref(false)
const goalsError = ref('')
const goalById = computed(() => new Map(goals.value.map(goal => [goal.id, goal])))
const pager = usePager(params => getRecords({ ...params, title: filters.title || undefined, goalId: filters.goalId ?? undefined }))
const open = ref(false)
const busy = ref(false)
const actionId = ref(null)
const error = ref('')
const form = reactive({ goalId: undefined, title: '', durationMinutes: undefined })

async function loadGoals() {
  if (goalsLoading.value) return
  goalsLoading.value = true
  goalsError.value = ''
  try { goals.value = await getGoalOptions() }
  catch (err) { goalsError.value = err.message }
  finally { goalsLoading.value = false }
}

function applySearch() {
  filters.title = search.value.trim()
  pager.load(1)
}

function openCreate() {
  Object.assign(form, { goalId: goalById.value.has(filters.goalId) ? filters.goalId : undefined, title: '', durationMinutes: undefined })
  error.value = ''
  open.value = true
}

async function refreshAfterChange(page) {
  await Promise.all([pager.load(page), loadGoals(), learning.loadStatistics({ changed: true }).catch(() => {})])
}

async function save() {
  if (busy.value) return
  const payload = { ...form, title: form.title.trim() }
  if (!goalById.value.has(payload.goalId)) error.value = '请选择自己的学习目标。'
  else if (!payload.title || payload.title.length > 200) error.value = '请输入 1–200 个字符的学习内容。'
  else if (!positiveInt(payload.durationMinutes)) error.value = '学习时长必须为正整数。'
  else error.value = ''
  if (error.value) return
  busy.value = true
  try {
    await createRecord(payload)
    open.value = false
    ElMessage.success('学习记录已添加')
    await refreshAfterChange(1)
  } catch (err) { error.value = err.message }
  finally { busy.value = false }
}

async function remove(row) {
  if (actionId.value !== null) return
  actionId.value = row.id
  try {
    await ElMessageBox.confirm(`确定删除学习记录「${row.title}」吗？对应目标将扣减本次学习时长。`, '删除学习记录', { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' })
    await deleteRecord(row.id)
    ElMessage.success('学习记录已删除')
    await refreshAfterChange(pager.page)
  } catch (err) { if (err instanceof Error && err.status !== 401) ElMessage.error(err.message) }
  finally { actionId.value = null }
}

onMounted(() => {
  pager.load()
  loadGoals()
  if (route.query.create === '1') {
    openCreate()
    const { create, ...query } = route.query
    router.replace({ name: 'records', query })
  }
})
</script>

<template>
  <div class="page-stack">
    <PageHeader title="学习记录" description="记录学习内容和时长，对应目标的进度会同步更新。"><el-button type="primary" :icon="Plus" :disabled="busy" @click="openCreate">新建记录</el-button></PageHeader>
    <div v-if="goalsError" class="inline-feedback"><el-alert :title="goalsError" type="warning" :closable="false" /><el-button @click="loadGoals">重新加载目标</el-button></div>
    <ListPanel title="记录列表" :pager="pager" :empty-title="filters.title || filters.goalId ? '没有匹配的记录' : '还没有学习记录'" :empty-description="filters.title || filters.goalId ? '可以更换关键词或学习目标。' : '记录一次学习，累积你的学习时长。'">
      <template #filters><div class="filter-bar">
        <el-select v-model="filters.goalId" class="goal-filter" :loading="goalsLoading" placeholder="全部学习目标" aria-label="按目标筛选" clearable filterable @change="pager.load(1)"><el-option v-for="goal in goals" :key="goal.id" :label="goal.title" :value="goal.id" /></el-select>
        <form class="search-form" @submit.prevent="applySearch"><el-input v-model="search" :prefix-icon="Search" aria-label="搜索学习记录" placeholder="搜索学习内容" clearable @clear="applySearch" /><el-button native-type="submit">搜索</el-button></form>
      </div></template>
      <template #default="{ rows }">
        <ul class="data-list"><li v-for="row in rows" :key="row.id" class="data-row record-row">
          <div class="row-identity"><span class="feature-icon blue"><Document aria-hidden="true" /></span><span><strong>{{ row.title }}</strong><small>{{ goalById.get(row.goalId)?.title || `目标 #${row.goalId}` }}</small></span></div>
          <span class="status-chip complete">{{ minutes(row.durationMinutes) }}</span><time :datetime="row.createdAt">{{ dateTime(row.createdAt) }}</time>
          <div class="row-actions"><el-button link type="danger" :disabled="actionId !== null" @click="remove(row)">删除</el-button></div>
        </li></ul>
      </template>
    </ListPanel>
    <EditorDialog v-model="open" title="新建学习记录" :error="error" :busy="busy" :disable-submit="goalsLoading || !goals.length" submit-label="添加记录" @submit="save">
      <label for="record-goal">学习目标</label><el-select id="record-goal" v-model="form.goalId" :loading="goalsLoading" :disabled="busy" placeholder="选择一个学习目标" filterable>
        <el-option v-for="goal in goals" :key="goal.id" :label="goal.title" :value="goal.id" />
      </el-select>
      <p v-if="!goalsLoading && !goals.length && !goalsError" class="field-note">还没有目标。<RouterLink :to="{ name: 'goals' }">去创建目标</RouterLink></p>
      <label for="record-title">学习内容</label><el-input id="record-title" v-model="form.title" maxlength="200" show-word-limit :disabled="busy" placeholder="例如：学习事务传播机制" />
      <label for="record-minutes">学习时长（分钟）</label><el-input-number id="record-minutes" v-model="form.durationMinutes" :min="1" :max="2147483647" :controls="false" :disabled="busy" placeholder="请输入分钟数" />
    </EditorDialog>
  </div>
</template>

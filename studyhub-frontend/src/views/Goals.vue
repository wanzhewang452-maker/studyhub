<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Aim, Plus, Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { createGoal, getGoals, updateGoal } from '../api/goal'
import { usePager } from '../composables/usePager'
import { dateTime, minutes, percent, percentBar, positiveInt } from '../utils/format'
import PageHeader from '../components/PageHeader.vue'
import ListPanel from '../components/ListPanel.vue'
import EditorDialog from '../components/EditorDialog.vue'

const search = ref('')
const title = ref('')
const pager = usePager(params => getGoals({ ...params, title: title.value || undefined }))
const open = ref(false)
const busy = ref(false)
const error = ref('')
const form = reactive({ id: null, title: '', targetMinutes: undefined, completedMinutes: 0, originalTarget: null })
const progress = row => row.targetMinutes > 0 ? row.completedMinutes / row.targetMinutes * 100 : 0

function applySearch() {
  title.value = search.value.trim()
  pager.load(1)
}

function edit(row) {
  Object.assign(form, {
    id: row?.id ?? null, title: row?.title ?? '', targetMinutes: row?.targetMinutes,
    completedMinutes: row?.completedMinutes ?? 0, originalTarget: row?.targetMinutes ?? null,
  })
  error.value = ''
  open.value = true
}

async function save() {
  if (busy.value) return
  const payload = { title: form.title.trim(), targetMinutes: form.targetMinutes }
  if (!payload.title || payload.title.length > 200) error.value = '请输入 1–200 个字符的目标标题。'
  else if (!positiveInt(payload.targetMinutes)) error.value = '计划时长必须为正整数。'
  else if (payload.targetMinutes !== form.originalTarget && payload.targetMinutes < form.completedMinutes) error.value = '计划时长不能小于已完成时长。'
  else error.value = ''
  if (error.value) return
  busy.value = true
  try {
    if (form.id) await updateGoal(form.id, payload)
    else await createGoal(payload)
    ElMessage.success(form.id ? '目标已更新' : '目标已创建')
    open.value = false
    await pager.load(form.id ? pager.page : 1)
  } catch (err) { error.value = err.message }
  finally { busy.value = false }
}

onMounted(() => pager.load())
</script>

<template>
  <div class="page-stack">
    <PageHeader title="学习目标" description="设定阶段目标，跟踪投入的每一分钟。"><el-button type="primary" :icon="Plus" @click="edit()">新建目标</el-button></PageHeader>
    <ListPanel title="目标列表" :pager="pager" :empty-title="title ? '没有匹配的目标' : '还没有学习目标'" :empty-description="title ? '可以更换关键词。' : '先设定一个学习目标，再为它记录时长。'">
      <template #filters><form class="search-form" @submit.prevent="applySearch"><el-input v-model="search" :prefix-icon="Search" aria-label="搜索目标" placeholder="搜索目标标题" clearable @clear="applySearch" /><el-button native-type="submit">搜索</el-button></form></template>
      <template #default="{ rows }">
        <div class="goal-grid"><article v-for="row in rows" :key="row.id" class="goal-card">
          <div class="goal-card-heading"><span class="feature-icon purple"><Aim aria-hidden="true" /></span><div><h3>{{ row.title }}</h3><small>目标 #{{ row.id }}</small></div><el-button link type="primary" @click="edit(row)">编辑</el-button></div>
          <div class="goal-progress"><span>{{ minutes(row.completedMinutes) }} / {{ minutes(row.targetMinutes) }}</span><strong>{{ percent(progress(row)) }}%</strong></div>
          <el-progress :percentage="percentBar(progress(row))" :stroke-width="8" :show-text="false" />
          <div class="goal-dates"><span>创建 {{ dateTime(row.createdAt) }}</span><span>更新 {{ dateTime(row.updatedAt) }}</span></div>
        </article></div>
      </template>
    </ListPanel>
    <EditorDialog v-model="open" :title="form.id ? '编辑目标' : '新建目标'" :error="error" :busy="busy" :submit-label="form.id ? '保存' : '创建目标'" @submit="save">
      <label for="goal-title">目标标题</label><el-input id="goal-title" v-model="form.title" :maxlength="200" :disabled="busy" show-word-limit placeholder="例如：复习 Spring Boot" />
      <label for="goal-minutes">计划学习时长（分钟）</label><el-input-number id="goal-minutes" v-model="form.targetMinutes" :min="1" :max="2147483647" :step="1" :controls="false" :disabled="busy" placeholder="请输入分钟数" />
    </EditorDialog>
  </div>
</template>

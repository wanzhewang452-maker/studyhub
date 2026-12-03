<script setup>
import { onMounted, ref } from 'vue'
import { Aim, Document, List, Clock, Plus, Reading } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { useStatistics } from '../composables/useStatistics'
import { getRecords } from '../api/record'
import StatCards from '../components/StatCards.vue'
import ProgressPanel from '../components/ProgressPanel.vue'
import EmptyState from '../components/EmptyState.vue'
import { dateTime, minutes } from '../utils/format'

const user = useUserStore()
const { statistics, loading, error, reload } = useStatistics()
const recent = ref([])
const recentLoading = ref(true)
const recentError = ref('')
const links = [
  { name: 'tasks', label: '任务管理', detail: '安排待办，完成学习计划', icon: List, color: 'teal' },
  { name: 'goals', label: '学习目标', detail: '制定目标，跟踪学习进度', icon: Aim, color: 'purple' },
  { name: 'records', label: '学习记录', detail: '记录内容与学习时长', icon: Document, color: 'blue' },
]

async function loadRecent() {
  recentLoading.value = true
  recentError.value = ''
  try { recent.value = (await getRecords({ page: 1, pageSize: 4 })).list }
  catch (err) { recentError.value = err.message }
  finally { recentLoading.value = false }
}
onMounted(loadRecent)
</script>

<template>
  <div class="page-stack overview">
    <section class="welcome">
      <div class="welcome-content"><span class="welcome-label"><Reading aria-hidden="true" /> 我的学习工作台</span>
        <h1>你好<span v-if="user.profile?.username">，{{ user.profile.username }}</span></h1>
        <p>安排学习任务，跟踪目标，让每一分钟积累成进步。</p>
        <RouterLink class="welcome-action" :to="{ name: 'records', query: { create: '1' } }"><Plus aria-hidden="true" /> 记录学习</RouterLink>
      </div>
      <div class="welcome-art" aria-hidden="true"><span class="orbit orbit-one"></span><span class="orbit orbit-two"></span><span class="orbit orbit-three"></span><span class="hero-art-core"><Reading /></span><span class="art-satellite sat-top"><Aim /></span><span class="art-satellite sat-bottom"><Clock /></span></div>
    </section>
    <section class="summary-section">
      <div class="section-title"><h2>学习概况</h2><RouterLink :to="{ name: 'statistics' }">查看统计</RouterLink></div>
      <div v-if="error" class="inline-feedback"><el-alert :title="error" type="error" :closable="false" /><el-button @click="reload">重试</el-button></div>
      <StatCards :stats="statistics" :loading="loading" />
    </section>
    <div class="dashboard-split">
      <ProgressPanel :stats="statistics" />
      <section class="surface module-panel shortcuts"><div class="section-title"><h2>快捷入口</h2></div>
        <RouterLink v-for="link in links" :key="link.name" :to="{ name: link.name }">
          <span class="feature-icon" :class="link.color"><component :is="link.icon" aria-hidden="true" /></span><span><strong>{{ link.label }}</strong><small>{{ link.detail }}</small></span>
        </RouterLink>
      </section>
    </div>
    <section class="surface module-panel recent-panel">
      <div class="section-title"><h2>最近学习记录</h2><RouterLink :to="{ name: 'records' }">查看全部</RouterLink></div>
      <div v-if="recentError" class="inline-feedback"><el-alert :title="recentError" type="error" :closable="false" /><el-button @click="loadRecent">重试</el-button></div>
      <el-skeleton v-else-if="recentLoading" :rows="2" animated />
      <EmptyState v-else-if="!recent.length" title="还没有学习记录" description="从一次学习开始，记下投入的时间。" />
      <ul v-else class="recent-list"><li v-for="record in recent" :key="record.id"><span><strong>{{ record.title }}</strong><small>{{ dateTime(record.createdAt) }}</small></span><b>{{ minutes(record.durationMinutes) }}</b></li></ul>
    </section>
  </div>
</template>

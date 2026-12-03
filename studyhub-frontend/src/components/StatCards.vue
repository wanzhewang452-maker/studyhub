<script setup>
import { computed } from 'vue'
import { Aim, Clock, Document, TrendCharts } from '@element-plus/icons-vue'
import { integer, minutes, percent } from '../utils/format'
const props = defineProps({ stats: Object, loading: Boolean })
const cards = computed(() => [
  { label: '累计学习时长', value: minutes(props.stats?.totalStudyMinutes), icon: Clock, color: 'teal' },
  { label: '学习记录', value: integer(props.stats?.totalRecordCount), unit: '条', icon: Document, color: 'blue' },
  { label: '学习目标', value: integer(props.stats?.totalGoalCount), unit: '个', icon: Aim, color: 'purple' },
  { label: '总体完成率', value: props.stats ? `${percent(props.stats.overallProgress)}%` : '—', icon: TrendCharts, color: 'orange' },
])
</script>

<template>
  <div class="stat-grid" :aria-busy="loading">
    <section v-for="card in cards" :key="card.label" class="surface stat-card">
      <span class="feature-icon" :class="card.color"><component :is="card.icon" aria-hidden="true" /></span>
      <h3>{{ card.label }}</h3><el-skeleton v-if="loading && !stats" :rows="0" animated />
      <div v-else class="stat-value">{{ card.value }} <small v-if="stats">{{ card.unit }}</small></div>
    </section>
  </div>
</template>

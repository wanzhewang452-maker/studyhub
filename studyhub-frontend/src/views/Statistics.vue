<script setup>
import { computed } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { useStatistics } from '../composables/useStatistics'
import { integer, minutes, percentBar } from '../utils/format'
import PageHeader from '../components/PageHeader.vue'
import StatCards from '../components/StatCards.vue'
import ProgressPanel from '../components/ProgressPanel.vue'

const { statistics, loading, error, reload } = useStatistics()
const scale = computed(() => Math.max(1, statistics.value?.totalTargetMinutes ?? 0, statistics.value?.totalCompletedMinutes ?? 0))
</script>

<template>
  <div class="page-stack">
    <PageHeader title="学习统计" description="对照计划与实际学习时长，回顾学习投入。"><el-button :icon="Refresh" :loading="loading" @click="reload">刷新统计</el-button></PageHeader>
    <el-alert v-if="error" :title="error" type="error" :closable="false" />
    <StatCards :stats="statistics" :loading="loading" />
    <div class="dashboard-split statistics-split">
      <ProgressPanel :stats="statistics" />
      <section class="surface module-panel compare-panel">
        <div class="section-title"><h2>学习时长对比</h2></div>
        <div class="comparison"><p>目标计划时长 <strong>{{ minutes(statistics?.totalTargetMinutes) }}</strong></p><el-progress :percentage="percentBar(100 * (statistics?.totalTargetMinutes ?? 0) / scale)" :stroke-width="12" :show-text="false" color="#7b8eb6" />
          <p>目标已完成时长 <strong>{{ minutes(statistics?.totalCompletedMinutes) }}</strong></p><el-progress :percentage="percentBar(100 * (statistics?.totalCompletedMinutes ?? 0) / scale)" :stroke-width="12" :show-text="false" />
        </div>
      </section>
    </div>
    <section class="surface module-panel"><div class="section-title"><h2>统计明细</h2></div><dl class="detail-grid">
      <div><dt>学习记录累计时长</dt><dd>{{ minutes(statistics?.totalStudyMinutes) }}</dd></div>
      <div><dt>已达成目标</dt><dd>{{ integer(statistics?.completedGoalCount) }}</dd></div>
      <div><dt>学习记录数量</dt><dd>{{ integer(statistics?.totalRecordCount) }}</dd></div>
    </dl></section>
  </div>
</template>

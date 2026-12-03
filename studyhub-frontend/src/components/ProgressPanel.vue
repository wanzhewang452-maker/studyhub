<script setup>
import { computed } from 'vue'
import { Aim } from '@element-plus/icons-vue'
import { integer, minutes, percent, percentBar } from '../utils/format'
const props = defineProps({ stats: Object })
const rate = computed(() => percentBar(props.stats?.overallProgress))
</script>

<template>
  <section class="surface module-panel progress-panel">
    <div class="section-title"><h2>目标进度</h2><span class="feature-icon teal"><Aim aria-hidden="true" /></span></div>
    <div class="progress-body">
      <div class="progress-ring" :style="{ '--rate': `${rate}%` }"><div><strong>{{ stats ? `${percent(stats.overallProgress)}%` : '—' }}</strong><span>总体完成率</span></div></div>
      <dl class="progress-facts">
        <div><dt>计划时长</dt><dd>{{ minutes(stats?.totalTargetMinutes) }}</dd></div>
        <div><dt>已完成时长</dt><dd>{{ minutes(stats?.totalCompletedMinutes) }}</dd></div>
        <div><dt>已达成目标</dt><dd>{{ integer(stats?.completedGoalCount) }} / {{ integer(stats?.totalGoalCount) }}</dd></div>
      </dl>
    </div>
  </section>
</template>

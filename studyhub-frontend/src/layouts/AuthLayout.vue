<script setup>
import { Aim, Reading, List, TrendCharts } from '@element-plus/icons-vue'
import AppLogo from '../components/AppLogo.vue'
</script>

<template>
  <main class="auth-shell">
    <div class="auth-art">
      <AppLogo />
      <div class="auth-story"><h1>让学习有计划，<br />也有迹可循。</h1><p>在一个工作台里安排任务、跟踪目标，并回顾每一次投入。</p></div>
      <div class="auth-visual" aria-hidden="true">
        <span class="orbit orbit-one"></span><span class="orbit orbit-two"></span><span class="orbit orbit-three"></span>
        <span class="auth-art-core"><Reading /></span><span class="art-satellite sat-top"><Aim /></span><span class="art-satellite sat-bottom"><List /></span><span class="art-satellite sat-right"><TrendCharts /></span>
      </div>
    </div>
    <div class="auth-form-side"><div class="auth-form-card"><slot /></div></div>
  </main>
</template>

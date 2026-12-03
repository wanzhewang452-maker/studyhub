<script setup>
import { DataAnalysis, Grid, Aim, Document, List, User, SwitchButton } from '@element-plus/icons-vue'
import AppLogo from './AppLogo.vue'
defineEmits(['navigate', 'logout'])
const links = [
  { name: 'overview', label: '学习概览', icon: Grid },
  { name: 'tasks', label: '任务管理', icon: List },
  { name: 'goals', label: '学习目标', icon: Aim },
  { name: 'records', label: '学习记录', icon: Document },
  { name: 'statistics', label: '学习统计', icon: DataAnalysis },
]
</script>

<template>
  <aside class="sidebar" id="app-navigation" aria-label="主导航">
    <RouterLink class="sidebar-brand" :to="{ name: 'overview' }" @click="$emit('navigate')"><AppLogo /></RouterLink>
    <nav class="nav-links">
      <span class="nav-label">工作台</span>
      <RouterLink v-for="link in links" :key="link.name" :to="{ name: link.name }" @click="$emit('navigate')">
        <component :is="link.icon" aria-hidden="true" /> {{ link.label }}
      </RouterLink>
      <span class="nav-label account-label">账户</span>
      <RouterLink :to="{ name: 'profile' }" @click="$emit('navigate')"><User aria-hidden="true" /> 个人中心</RouterLink>
    </nav>
    <button class="sign-out" type="button" @click="$emit('logout')"><SwitchButton aria-hidden="true" />退出登录</button>
  </aside>
</template>

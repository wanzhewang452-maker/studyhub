<script setup>
import { Fold, Expand, ArrowDown } from '@element-plus/icons-vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import UserAvatar from './UserAvatar.vue'

defineProps({ menuOpen: Boolean })
defineEmits(['toggle'])
const route = useRoute()
const user = useUserStore()
</script>

<template>
  <header class="topbar">
    <div class="breadcrumb">
      <button type="button" class="menu-toggle" :aria-expanded="menuOpen" aria-controls="app-navigation" :aria-label="menuOpen ? '关闭导航' : '打开导航'" @click="$emit('toggle')"><component :is="menuOpen ? Fold : Expand" /></button>
      <span>工作台</span><i>/</i><strong>{{ route.meta.title }}</strong>
    </div>
    <RouterLink class="top-user" :to="{ name: 'profile' }" aria-label="打开个人中心">
      <UserAvatar /><span class="top-user-name">{{ user.profile?.username || '个人中心' }}</span><ArrowDown class="user-chevron" aria-hidden="true" />
    </RouterLink>
  </header>
</template>

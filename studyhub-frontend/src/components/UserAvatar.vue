<script setup>
import { computed, ref } from 'vue'
import { useUserStore } from '../stores/user'

const user = useUserStore()
const failedUrl = ref('')
const avatarUrl = computed(() => user.profile?.avatarUrl || '')
const initial = computed(() => Array.from(user.profile?.username || 'U')[0].toUpperCase())

function handleError(event) {
  failedUrl.value = event.currentTarget.getAttribute('src')
  user.repairAvatar(failedUrl.value)
}
</script>

<template>
  <span class="user-avatar" aria-label="用户头像" role="img">
    <img v-if="avatarUrl && avatarUrl !== failedUrl" :key="avatarUrl" :src="avatarUrl" referrerpolicy="no-referrer" alt="" @error="handleError" />
    <span v-else>{{ initial }}</span>
  </span>
</template>

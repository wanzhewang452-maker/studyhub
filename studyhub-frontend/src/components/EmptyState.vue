<script setup>
import { FolderOpened } from '@element-plus/icons-vue'
defineProps({ title: String, description: String })
</script>

<template>
  <div class="empty-state"><span class="feature-icon teal"><FolderOpened aria-hidden="true" /></span>
    <strong>{{ title }}</strong><p v-if="description">{{ description }}</p><slot />
  </div>
</template>

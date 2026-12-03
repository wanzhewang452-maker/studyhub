<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AppSidebar from '../components/AppSidebar.vue'
import AppHeader from '../components/AppHeader.vue'
import { useUserStore } from '../stores/user'

const menuOpen = ref(false)
const user = useUserStore()
const router = useRouter()
const route = useRoute()

onMounted(() => { user.loadProfile().catch(() => {}) })
watch(() => route.path, () => { menuOpen.value = false })

function logout() {
  user.signOut()
  router.replace({ name: 'login' })
}
</script>

<template>
  <div class="workspace" :class="{ 'menu-open': menuOpen }" @keydown.esc="menuOpen = false">
    <button v-if="menuOpen" type="button" class="nav-backdrop" aria-label="关闭侧边栏" @click="menuOpen = false"></button>
    <AppSidebar @navigate="menuOpen = false" @logout="logout" />
    <div class="workspace-body">
      <AppHeader :menu-open="menuOpen" @toggle="menuOpen = !menuOpen" />
      <main class="main-content" id="main-content">
        <RouterView v-slot="{ Component }"><Transition name="page" mode="out-in"><component :is="Component" /></Transition></RouterView>
      </main>
    </div>
  </div>
</template>

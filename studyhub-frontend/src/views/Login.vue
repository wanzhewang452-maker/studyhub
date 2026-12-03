<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Lock, User } from '@element-plus/icons-vue'
import AuthLayout from '../layouts/AuthLayout.vue'
import { useUserStore } from '../stores/user'

const user = useUserStore()
const router = useRouter()
const route = useRoute()
const form = reactive({ username: typeof route.query.username === 'string' ? route.query.username : '', password: '' })
const error = ref('')
const busy = ref(false)

async function submit() {
  if (busy.value) return
  error.value = ''
  if (!form.username.trim() || !form.password.trim()) {
    error.value = '请输入用户名和密码。'
    return
  }
  busy.value = true
  try {
    await user.signIn({ username: form.username.trim(), password: form.password })
    await router.replace({ name: 'overview' })
  } catch (err) { error.value = err.message }
  finally { busy.value = false }
}
</script>

<template>
  <AuthLayout>
    <div class="auth-heading"><span class="auth-caption">学习工作台</span><h2>欢迎回来</h2><p>登录 StudyHub，继续你的学习计划。</p></div>
    <el-alert v-if="route.query.registered === '1'" title="注册成功，请登录。" type="success" :closable="false" />
    <form class="auth-form" @submit.prevent="submit">
      <label for="login-user">用户名</label>
      <el-input id="login-user" v-model="form.username" placeholder="请输入用户名" :prefix-icon="User" autocomplete="username" />
      <label for="login-pass">密码</label>
      <el-input id="login-pass" v-model="form.password" type="password" placeholder="请输入密码" :prefix-icon="Lock" autocomplete="current-password" show-password />
      <el-alert v-if="error" :title="error" role="alert" type="error" :closable="false" />
      <el-button type="primary" native-type="submit" :loading="busy">登录</el-button>
    </form>
    <p class="auth-switch">还没有账户？ <RouterLink :to="{ name: 'register' }">注册账户</RouterLink></p>
  </AuthLayout>
</template>

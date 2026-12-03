<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import AuthLayout from '../layouts/AuthLayout.vue'
import { register } from '../api/auth'

const router = useRouter()
const form = reactive({ username: '', password: '', age: undefined })
const error = ref('')
const busy = ref(false)

async function submit() {
  if (busy.value) return
  const username = form.username.trim()
  const { password, age } = form
  if (!username || username.length > 255) error.value = '请输入不超过 255 个字符的用户名。'
  else if (!password.trim() || password.length < 8 || password.length > 20 || new TextEncoder().encode(password).length > 72) error.value = '密码须为 8–20 个字符，且不超过 72 字节。'
  else if (age != null && (!Number.isInteger(age) || age < 1 || age > 150)) error.value = '年龄须为 1–150 的整数。'
  else error.value = ''
  if (error.value) return
  busy.value = true
  try {
    await register({ username, password, age })
    await router.replace({ name: 'login', query: { registered: '1', username } })
  } catch (err) { error.value = err.message }
  finally { busy.value = false }
}
</script>

<template>
  <AuthLayout>
    <div class="auth-heading"><span class="auth-caption">学习工作台</span><h2>创建账户</h2><p>开始管理你的学习计划与进度。</p></div>
    <form class="auth-form" @submit.prevent="submit">
      <label for="register-user">用户名</label>
      <el-input id="register-user" v-model="form.username" maxlength="255" placeholder="请输入用户名" autocomplete="username" />
      <label for="register-pass">密码</label>
      <el-input id="register-pass" v-model="form.password" type="password" placeholder="8–20 个字符" autocomplete="new-password" show-password />
      <label for="register-age">年龄 <small>可选</small></label>
      <el-input-number id="register-age" v-model="form.age" :min="1" :max="150" :step="1" :precision="0" :controls="false" placeholder="请输入年龄" />
      <el-alert v-if="error" :title="error" role="alert" type="error" :closable="false" />
      <el-button type="primary" native-type="submit" :loading="busy">注册</el-button>
    </form>
    <p class="auth-switch">已有账户？ <RouterLink :to="{ name: 'login' }">返回登录</RouterLink></p>
  </AuthLayout>
</template>

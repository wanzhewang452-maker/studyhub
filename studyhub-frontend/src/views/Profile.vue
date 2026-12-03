<script setup>
import { ref } from 'vue'
import { Picture, Upload } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import { uploadAvatar } from '../api/user'
import PageHeader from '../components/PageHeader.vue'
import UserAvatar from '../components/UserAvatar.vue'

const user = useUserStore()
const filePicker = ref(null)
const uploading = ref(false)
const progress = ref(0)
const error = ref('')
const profileLoading = ref(false)

async function retryProfile() {
  profileLoading.value = true
  try { await user.loadProfile(); error.value = '' }
  catch { /* The store exposes the error to the template. */ }
  finally { profileLoading.value = false }
}

async function selectFile(event) {
  const file = event.target.files?.[0]
  event.target.value = ''
  if (!file || uploading.value) return
  if (!file.size) { error.value = '请选择一个非空图片。'; return }
  if (file.size > 5 * 1024 * 1024) { error.value = '图片大小不能超过 5 MB。'; return }
  if (file.type && !['image/jpeg', 'image/png'].includes(file.type)) { error.value = '仅支持 JPG 或 PNG 图片。'; return }
  if (!file.type && !/\.(jpe?g|png)$/i.test(file.name)) { error.value = '仅支持 JPG 或 PNG 图片。'; return }
  error.value = ''
  uploading.value = true
  progress.value = 0
  try {
    await uploadAvatar(file, ({ progress: ratio }) => { if (ratio != null) progress.value = Math.round(ratio * 100) })
    ElMessage.success('头像已上传')
    try { await user.loadProfile({ afterUpload: true }) }
    catch { error.value = '头像已上传，点击重新加载以获取最新头像。' }
  } catch (err) { error.value = err.message }
  finally { uploading.value = false }
}
</script>

<template>
  <div class="page-stack">
    <PageHeader title="个人中心" description="查看账户资料，管理你的头像。" />
    <div v-if="user.profileError" class="inline-feedback"><el-alert :title="user.profileError" type="error" :closable="false" /><el-button :loading="profileLoading" @click="retryProfile">重新加载</el-button></div>
    <div v-if="!user.profile && !user.profileError" class="surface module-panel"><el-skeleton :rows="4" animated /><span class="sr-only" role="status">正在加载资料</span></div>
    <div v-if="user.profile" class="profile-grid">
      <section class="surface module-panel profile-avatar"><div class="section-title"><h2>账户头像</h2><span class="feature-icon teal"><Picture aria-hidden="true" /></span></div>
        <div class="profile-avatar-body"><UserAvatar /><strong>{{ user.profile.username }}</strong><span class="status-chip complete">已登录</span></div>
        <input ref="filePicker" type="file" accept="image/jpeg,image/png,.jpg,.jpeg,.png" aria-label="选择头像文件" hidden @change="selectFile" />
        <el-button type="primary" :icon="Upload" :loading="uploading" @click="filePicker.click()">{{ uploading ? '正在上传' : '更换头像' }}</el-button>
        <p class="field-note">支持 JPG、PNG，最大 5 MB。</p>
        <el-progress v-if="uploading" :percentage="progress" />
        <el-alert v-if="error" :title="error" type="error" :closable="false" />
      </section>
      <section class="surface module-panel"><div class="section-title"><h2>账户资料</h2></div><dl class="profile-details">
        <div><dt>用户名</dt><dd>{{ user.profile.username }}</dd></div><div><dt>用户 ID</dt><dd>{{ user.profile.id }}</dd></div><div><dt>年龄</dt><dd>{{ user.profile.age ?? '未填写' }}</dd></div><div><dt>登录状态</dt><dd>已登录</dd></div>
      </dl></section>
    </div>
  </div>
</template>

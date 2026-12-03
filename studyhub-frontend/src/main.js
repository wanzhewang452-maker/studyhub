import { createApp } from 'vue'
import { createPinia } from 'pinia'
import { ElButton, ElInput, ElSelect, ElOption, ElInputNumber, ElDialog, ElPagination, ElAlert, ElSkeleton, ElProgress, ElConfigProvider, ElNotification } from 'element-plus'
import 'element-plus/theme-chalk/base.css'
import 'element-plus/theme-chalk/el-button.css'
import 'element-plus/theme-chalk/el-input.css'
import 'element-plus/theme-chalk/el-input-number.css'
import 'element-plus/theme-chalk/el-select.css'
import 'element-plus/theme-chalk/el-dialog.css'
import 'element-plus/theme-chalk/el-pagination.css'
import 'element-plus/theme-chalk/el-alert.css'
import 'element-plus/theme-chalk/el-skeleton.css'
import 'element-plus/theme-chalk/el-skeleton-item.css'
import 'element-plus/theme-chalk/el-progress.css'
import 'element-plus/theme-chalk/el-message-box.css'
import 'element-plus/theme-chalk/el-message.css'
import 'element-plus/theme-chalk/el-notification.css'
import 'element-plus/theme-chalk/el-overlay.css'
import 'element-plus/theme-chalk/el-icon.css'
import 'element-plus/theme-chalk/el-popper.css'
import 'element-plus/theme-chalk/el-scrollbar.css'
import 'element-plus/theme-chalk/el-tooltip.css'
import './assets/style.css'
import App from './App.vue'
import { router } from './router'
import { useUserStore } from './stores/user'
import { setUnauthorizedHandler } from './api/request'

const app = createApp(App)
const pinia = createPinia()
app.use(pinia)

for (const component of [ElButton, ElInput, ElSelect, ElOption, ElInputNumber, ElDialog,
  ElPagination, ElAlert, ElSkeleton, ElProgress, ElConfigProvider]) app.use(component)

setUnauthorizedHandler(authorization => {
  const user = useUserStore(pinia)
  if (!user.token || authorization !== `Bearer ${user.token}`) return
  user.signOut()
  ElNotification.warning({ title: '登录已失效', message: '请重新登录后继续。', duration: 3500 })
  router.replace({ name: 'login' })
})

app.use(router).mount('#app')

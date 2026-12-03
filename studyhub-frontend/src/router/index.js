import { createRouter, createWebHistory } from 'vue-router'
import MainLayout from '../layouts/MainLayout.vue'
import { useUserStore } from '../stores/user'

export const router = createRouter({
  history: createWebHistory(),
  scrollBehavior: () => ({ top: 0 }),
  routes: [
    { path: '/login', name: 'login', component: () => import('../views/Login.vue'), meta: { guest: true, title: '登录' } },
    { path: '/register', name: 'register', component: () => import('../views/Register.vue'), meta: { guest: true, title: '注册' } },
    { path: '/', component: MainLayout, children: [
      { path: '', redirect: { name: 'overview' } },
      { path: 'overview', name: 'overview', component: () => import('../views/Overview.vue'), meta: { title: '学习概览' } },
      { path: 'tasks', name: 'tasks', component: () => import('../views/Tasks.vue'), meta: { title: '任务管理' } },
      { path: 'goals', name: 'goals', component: () => import('../views/Goals.vue'), meta: { title: '学习目标' } },
      { path: 'records', name: 'records', component: () => import('../views/Records.vue'), meta: { title: '学习记录' } },
      { path: 'statistics', name: 'statistics', component: () => import('../views/Statistics.vue'), meta: { title: '学习统计' } },
      { path: 'profile', name: 'profile', component: () => import('../views/Profile.vue'), meta: { title: '个人中心' } },
    ] },
    { path: '/:pathMatch(.*)*', redirect: { name: 'overview' } },
  ],
})

router.beforeEach(to => {
  const user = useUserStore()
  if (!to.meta.guest && !user.token) return { name: 'login' }
  if (to.meta.guest && user.token) return { name: 'overview' }
})

router.afterEach(to => { document.title = `${to.meta.title || '学习工作台'} · StudyHub` })

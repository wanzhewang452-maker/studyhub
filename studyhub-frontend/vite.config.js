import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), 'STUDYHUB_')
  const proxy = {
    '^/api/(users|tasks|goals|records|statistics)(/|\\?|$)': {
      target: env.STUDYHUB_BACKEND_URL || 'http://localhost:8080',
      changeOrigin: true,
      rewrite: path => path.replace(/^\/api/, ''),
    },
  }
  return { plugins: [vue()], server: { proxy }, preview: { proxy } }
})

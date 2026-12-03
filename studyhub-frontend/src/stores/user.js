import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login } from '../api/auth'
import { getProfile } from '../api/user'
import { TOKEN_KEY } from '../api/request'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem(TOKEN_KEY) || '')
  const profile = ref(null)
  const profileError = ref('')
  let profileRequest
  let lastAvatarRepair = 0

  async function signIn(credentials) {
    const value = await login(credentials)
    if (typeof value !== 'string' || !value) throw new Error('服务器未返回有效的登录凭证。')
    signOut()
    localStorage.setItem(TOKEN_KEY, value)
    token.value = value
  }

  function signOut() {
    localStorage.removeItem(TOKEN_KEY)
    token.value = ''
    profile.value = null
    profileError.value = ''
    profileRequest = null
    lastAvatarRepair = 0
  }

  async function loadProfile({ afterUpload = false } = {}) {
    if (!token.value) return
    if (afterUpload && profileRequest) await profileRequest.catch(() => {})
    if (!token.value) return
    if (profileRequest) return profileRequest
    if (afterUpload) lastAvatarRepair = 0
    const session = token.value
    const request = getProfile().then(data => {
      if (token.value === session) {
        profile.value = data
        profileError.value = ''
      }
      return data
    }).catch(error => {
      if (token.value === session) profileError.value = error.message
      throw error
    }).finally(() => {
      if (profileRequest === request) profileRequest = null
    })
    profileRequest = request
    return request
  }

  function repairAvatar(failedUrl) {
    if (!failedUrl || failedUrl !== profile.value?.avatarUrl || Date.now() - lastAvatarRepair < 60_000) return
    lastAvatarRepair = Date.now()
    loadProfile().catch(() => {})
  }

  return { token, profile, profileError, signIn, signOut, loadProfile, repairAvatar }
})

import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { api } from '../api'

/**
 * 认证状态管理
 * 职责：用户 token 持久化、登录/注册/登出、认证状态感知
 */
export const useAuthStore = defineStore('auth', () => {
  // ---- state ----
  const token = ref(localStorage.getItem('eikb_token') || '')
  const user = ref(JSON.parse(localStorage.getItem('eikb_user') || 'null'))
  const loading = ref(false)

  // ---- getters ----
  const isAuthenticated = computed(() => !!token.value)
  const username = computed(() => user.value?.username || '')

  // ---- mutations ----
  function persist(tokenVal, userVal) {
    token.value = tokenVal
    user.value = userVal
    localStorage.setItem('eikb_token', tokenVal)
    localStorage.setItem('eikb_user', JSON.stringify(userVal))
  }

  function clear() {
    token.value = ''
    user.value = null
    localStorage.removeItem('eikb_token')
    localStorage.removeItem('eikb_user')
  }

  // ---- actions ----
  async function authenticate(path, form) {
    loading.value = true
    try {
      const { data } = await api.post(path, form)
      persist(data.token, { id: data.userId, username: data.username })
      return data
    } finally {
      loading.value = false
    }
  }

  async function login(form) {
    return authenticate('/auth/login', form)
  }

  async function register(form) {
    return authenticate('/auth/register', form)
  }

  function logout() {
    clear()
  }

  // 监听全局 401 事件
  window.addEventListener('eikb-auth-expired', () => {
    clear()
  })

  return {
    token,
    user,
    loading,
    isAuthenticated,
    username,
    login,
    register,
    logout
  }
})
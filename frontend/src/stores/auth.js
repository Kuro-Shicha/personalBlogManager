import { computed, reactive } from 'vue'

const state = reactive({
  token: localStorage.getItem('blog-token') || '',
  user: JSON.parse(localStorage.getItem('blog-user') || 'null')
})

function setSession(payload) {
  state.token = payload.token
  state.user = payload.user
  localStorage.setItem('blog-token', payload.token)
  localStorage.setItem('blog-user', JSON.stringify(payload.user))
}

function clearSession() {
  state.token = ''
  state.user = null
  localStorage.removeItem('blog-token')
  localStorage.removeItem('blog-user')
}

export function useAuthStore() {
  return {
    state,
    isLogin: computed(() => Boolean(state.token)),
    setSession,
    clearSession
  }
}

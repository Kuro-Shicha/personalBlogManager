<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { api } from './api/blog'
import { useAuthStore } from './stores/auth'

const router = useRouter()
const auth = useAuthStore()

const nickname = computed(() => auth.state.user?.nickname || auth.state.user?.username || '未登录')
const roleLabel = computed(() => auth.state.user?.role === 'ADMIN' ? '管理员' : '博主')
const dashboardLabel = computed(() => auth.state.user?.role === 'ADMIN' ? '管理后台' : '我的博客')

async function logout() {
  try {
    await api.logout()
  } catch (error) {
    console.warn(error.message)
  } finally {
    auth.clearSession()
    router.push('/')
  }
}
</script>

<template>
  <div>
    <header class="topbar">
      <div class="shell topbar-inner">
        <router-link class="brand" to="/">Ikun<span>Blog</span></router-link>
        <nav class="nav">
          <router-link class="nav-link" to="/">首页</router-link>
          <router-link v-if="auth.isLogin.value" class="nav-link" to="/dashboard">{{ dashboardLabel }}</router-link>
          <router-link v-if="!auth.isLogin.value" class="nav-link" to="/auth">登录 / 注册</router-link>
          <router-link v-else class="nav-link" to="/profile">{{ nickname }} · {{ roleLabel }}</router-link>
          <button v-if="auth.isLogin.value" class="btn btn-secondary" @click="logout">退出登录</button>
        </nav>
      </div>
    </header>

    <main class="shell">
      <router-view />
    </main>

    <div class="shell footer-note">
      再近一点靠近一点
    </div>
  </div>
</template>

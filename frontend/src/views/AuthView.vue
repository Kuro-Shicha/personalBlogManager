<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '../api/blog'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()
const activeTab = ref('login')
const loading = ref(false)
const message = ref('')

const loginForm = reactive({
  username: '',
  password: ''
})

const registerForm = reactive({
  username: '',
  password: '',
  nickname: ''
})

async function submitLogin() {
  loading.value = true
  message.value = ''
  try {
    const data = await api.login(loginForm)
    auth.setSession(data)
    router.push('/dashboard')
  } catch (error) {
    message.value = error.message
  } finally {
    loading.value = false
  }
}

async function submitRegister() {
  loading.value = true
  message.value = ''
  try {
    await api.register(registerForm)
    activeTab.value = 'login'
    loginForm.username = registerForm.username
    loginForm.password = registerForm.password
    message.value = '注册成功!请直接登录。'
  } catch (error) {
    message.value = error.message
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="hero">
    <section class="panel">
      <h1 class="hero-title">Ikun<span>Blog</span></h1>
      <p class="hero-desc">
        哇真的是你呀！
      </p>
    </section>

    <section class="panel">
      <div class="actions" style="margin-bottom: 16px">
        <button class="btn" :class="activeTab === 'login' ? 'btn-primary' : 'btn-secondary'" @click="activeTab = 'login'">登录</button>
        <button class="btn" :class="activeTab === 'register' ? 'btn-primary' : 'btn-secondary'" @click="activeTab = 'register'">注册博主</button>
      </div>

      <form v-if="activeTab === 'login'" class="form-grid" @submit.prevent="submitLogin">
        <div class="field">
          <label>用户名</label>
          <input v-model="loginForm.username" class="input" placeholder="请输入用户名" />
        </div>
        <div class="field">
          <label>密码</label>
          <input v-model="loginForm.password" type="password" class="input" placeholder="请输入密码" />
        </div>
        <button class="btn btn-primary" :disabled="loading">立即登录</button>
      </form>

      <form v-else class="form-grid" @submit.prevent="submitRegister">
        <div class="field">
          <label>用户名</label>
          <input v-model="registerForm.username" class="input" placeholder="用户名需为2-12位字母、数字或下划线" />
        </div>
        <div class="field">
          <label>昵称</label>
          <input v-model="registerForm.nickname" class="input" placeholder="你的博客昵称" />
        </div>
        <div class="field">
          <label>密码</label>
          <input v-model="registerForm.password" type="password" class="input" placeholder="密码需为8-15位，且只包含字母、数字、#$%" />
        </div>
        <button class="btn btn-primary" :disabled="loading">创建博主账号</button>
      </form>

      <p v-if="message" class="muted" style="margin-top: 14px">{{ message }}</p>
    </section>
  </div>
</template>

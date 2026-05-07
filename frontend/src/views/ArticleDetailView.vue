<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { api } from '../api/blog'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const auth = useAuthStore()
const article = ref(null)
const loading = ref(false)
const errorText = ref('')
const commentForm = reactive({
  content: ''
})

const canDeleteComment = computed(() => (commentUserId) => {
  if (!auth.isLogin.value) {
    return false
  }
  return auth.state.user?.role === 'ADMIN' || auth.state.user?.id === commentUserId
})

async function fetchDetail() {
  loading.value = true
  errorText.value = ''
  try {
    article.value = await api.getArticleDetail(route.params.id)
  } catch (error) {
    errorText.value = error.message
  } finally {
    loading.value = false
  }
}

async function submitComment() {
  try {
    await api.createComment({
      articleId: Number(route.params.id),
      content: commentForm.content
    })
    commentForm.content = ''
    fetchDetail()
  } catch (error) {
    errorText.value = error.message
  }
}

async function removeComment(id) {
  try {
    await api.deleteComment(id)
    fetchDetail()
  } catch (error) {
    errorText.value = error.message
  }
}

watch(() => route.params.id, fetchDetail)
onMounted(fetchDetail)
</script>

<template>
  <div class="dashboard">
    <section v-if="loading" class="panel empty">文章加载中...</section>
    <section v-else-if="errorText" class="panel empty">{{ errorText }}</section>
    <template v-else-if="article">
      <section class="panel">
        <p class="meta">
          <span>{{ article.authorName }}</span>
          <span>{{ article.categoryName }}</span>
          <span>{{ article.views }} 次阅读</span>
        </p>
        <h1 class="hero-title" style="font-size: clamp(30px, 4vw, 48px)">{{ article.title }}</h1>
        <p class="hero-desc">{{ article.summary }}</p>
        <div class="chips" style="margin-top: 16px">
          <span v-for="tag in article.tags" :key="tag" class="chip">{{ tag }}</span>
        </div>
      </section>

      <section class="panel article-body">
        <img v-if="article.cover" :src="article.cover" alt="cover" style="margin-bottom: 18px" />
        <div v-html="article.content"></div>
      </section>

      <section class="panel">
        <h2 class="section-title">发表评论</h2>
        <div class="form-grid">
          <div v-if="!auth.isLogin.value" class="field">
            <label>请先 <router-link class="nav-link" to="/auth">登录</router-link> 后再评论</label>
          </div>
          <div v-else class="field">
            <label>评论内容</label>
            <textarea v-model="commentForm.content" class="textarea" placeholder="写下你对这篇文章的看法"></textarea>
          </div>
          <div v-if="auth.isLogin.value" class="actions">
            <button class="btn btn-primary" @click="submitComment">提交评论</button>
          </div>
        </div>
      </section>

      <section class="panel">
        <h2 class="section-title">评论区</h2>
        <div v-if="!article.comments?.length" class="empty">还没有评论，来留下第一条吧。</div>
        <div v-for="item in article.comments" :key="item.id" class="comment-box" style="margin-bottom: 14px">
          <div class="meta">
            <span>{{ item.username }}</span>
            <span>{{ item.createTime }}</span>
          </div>
          <p style="margin: 0 0 12px">{{ item.content }}</p>
          <button
            v-if="canDeleteComment(item.userId)"
            class="btn btn-danger"
            @click="removeComment(item.id)"
          >
            删除评论
          </button>
        </div>
      </section>
    </template>
  </div>
</template>

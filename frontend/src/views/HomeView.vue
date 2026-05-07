<script setup>
import { onMounted, reactive, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { api } from '../api/blog'

const loading = ref(false)
const articles = ref([])
const hotArticles = ref([])
const categories = ref([])
const tags = ref([])
const filters = reactive({
  keyword: '',
  categoryId: '',
  tagId: ''
})

async function fetchHomeData() {
  loading.value = true
  try {
    const [articleList, hotList, categoryList, tagList] = await Promise.all([
      api.getPublicArticles({
        keyword: filters.keyword || undefined,
        categoryId: filters.categoryId || undefined,
        tagId: filters.tagId || undefined
      }),
      api.getHotArticles(),
      api.getPublicCategories(),
      api.getPublicTags()
    ])
    articles.value = articleList
    hotArticles.value = hotList
    categories.value = categoryList
    tags.value = tagList
  } finally {
    loading.value = false
  }
}

function resetFilters() {
  filters.keyword = ''
  filters.categoryId = ''
  filters.tagId = ''
  fetchHomeData()
}

onMounted(fetchHomeData)
</script>

<template>
  <div >
    <section class="hero">
      <div class="panel">
        <h1 class="hero-title">爱困<span>博客</span></h1>
        <p class="hero-desc" style="color: darkred ">
          Only Serve for <span>真爱粉</span>
        </p>
      </div>

      <div class="panel">
        <h3 class="section-title">文章筛选</h3>
        <div class="form-grid">
          <div class="field">
            <label>关键词</label>
            <input v-model="filters.keyword" class="input" placeholder="输入标题关键词搜索" />
          </div>
          <div class="field">
            <label>分类</label>
            <select v-model="filters.categoryId" class="select">
              <option value="">全部分类</option>
              <option v-for="item in categories" :key="item.id" :value="item.id">{{ item.name }}</option>
            </select>
          </div>
          <div class="field">
            <label>标签</label>
            <select v-model="filters.tagId" class="select">
              <option value="">全部标签</option>
              <option v-for="item in tags" :key="item.id" :value="item.id">{{ item.name }}</option>
            </select>
          </div>
          <div class="actions">
            <button class="btn btn-primary" @click="fetchHomeData">筛选文章</button>
            <button class="btn btn-secondary" @click="resetFilters">重置</button>
          </div>
        </div>
      </div>
    </section>

    <section class="grid-two">
      <div class="list">
        <h2 class="section-title">最新文章</h2>
        <div v-if="loading" class="empty">正在加载文章...</div>
        <article v-for="item in articles" :key="item.id" class="card">
          <p class="meta">
            <span>{{ item.authorName }}</span>
            <span>{{ item.categoryName }}</span>
            <span>{{ item.views }} 阅读</span>
          </p>
          <h3 class="card-title">{{ item.title }}</h3>
          <p class="muted">{{ item.summary }}</p>
          <div class="chips" style="margin: 14px 0 18px">
            <span v-for="tag in item.tags" :key="tag" class="chip">{{ tag }}</span>
          </div>
          <RouterLink class="btn btn-primary" :to="`/article/${item.id}`">阅读全文</RouterLink>
        </article>
        <div v-if="!loading && !articles.length" class="empty">暂无符合条件的文章</div>
      </div>

      <aside class="list">
        <div class="side-card panel">
          <h3 class="section-title">热门文章</h3>
          <div v-if="!hotArticles.length" class="empty">暂无热门文章</div>
          <div v-for="item in hotArticles" :key="item.id" class="comment-box" style="margin-bottom: 12px">
            <RouterLink :to="`/article/${item.id}`"><strong>{{ item.title }}</strong></RouterLink>
            <p class="muted" style="margin: 8px 0 0">{{ item.views }} 阅读</p>
          </div>
        </div>
        <div class="side-card panel">
          <h3 class="section-title">分类统计</h3>
          <div v-for="item in categories" :key="item.id" class="comment-box" style="margin-bottom: 12px">
            <strong>{{ item.name }}</strong>
            <p class="muted" style="margin: 8px 0 0">{{ item.articleCount }} 篇文章</p>
          </div>
        </div>
      </aside>
    </section>
  </div>
</template>

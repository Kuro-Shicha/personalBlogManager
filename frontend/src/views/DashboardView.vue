<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { api } from '../api/blog'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const loading = ref(false)
const summary = ref({})
const message = ref('')
const categoryForm = reactive({ name: '', editingId: null })
const tagForm = reactive({ name: '', editingId: null })
const articleForm = reactive({
  editingId: null,
  title: '',
  summary: '',
  cover: '',
  categoryId: '',
  tagIds: [],
  status: 'DRAFT',
  content: ''
})
const profile = reactive({
  nickname: '',
  avatar: '',
  intro: ''
})
const categories = ref([])
const tags = ref([])
const articles = ref([])
const me = ref(null)
const notice = ref('')

const isAdmin = computed(() => me.value?.role === 'ADMIN')
const dashboardTitle = computed(() => isAdmin.value ? '管理员后台' : '博主工作台')
const articleListTitle = computed(() => isAdmin.value ? '全站文章' : '我的文章')

async function bootstrap() {
  loading.value = true
  try {
    const [userInfo, dashboard, categoryList, tagList, myArticles] = await Promise.all([
      api.getMe(),
      api.getSummary(),
      api.getCategories(),
      api.getTags(),
      api.getMyArticles()
    ])
    me.value = userInfo
    summary.value = dashboard
    categories.value = categoryList
    tags.value = tagList
    articles.value = myArticles
    profile.nickname = userInfo.nickname || ''
    profile.avatar = userInfo.avatar || ''
    profile.intro = userInfo.intro || ''
    auth.setSession({
      token: auth.state.token,
      user: userInfo
    })
  } finally {
    loading.value = false
  }
}



async function submitCategory() {
  if (categoryForm.editingId) {
    await api.updateCategory(categoryForm.editingId, { name: categoryForm.name })
  } else {
    await api.createCategory({ name: categoryForm.name })
  }
  categoryForm.name = ''
  categoryForm.editingId = null
  notice.value = '分类保存成功'
  bootstrap()
}

async function submitTag() {
  if (tagForm.editingId) {
    await api.updateTag(tagForm.editingId, { name: tagForm.name })
  } else {
    await api.createTag({ name: tagForm.name })
  }
  tagForm.name = ''
  tagForm.editingId = null
  notice.value = '标签保存成功'
  bootstrap()
}

async function submitArticle() {
  const payload = {
    title: articleForm.title,
    summary: articleForm.summary,
    cover: articleForm.cover,
    categoryId: Number(articleForm.categoryId),
    tagIds: articleForm.tagIds.map(Number),
    status: articleForm.status,
    content: articleForm.content
  }
  try{
    if (articleForm.editingId) {
      await api.updateArticle(articleForm.editingId, payload)
    } else {
      await api.saveArticle(payload)
    }
    resetArticle()
    notice.value = '文章保存成功'
    bootstrap()
  }
  catch (error){message.value = error.message}


}

function editArticle(item) {
  articleForm.editingId = item.id
  articleForm.title = item.title
  articleForm.summary = item.summary
  articleForm.cover = item.cover || ''
  articleForm.categoryId = categories.value.find(category => category.name === item.categoryName)?.id || ''
  articleForm.status = item.status
  api.getArticleDetail(item.id).then((detail) => {
    articleForm.content = detail.content
    articleForm.tagIds = detail.tagIds || []
  })
}

async function removeArticle(id) {
  await api.deleteArticle(id)
  notice.value = '文章已删除'
  bootstrap()
}

async function removeCategory(id) {
  await api.deleteCategory(id)
  notice.value = '分类已删除'
  bootstrap()
}

async function removeTag(id) {
  await api.deleteTag(id)
  notice.value = '标签已删除'
  bootstrap()
}

async function uploadCover(event) {
  const file = event.target.files?.[0]
  if (!file) {
    return
  }
  const data = await api.uploadFile(file)
  articleForm.cover = data.url
  notice.value = '封面上传成功'
}

function resetArticle() {
  articleForm.editingId = null
  articleForm.title = ''
  articleForm.summary = ''
  articleForm.cover = ''
  articleForm.categoryId = ''
  articleForm.tagIds = []
  articleForm.status = 'DRAFT'
  articleForm.content = ''
}

function canEditArticle(item) {
  return item.userId === me.value?.id
}

function articleOwnerLabel(item) {
  return item.userId === me.value?.id ? '我' : item.authorName
}

onMounted(bootstrap)
</script>

<template>
  <div class="dashboard">
    <section class="panel">
      <p class="muted">欢迎回来，{{ me?.nickname || '博主' }} {{ isAdmin ? '（管理员）' : '（博主）' }}</p>
      <h1 class="hero-title" style="font-size: clamp(28px, 4vw, 46px)">{{ dashboardTitle }}</h1>

      <p v-if="notice" class="muted">{{ notice }}</p>
      <div class="stats" style="margin-top: 18px">
        <div class="stat-box">
          <div class="stat-label">{{ isAdmin ? '文章总数' : '我的文章' }}</div>
          <div class="stat-value">{{ summary.articleCount || 0 }}</div>
        </div>
        <div class="stat-box">
          <div class="stat-label">已发布</div>
          <div class="stat-value">{{ summary.publishedCount || 0 }}</div>
        </div>
        <div class="stat-box">
          <div class="stat-label">草稿</div>
          <div class="stat-value">{{ summary.draftCount || 0 }}</div>
        </div>
        <div class="stat-box">
          <div class="stat-label">分类</div>
          <div class="stat-value">{{ summary.categoryCount || 0 }}</div>
        </div>
        <div class="stat-box">
          <div class="stat-label">标签</div>
          <div class="stat-value">{{ summary.tagCount || 0 }}</div>
        </div>
        <div class="stat-box">
          <div class="stat-label">{{ isAdmin ? '评论总数' : '我的评论' }}</div>
          <div class="stat-value">{{ summary.commentCount || 0 }}</div>
        </div>
      </div>
    </section>

    <div v-if="loading" class="panel empty">后台数据加载中...</div>

    <template v-else>


      <section class="dashboard-grid">
        <div class="panel" v-if="isAdmin">
          <h2 class="section-title">分类管理</h2>
          <div v-if="isAdmin" class="form-grid">
            <div class="field">
              <label>分类名称</label>
              <input v-model="categoryForm.name" class="input" />
            </div>
            <button class="btn btn-primary" @click="submitCategory">{{ categoryForm.editingId ? '更新分类' : '新增分类' }}</button>
          </div>
          <div class="list" style="margin-top: 18px">
            <div v-for="item in categories" :key="item.id" class="comment-box">
              <strong>{{ item.name }}</strong>
              <p class="muted">{{ item.articleCount }} 篇文章</p>
              <div v-if="isAdmin" class="actions">
                <button class="btn btn-secondary" @click="categoryForm.name = item.name; categoryForm.editingId = item.id">编辑</button>
                <button class="btn btn-danger" @click="removeCategory(item.id)">删除</button>
              </div>
            </div>
          </div>
        </div>

        <div class="panel" v-if="isAdmin">
          <h2 class="section-title">标签管理</h2>
          <p class="muted" style="margin-bottom: 14px">
          </p>
          <div v-if="isAdmin" class="form-grid">
            <div class="field">
              <label>标签名称</label>
              <input v-model="tagForm.name" class="input" />
            </div>
            <button class="btn btn-primary" @click="submitTag">{{ tagForm.editingId ? '更新标签' : '新增标签' }}</button>
          </div>
          <div class="list" style="margin-top: 18px">
            <div v-for="item in tags" :key="item.id" class="comment-box">
              <strong>{{ item.name }}</strong>
              <p class="muted">{{ item.articleCount }} 篇文章使用</p>
              <div v-if="isAdmin" class="actions">
                <button class="btn btn-secondary" @click="tagForm.name = item.name; tagForm.editingId = item.id">编辑</button>
                <button class="btn btn-danger" @click="removeTag(item.id)">删除</button>
              </div>
            </div>
          </div>
        </div>
      </section>

      <section class="panel">
        <h2 class="section-title">文章编辑器</h2>
        <p v-if="message" class="muted" style="margin-top: 14px">{{ message }}</p>
        <div class="form-grid">
          <div class="form-grid two">
            <div class="field">
              <label>文章标题</label>
              <input v-model="articleForm.title" class="input" />
            </div>
            <div class="field">
              <label>文章摘要</label>
              <input v-model="articleForm.summary" class="input" />
            </div>
          </div>
          <div class="form-grid two">
            <div class="field">
              <label>文章分类</label>
              <select v-model="articleForm.categoryId" class="select">
                <option value="">请选择分类</option>
                <option v-for="item in categories" :key="item.id" :value="item.id">{{ item.name }}</option>
              </select>
            </div>
            <div class="field">
              <label>发布状态</label>
              <select v-model="articleForm.status" class="select">
                <option value="DRAFT">保存草稿</option>
                <option value="PUBLISHED">立即发布</option>
              </select>
            </div>
          </div>
<!--          <div class="field">-->
<!--            <label>封面地址</label>-->
<!--            <input v-model="articleForm.cover" class="input" placeholder="可直接填写 URL 或上传图片" />-->
<!--            <input type="file" @change="uploadCover" />-->
<!--          </div>-->
          <div class="field">
            <label>标签选择</label>
            <div class="chips">
              <label v-for="item in tags" :key="item.id" class="chip" style="cursor: pointer">
                <input v-model="articleForm.tagIds" type="checkbox" :value="item.id" style="margin-right: 6px" />
                {{ item.name }}
              </label>
            </div>
          </div>
          <div class="field">
            <label>正文</label>
            <textarea v-model="articleForm.content" class="textarea editor"  placeholder="从这里开始吧！！" ></textarea>
          </div>
          <div class="actions">
            <button class="btn btn-primary" @click="submitArticle">{{ articleForm.editingId ? '更新文章' : '创建文章' }}</button>
            <button class="btn btn-secondary" @click="resetArticle">重置编辑器</button>
          </div>
        </div>
      </section>

      <section class="panel">
        <h2 class="section-title">{{ articleListTitle }}</h2>
        <div v-if="!articles.length" class="empty">当前还没有可展示的文章</div>
        <div v-for="item in articles" :key="item.id" class="comment-box" style="margin-bottom: 14px">
          <div class="meta">
            <span>{{ item.categoryName }}</span>
            <span>{{ item.status === 'PUBLISHED' ? '已发布' : '草稿' }}</span>
            <span>{{ item.views }} 阅读</span>
            <span v-if="isAdmin">作者：{{ articleOwnerLabel(item) }}</span>
          </div>
          <strong>{{ item.title }}</strong>
          <p class="muted">{{ item.summary }}</p>
          <div class="chips" style="margin: 12px 0">
            <span v-for="tag in item.tags" :key="tag" class="chip">{{ tag }}</span>
          </div>
          <div class="actions">
            <button v-if="canEditArticle(item)" class="btn btn-secondary" @click="editArticle(item)">编辑</button>
            <button class="btn btn-danger" @click="removeArticle(item.id)">删除</button>
          </div>
        </div>
      </section>
    </template>
  </div>
</template>

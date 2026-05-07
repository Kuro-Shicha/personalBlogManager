import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import AuthView from '../views/AuthView.vue'
import ArticleDetailView from '../views/ArticleDetailView.vue'
import DashboardView from '../views/DashboardView.vue'
import { useAuthStore } from '../stores/auth'
import ProfileView from "../views/ProfileView.vue";

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'home', component: HomeView },
    { path: '/auth', name: 'auth', component: AuthView },
    { path: '/article/:id', name: 'article-detail', component: ArticleDetailView, props: true },
    { path: '/dashboard', name: 'dashboard', component: DashboardView },
    { path: '/profile', name: 'profile', component: ProfileView }
  ]
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.name === 'dashboard' && !auth.isLogin.value) {
    return { name: 'auth' }
  }
  return true
})

export default router

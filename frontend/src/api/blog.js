import http from './http'

export const api = {
  register: (payload) => http.post('/users/register', payload),
  login: (payload) => http.post('/users/login', payload),
  logout: () => http.post('/users/logout'),
  getMe: () => http.get('/users/me'),
  updateProfile: (payload) => http.put('/users/profile', payload),
  updatePassword: (payload) => http.put('/users/password', payload),
  getSummary: () => http.get('/dashboard/summary'),
  getPublicArticles: (params) => http.get('/articles/public', { params }),
  getHotArticles: () => http.get('/articles/hot'),
  getMyArticles: () => http.get('/articles/mine'),
  getArticleDetail: (id) => http.get(`/articles/${id}`),
  saveArticle: (payload) => http.post('/articles', payload),
  updateArticle: (id, payload) => http.put(`/articles/${id}`, payload),
  deleteArticle: (id) => http.delete(`/articles/${id}`),
  getCategories: () => http.get('/categories'),
  getPublicCategories: () => http.get('/categories/public'),
  createCategory: (payload) => http.post('/categories', payload),
  updateCategory: (id, payload) => http.put(`/categories/${id}`, payload),
  deleteCategory: (id) => http.delete(`/categories/${id}`),
  getTags: () => http.get('/tags'),
  getPublicTags: () => http.get('/tags/public'),
  createTag: (payload) => http.post('/tags', payload),
  updateTag: (id, payload) => http.put(`/tags/${id}`, payload),
  deleteTag: (id) => http.delete(`/tags/${id}`),
  getComments: (articleId) => http.get('/comments', { params: { articleId } }),
  createComment: (payload) => http.post('/comments', payload),
  deleteComment: (id) => http.delete(`/comments/${id}`),
  uploadFile(file) {
    const formData = new FormData()
    formData.append('file', file)
    return http.post('/files/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}

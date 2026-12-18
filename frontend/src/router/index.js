import { createRouter, createWebHistory } from 'vue-router'

// 路由表
// / 为家长端首页（需登录，家长只读），/admin 下为管理后台（需管理员）
const routes = [
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue'), meta: { public: true } },
  { path: '/', name: 'ParentSite', component: () => import('../views/ParentSite.vue') },
  // 兼容旧地址
  { path: '/p', redirect: '/' },
  {
    path: '/admin',
    component: () => import('../layout/MainLayout.vue'),
    redirect: '/admin/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue') },
      { path: 'students', name: 'Students', component: () => import('../views/Students.vue') },
      { path: 'teachers', name: 'Teachers', component: () => import('../views/Teachers.vue') },
      { path: 'schedule', name: 'Schedule', component: () => import('../views/Schedule.vue') },
      { path: 'records', name: 'Records', component: () => import('../views/Records.vue') },
      { path: 'finance', name: 'Finance', component: () => import('../views/Finance.vue') },
      { path: 'settings', name: 'Settings', component: () => import('../views/Settings.vue') },
      { path: 'parents', name: 'Parents', component: () => import('../views/Parents.vue') }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 登录守卫
router.beforeEach((to) => {
  const token = localStorage.getItem('tutorhub_token')
  const role = localStorage.getItem('tutorhub_role') || ''
  // 未登录访问任何页面 → 登录/注册页
  if (!to.meta.public && !token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  // 已登录访问登录页 → 按角色分流
  if (to.path === '/login' && token) {
    return { path: role === 'ADMIN' ? '/admin/dashboard' : '/' }
  }
  // 家长访问管理后台 → 拦回首页
  if (to.path.startsWith('/admin') && token && role !== 'ADMIN') {
    return { path: '/' }
  }
  return true
})

export default router

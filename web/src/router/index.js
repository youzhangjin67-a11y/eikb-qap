import { createRouter, createWebHistory } from 'vue-router'

/**
 * 路由映射表
 *
 * | 路径           | 视图组件        | 权限   | 说明              |
 * |---------------|----------------|--------|-------------------|
 * | /login        | LoginView      | 公开   | 登录/注册页        |
 * | /workspace    | WorkspaceView  | 需登录 | 主工作台三栏布局    |
 * | /             | (重定向)        | -      | 按认证状态分流      |
 * | /:pathMatch   | NotFoundView   | 公开   | 404 兜底          |
 */
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/LoginView.vue'),
    meta: { requiresAuth: false, title: '登录 - 企业智能知识库问答平台' }
  },
  {
    path: '/workspace',
    name: 'Workspace',
    component: () => import('../views/WorkspaceView.vue'),
    meta: { requiresAuth: true, title: '工作台 - 企业智能知识库问答平台' }
  },
  {
    path: '/',
    redirect: '/workspace'
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('../views/NotFoundView.vue'),
    meta: { requiresAuth: false, title: '404 - 页面未找到' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

/**
 * 全局前置守卫：权限验证与重定向
 */
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title || '企业智能知识库问答平台'

  const token = localStorage.getItem('eikb_token')

  if (to.meta.requiresAuth && !token) {
    // 未登录访问需认证页面 → 跳转登录
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else if (to.name === 'Login' && token) {
    // 已登录访问登录页 → 跳转工作台
    next({ name: 'Workspace' })
  } else {
    next()
  }
})

/**
 * 全局后置守卫：页面访问日志（开发调试用）
 */
router.afterEach((to) => {
  if (import.meta.env.DEV) {
    console.log(`[Router] Navigated to ${to.name}: ${to.fullPath}`)
  }
})

export default router
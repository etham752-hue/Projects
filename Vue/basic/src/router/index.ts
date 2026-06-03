import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import Layout from '@/layout/Layout.vue'

// 页面组件（懒加载）
const HomePage = () => import('@/pages/HomePage.vue')
const SearchPage = () => import('@/pages/SearchPage.vue')
const PublishPage = () => import('@/pages/PublishPage.vue')
const PersonPage = () => import('@/pages/PersonPage.vue')
const PostDetail = () => import('@/pages/PostDetail.vue')
const LoginPage = () => import('@/pages/LoginPage.vue')
const RegisterPage = () => import('@/pages/RegisterPage.vue')

const routes: RouteRecordRaw[] = [
  // ===== 不需要导航栏的页面（登录/注册） =====
  {
    path: '/login',
    name: 'login',
    component: LoginPage,
    meta: { noAuth: true }
  },
  {
    path: '/register',
    name: 'register',
    component: RegisterPage,
    meta: { noAuth: true }
  },

  // ===== 主布局（带侧边栏） =====
  {
    path: '/',
    component: Layout,
    children: [
      {
        path: '',
        name: 'home',
        component: HomePage
      },
      {
        path: 'search',
        name: 'search',
        component: SearchPage
      },
      {
        path: 'publish',
        name: 'publish',
        component: PublishPage
      },
      {
        path: 'person',
        name: 'person',
        component: PersonPage
      },
      {
        path: 'user/:id',
        name: 'userProfile',
        component: PersonPage,
        props: true
      },
      {
        path: 'post/:id',
        name: 'postDetail',
        component: PostDetail,
        props: true
      }
    ]
  },

  // ===== 404 跳转 =====
  {
    path: '/:pathMatch(.*)*',
    redirect: '/'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(_to, _from, savedPosition) {
    return savedPosition || { top: 0 }
  }
})

/**
 * 路由守卫：未登录用户只能访问登录/注册页
 */
router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  const isNoAuth = to.meta?.noAuth === true

  if (!token && !isNoAuth) {
    // 未登录 → 跳转登录页
    next('/login')
  } else if (token && isNoAuth) {
    // 已登录 → 跳转首页
    next('/')
  } else {
    next()
  }
})

export default router

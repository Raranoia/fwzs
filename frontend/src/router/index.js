import { createRouter, createWebHistory } from 'vue-router'
import userRoutes from './routes/user'
import houseRoutes from './routes/house'
import orderRoutes from './routes/order'
import adminRoutes from './routes/admin'
import appointmentRoutes from './routes/appointment'
import contractRoutes from './routes/contract'
import { getToken } from '../utils/auth'
import store from '../store'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/user/Login.vue'),
    meta: { public: true },
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/user/Register.vue'),
    meta: { public: true },
  },
  {
    path: '/',
    redirect: '/home',
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('../views/common/Home.vue'),
  },
  ...userRoutes,
  ...houseRoutes,
  ...orderRoutes,
  ...appointmentRoutes,
  ...contractRoutes,
  ...adminRoutes,
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('../views/common/NotFound.vue'),
    meta: { public: true },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach(async (to, from, next) => {
  const token = getToken()

  // 未登录且访问受保护页面 -> 跳转登录
  if (!to.meta.public && !token) {
    return next({ path: '/login', query: { redirect: to.fullPath } })
  }

  // 已登录，确保拿到用户信息（含角色）
  if (token && !store.state.user.info) {
    try {
      await store.dispatch('user/fetchUserInfo')
    } catch {
      // 获取失败则清理并跳回登录
      store.dispatch('user/logout')
      return next({ path: '/login' })
    }
  }

  // 角色权限校验：路由 meta.roles 里是允许访问的角色编码数组：0 客户、1 房东、2 管理员
  if (to.meta && Array.isArray(to.meta.roles)) {
    const role = store.state.user.info?.role
    if (!to.meta.roles.includes(role)) {
      // 无权限时，退回首页
      return next('/home')
    }
  }

  next()
})

export default router


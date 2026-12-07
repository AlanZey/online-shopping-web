import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/user'

const routes = [
  { path: '/', component: () => import('../views/Home.vue') },
  { path: '/products/:id', component: () => import('../views/ProductDetail.vue') },
  { path: '/login', component: () => import('../views/Login.vue') },
  {
    path: '/cart',
    component: () => import('../views/Cart.vue'),
    meta: { requiresAuth: true, roles: ['CUSTOMER'] }
  },
  {
    path: '/orders',
    component: () => import('../views/Orders.vue'),
    meta: { requiresAuth: true, roles: ['CUSTOMER'] }
  },
  {
    path: '/payment/:id',
    component: () => import('../views/Payment.vue'),
    meta: { requiresAuth: true, roles: ['CUSTOMER'] }
  },
  {
    path: '/sales',
    component: () => import('../views/SalesDashboard.vue'),
    meta: { requiresAuth: true, roles: ['SALES'] }
  },
  {
    path: '/add-product',
    component: () => import('../views/AddProduct.vue'),
    meta: { requiresAuth: true, roles: ['SALES'] }
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  if (to.meta.requiresAuth && !userStore.token) {
    return next({ path: '/login', query: { redirect: to.fullPath } })
  }
  if (to.meta.roles && !to.meta.roles.includes(userStore.role)) {
    alert('当前账号无权访问该页面')
    return next(userStore.isSales ? '/sales' : '/')
  }
  next()
})

export default router

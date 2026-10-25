import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/user'

const routes = [
  { path: '/', component: () => import('../views/Home.vue') },
  { path: '/login', component: () => import('../views/Login.vue') },
  { 
    path: '/cart', 
    component: () => import('../views/Cart.vue'),
    meta: { requiresAuth: true } // 需要登录才能看
  },
  { 
    path: '/orders', 
    component: () => import('../views/Orders.vue'),
    meta: { requiresAuth: true }
  },
    // 在 routes 数组里加上这个
  { 
    path: '/add-product', 
    component: () => import('../views/AddProduct.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  if (to.meta.requiresAuth && !userStore.token) {
    alert('请先登录')
    next('/login')
  } else {
    next()
  }
})

export default router
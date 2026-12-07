<template>
  <div class="app-container">
    <nav class="navbar">
      <div class="logo" @click="$router.push('/')">🛒 在线商城</div>
      <div class="links">
        <router-link to="/">首页</router-link>
        <router-link to="/cart" v-if="userStore.isCustomer">购物车</router-link>
        <router-link to="/orders" v-if="userStore.isCustomer">我的订单</router-link>
        <router-link to="/sales" v-if="userStore.isSales">销售后台</router-link>
        <span v-if="userStore.token" class="account">
          {{ userStore.role === 'SALES' ? '销售' : '顾客' }}：{{ userStore.username }} |
          <a href="#" @click.prevent="handleLogout">退出</a>
        </span>
        <router-link to="/login" v-else>登录/注册</router-link>
      </div>
    </nav>
    <main class="content">
      <router-view></router-view>
    </main>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from './store/user'
import request from './api/request'

const router = useRouter()
const userStore = useUserStore()

const handleLogout = async () => {
  try {
    await request.post('/auth/logout')
  } catch (e) {}
  userStore.logout()
  router.push('/login')
}
</script>

<style>
body { margin: 0; }
.app-container { font-family: Arial, sans-serif; }
.navbar { display: flex; justify-content: space-between; padding: 15px 30px; background: #333; color: white; align-items: center; }
.logo { font-size: 20px; font-weight: bold; cursor: pointer; }
.links { display: flex; gap: 20px; align-items: center; flex-wrap: wrap; }
.links a { color: #ddd; text-decoration: none; }
.links a:hover { color: white; }
.account { color: #bfc7d5; font-size: 14px; }
.account a { color: #ffcc66; }
.content { padding: 20px; max-width: 1200px; margin: 0 auto; }
@media (max-width: 720px) {
  .navbar { flex-direction: column; gap: 12px; }
  .links { justify-content: center; gap: 12px; }
}
</style>

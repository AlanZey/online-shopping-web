<template>
  <div v-if="loading" class="state">正在加载商品...</div>
  <div v-else-if="!product" class="state">商品不存在或已下架</div>
  <div v-else class="detail">
    <div class="visual">
      <img :src="getImageUrl(product.imageUrl)" :alt="product.name" @error="handleImgError">
    </div>
    <div class="info">
      <button class="back" @click="$router.back()">← 返回</button>
      <p class="eyebrow">PRODUCT #{{ product.id }}</p>
      <h1>{{ product.name }}</h1>
      <p class="description">{{ product.description || '暂无商品描述' }}</p>
      <div class="price">¥{{ product.price }}</div>
      <p class="stock">当前库存：{{ product.stock }}</p>

      <button
        v-if="userStore.isCustomer"
        class="primary"
        :disabled="product.stock <= 0 || adding"
        @click="addToCart"
      >
        {{ product.stock > 0 ? (adding ? '添加中...' : '加入购物车') : '已售罄' }}
      </button>
      <router-link v-else-if="userStore.isSales" class="primary link" :to="`/add-product?id=${product.id}`">
        编辑商品
      </router-link>
      <router-link v-else class="primary link" :to="`/login?redirect=/products/${product.id}`">
        登录后购买
      </router-link>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '../api/request'
import { useUserStore } from '../store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const product = ref(null)
const loading = ref(true)
const adding = ref(false)

const loadProduct = async () => {
  try {
    product.value = await request.get(`/products/${route.params.id}`)
  } finally {
    loading.value = false
  }
}

const addToCart = async () => {
  adding.value = true
  try {
    await request.post('/cart', { productId: product.value.id, quantity: 1 })
    alert('已加入购物车')
  } finally {
    adding.value = false
  }
}

const getImageUrl = (url) => {
  if (!url) return 'https://via.placeholder.com/800x600?text=No+Image'
  return url.startsWith('http') ? url : `http://localhost:8080${url}`
}

const handleImgError = (event) => {
  event.target.src = 'https://via.placeholder.com/800x600?text=No+Image'
}

onMounted(loadProduct)
</script>

<style scoped>
.detail { display: grid; grid-template-columns: minmax(320px, 1.1fr) minmax(300px, .9fr); gap: 48px; padding: 30px 0; }
.visual { min-height: 440px; overflow: hidden; border-radius: 18px; background: #f1f3f6; }
.visual img { width: 100%; height: 100%; min-height: 440px; object-fit: cover; }
.info { display: flex; flex-direction: column; align-items: flex-start; padding: 20px 0; }
.back { margin-bottom: 30px; border: 0; background: transparent; color: #6b7280; cursor: pointer; }
.eyebrow { margin: 0 0 12px; color: #e67e22; font-size: 12px; font-weight: 700; letter-spacing: 2px; }
h1 { margin: 0; color: #172033; font-size: 38px; }
.description { min-height: 70px; margin: 20px 0; color: #687386; line-height: 1.8; }
.price { color: #e74c3c; font-size: 34px; font-weight: 800; }
.stock { margin: 8px 0 28px; color: #8a93a2; }
.primary { display: block; box-sizing: border-box; width: 100%; max-width: 320px; padding: 13px; border: 0; border-radius: 9px; background: #f39c12; color: white; font-size: 16px; text-align: center; text-decoration: none; cursor: pointer; }
.primary:disabled { background: #c7cbd2; cursor: not-allowed; }
.state { padding: 100px 20px; color: #7b8494; text-align: center; }
@media (max-width: 760px) {
  .detail { grid-template-columns: 1fr; gap: 10px; }
  .visual, .visual img { min-height: 280px; }
}
</style>

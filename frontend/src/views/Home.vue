<template>
  <div>
    <div class="page-head">
      <div>
        <p class="eyebrow">ONLINE STORE</p>
        <h1>发现好物</h1>
        <p class="subtitle">浏览、搜索商品，顾客可加入购物车并完成购买。</p>
      </div>
      <form class="search" @submit.prevent="loadProducts">
        <input v-model.trim="keyword" placeholder="搜索商品名称或描述" />
        <button type="submit">查询</button>
      </form>
    </div>

    <div v-if="loading" class="empty">正在加载商品...</div>
    <div v-else-if="products.length === 0" class="empty">没有找到匹配的商品</div>
    <div v-else class="product-grid">
      <article class="product-card" v-for="product in products" :key="product.id">
        <router-link :to="`/products/${product.id}`" class="image-link">
          <img :src="getImageUrl(product.imageUrl)" :alt="product.name" @error="handleImgError">
        </router-link>
        <div class="card-body">
          <router-link :to="`/products/${product.id}`" class="product-name">
            {{ product.name }}
          </router-link>
          <p class="desc">{{ product.description || '暂无商品描述' }}</p>
          <div class="meta">
            <span class="price">¥{{ product.price }}</span>
            <span class="stock">库存 {{ product.stock }}</span>
          </div>
          <button
            v-if="userStore.isCustomer"
            @click="addToCart(product)"
            :disabled="product.stock <= 0 || addingId === product.id"
          >
            {{ product.stock > 0 ? (addingId === product.id ? '添加中...' : '加入购物车') : '已售罄' }}
          </button>
          <router-link
            v-else-if="userStore.isSales"
            :to="`/add-product?id=${product.id}`"
            class="manage-link"
          >
            编辑商品
          </router-link>
          <router-link v-else :to="`/login?redirect=/products/${product.id}`" class="manage-link">
            登录后购买
          </router-link>
        </div>
      </article>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import request from '../api/request'
import { useUserStore } from '../store/user'
import { useRouter } from 'vue-router'

const products = ref([])
const keyword = ref('')
const loading = ref(true)
const addingId = ref(null)
const userStore = useUserStore()
const router = useRouter()

const loadProducts = async () => {
  loading.value = true
  try {
    products.value = await request.get('/products', {
      params: keyword.value ? { keyword: keyword.value } : {}
    })
  } finally {
    loading.value = false
  }
}

const addToCart = async (product) => {
  if (!userStore.token) {
    return router.push({ path: '/login', query: { redirect: '/' } })
  }
  addingId.value = product.id
  try {
    await request.post('/cart', { productId: product.id, quantity: 1 })
    alert('已加入购物车')
  } finally {
    addingId.value = null
  }
}

const handleImgError = (event) => {
  event.target.src = 'https://via.placeholder.com/600x400?text=No+Image'
}

const getImageUrl = (url) => {
  if (!url) return 'https://via.placeholder.com/600x400?text=No+Image'
  if (url.startsWith('http')) return url
  return `http://localhost:8080${url}`
}

onMounted(loadProducts)
</script>

<style scoped>
.page-head { display: flex; justify-content: space-between; gap: 24px; align-items: end; margin: 10px 0 28px; }
.eyebrow { margin: 0 0 8px; color: #e67e22; font-size: 12px; font-weight: 700; letter-spacing: 2px; }
h1 { margin: 0; color: #172033; font-size: 34px; }
.subtitle { margin: 10px 0 0; color: #6b7280; }
.search { display: flex; gap: 8px; min-width: 320px; }
.search input { flex: 1; padding: 11px 14px; border: 1px solid #d6dbe3; border-radius: 8px; font-size: 14px; }
.search button { padding: 0 20px; border: 0; border-radius: 8px; background: #172033; color: white; cursor: pointer; }
.product-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(240px, 1fr)); gap: 22px; }
.product-card { overflow: hidden; border: 1px solid #e8ebf0; border-radius: 14px; background: white; box-shadow: 0 8px 28px rgba(23, 32, 51, .06); transition: transform .2s, box-shadow .2s; }
.product-card:hover { transform: translateY(-3px); box-shadow: 0 12px 32px rgba(23, 32, 51, .12); }
.image-link { display: block; height: 190px; background: #f3f5f8; }
.product-card img { width: 100%; height: 100%; object-fit: cover; }
.card-body { padding: 16px; }
.product-name { display: block; overflow: hidden; color: #172033; font-size: 17px; font-weight: 700; text-decoration: none; text-overflow: ellipsis; white-space: nowrap; }
.desc { height: 42px; margin: 10px 0; overflow: hidden; color: #7b8494; font-size: 13px; line-height: 1.6; }
.meta { display: flex; justify-content: space-between; align-items: center; margin-bottom: 14px; }
.price { color: #e74c3c; font-size: 21px; font-weight: 800; }
.stock { color: #8a93a2; font-size: 12px; }
button, .manage-link { display: block; box-sizing: border-box; width: 100%; padding: 10px; border: 0; border-radius: 8px; background: #f39c12; color: white; text-align: center; text-decoration: none; cursor: pointer; }
button:disabled { background: #c7cbd2; cursor: not-allowed; }
.manage-link { background: #172033; }
.empty { padding: 80px 20px; border: 1px dashed #ccd2dc; border-radius: 12px; color: #8a93a2; text-align: center; }
@media (max-width: 720px) {
  .page-head { align-items: stretch; flex-direction: column; }
  .search { min-width: 0; }
}
</style>

<template>
  <div>
    <h2>商品列表</h2>
    <div class="product-grid">
      <div class="product-card" v-for="product in products" :key="product.id">
        <!-- 把原来的 :src 改成这样 -->
        <img :src="getImageUrl(product.imageUrl)" alt="商品图片" @error="handleImgError">
        <h3>{{ product.name }}</h3>
        <p class="desc">{{ product.description }}</p>
        <p class="price">¥{{ product.price }}</p>
        <p class="stock">库存: {{ product.stock }}</p>
        <button @click="addToCart(product.id)" :disabled="product.stock <= 0">
          {{ product.stock > 0 ? '加入购物车' : '已售罄' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../api/request'
import { useUserStore } from '../store/user'
import { useRouter } from 'vue-router'

const products = ref([])
const userStore = useUserStore()
const router = useRouter()

onMounted(async () => {
  try {
    products.value = await request.get('/products')
  } catch (e) {}
})

const addToCart = async (productId) => {
  if (!userStore.token) {
    alert('请先登录')
    return router.push('/login')
  }
  try {
    await request.post('/cart', { productId, quantity: 1 })
    alert('已加入购物车！')
  } catch (e) {}
}

// 图片加载失败的占位处理
const handleImgError = (e) => {
  e.target.src = 'https://via.placeholder.com/200?text=No+Image'
}


// 将相对路径拼接为完整后端地址
const getImageUrl = (url) => {
  if (!url) return 'https://via.placeholder.com/200?text=No+Image'
  // 如果已经是 http 开头的网络图片，直接返回
  if (url.startsWith('http')) return url
  // 否则拼接本地后端地址
  return `http://localhost:8080${url}`
}
</script>

<style scoped>
.product-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(220px, 1fr)); gap: 20px; }
.product-card { border: 1px solid #eee; padding: 15px; border-radius: 8px; text-align: center; box-shadow: 0 2px 5px rgba(0,0,0,0.05); }
.product-card img { width: 100%; height: 180px; object-fit: cover; border-radius: 4px; }
.desc { color: #666; font-size: 12px; height: 34px; overflow: hidden; }
.price { color: #e4393c; font-size: 18px; font-weight: bold; margin: 10px 0; }
.stock { color: #999; font-size: 12px; }
button { width: 100%; padding: 8px; background: #ff9900; color: white; border: none; border-radius: 4px; cursor: pointer; }
button:disabled { background: #ccc; cursor: not-allowed; }
</style>
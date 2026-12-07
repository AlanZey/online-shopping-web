<template>
  <div>
    <div class="page-head">
      <div>
        <p class="eyebrow">SHOPPING CART</p>
        <h1>购物车</h1>
      </div>
      <router-link to="/" class="continue">继续选购</router-link>
    </div>

    <div v-if="cartItems.length === 0" class="empty">
      <h2>购物车还是空的</h2>
      <p>先去挑选喜欢的商品吧。</p>
      <router-link to="/">去逛商品</router-link>
    </div>

    <div v-else class="cart-layout">
      <div class="items">
        <article class="item" v-for="item in cartItems" :key="item.id">
          <img :src="getImageUrl(item.imageUrl)" :alt="item.productName" @error="handleImgError">
          <div class="item-info">
            <router-link :to="`/products/${item.productId}`">{{ item.productName }}</router-link>
            <span>单价 ¥{{ item.price }}</span>
            <span>数量 {{ item.quantity }}</span>
          </div>
          <strong>¥{{ item.subtotal }}</strong>
          <button class="remove" @click="removeItem(item.id)">删除</button>
        </article>
      </div>

      <aside class="summary">
        <h2>订单汇总</h2>
        <div class="row"><span>商品件数</span><span>{{ totalQuantity }}</span></div>
        <div class="row"><span>商品金额</span><span>¥{{ totalAmount }}</span></div>
        <div class="total"><span>应付总额</span><strong>¥{{ totalAmount }}</strong></div>
        <button class="checkout" :disabled="checkingOut" @click="checkout">
          {{ checkingOut ? '正在创建订单...' : '去付款' }}
        </button>
        <p class="notice">下一步将进入模拟付款页面。</p>
      </aside>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import request from '../api/request'
import { useRouter } from 'vue-router'

const cartItems = ref([])
const checkingOut = ref(false)
const router = useRouter()

const totalQuantity = computed(() =>
  cartItems.value.reduce((sum, item) => sum + Number(item.quantity), 0)
)
const totalAmount = computed(() =>
  cartItems.value.reduce((sum, item) => sum + Number(item.subtotal), 0).toFixed(2)
)

const loadCart = async () => {
  cartItems.value = await request.get('/cart')
}

const removeItem = async (id) => {
  await request.delete(`/cart/${id}`)
  await loadCart()
}

const checkout = async () => {
  checkingOut.value = true
  try {
    const orderId = await request.post('/orders')
    router.push(`/payment/${orderId}`)
  } finally {
    checkingOut.value = false
  }
}

const getImageUrl = (url) => {
  if (!url) return 'https://via.placeholder.com/160?text=No+Image'
  return url.startsWith('http') ? url : `http://localhost:8080${url}`
}

const handleImgError = (event) => {
  event.target.src = 'https://via.placeholder.com/160?text=No+Image'
}

onMounted(loadCart)
</script>

<style scoped>
.page-head { display: flex; justify-content: space-between; align-items: end; margin: 10px 0 26px; }
.eyebrow { margin: 0 0 8px; color: #e67e22; font-size: 12px; font-weight: 700; letter-spacing: 2px; }
h1 { margin: 0; color: #172033; font-size: 34px; }
.continue { color: #e67e22; text-decoration: none; }
.cart-layout { display: grid; grid-template-columns: 1fr 320px; gap: 24px; align-items: start; }
.items { display: flex; flex-direction: column; gap: 12px; }
.item { display: grid; grid-template-columns: 92px 1fr auto auto; gap: 18px; align-items: center; padding: 14px; border: 1px solid #e8ebf0; border-radius: 12px; background: white; }
.item img { width: 92px; height: 78px; border-radius: 8px; object-fit: cover; background: #f1f3f6; }
.item-info { display: flex; flex-direction: column; gap: 7px; }
.item-info a { color: #172033; font-weight: 700; text-decoration: none; }
.item-info span { color: #8a93a2; font-size: 13px; }
.item strong { color: #e74c3c; }
.remove { border: 0; background: transparent; color: #c0392b; cursor: pointer; }
.summary { padding: 24px; border-radius: 14px; background: #172033; color: white; }
.summary h2 { margin: 0 0 22px; }
.row, .total { display: flex; justify-content: space-between; margin: 14px 0; color: #bfc7d5; }
.total { margin-top: 24px; padding-top: 18px; border-top: 1px solid #3c465b; align-items: center; }
.total strong { color: #ffb43a; font-size: 26px; }
.checkout { width: 100%; margin-top: 12px; padding: 13px; border: 0; border-radius: 8px; background: #f39c12; color: white; font-size: 16px; cursor: pointer; }
.checkout:disabled { opacity: .6; cursor: wait; }
.notice { margin: 12px 0 0; color: #8e99ad; font-size: 12px; text-align: center; }
.empty { padding: 80px; border: 1px dashed #ccd2dc; border-radius: 14px; text-align: center; }
.empty h2 { color: #172033; }
.empty p { color: #8a93a2; }
.empty a { display: inline-block; margin-top: 10px; padding: 10px 20px; border-radius: 8px; background: #f39c12; color: white; text-decoration: none; }
@media (max-width: 800px) {
  .cart-layout { grid-template-columns: 1fr; }
  .item { grid-template-columns: 72px 1fr auto; }
  .item img { width: 72px; height: 68px; }
  .remove { grid-column: 3; }
}
</style>

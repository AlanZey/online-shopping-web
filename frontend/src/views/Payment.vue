<template>
  <div v-if="loading" class="state">正在加载订单...</div>
  <div v-else-if="order" class="payment-page">
    <section class="order-summary">
      <p class="eyebrow">SECURE CHECKOUT</p>
      <h1>确认付款</h1>
      <p class="order-no">订单号 #{{ order.id }}</p>

      <div class="items">
        <div v-for="item in order.items" :key="item.id" class="item">
          <span>{{ item.productName || `商品 #${item.productId}` }} × {{ item.quantity }}</span>
          <span>¥{{ item.price }}</span>
        </div>
      </div>
      <div class="total">
        <span>应付金额</span>
        <strong>¥{{ order.totalPrice }}</strong>
      </div>
    </section>

    <section class="payment-box">
      <template v-if="isPending">
        <div class="payment-icon">¥</div>
        <h2>模拟在线付款</h2>
        <p>本项目未接入真实支付平台。点击下方按钮将把订单标记为已付款，并尝试发送订单确认邮件。</p>
        <button :disabled="paying" @click="pay">
          {{ paying ? '正在付款...' : `确认支付 ¥${order.totalPrice}` }}
        </button>
      </template>
      <template v-else>
        <div class="success-icon">✓</div>
        <h2>{{ order.status === 'CANCELLED' ? '订单已取消' : '订单已付款' }}</h2>
        <p>无需重复付款，可在订单中心查看状态。</p>
        <router-link to="/orders">查看我的订单</router-link>
      </template>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '../api/request'

const order = ref(null)
const loading = ref(true)
const paying = ref(false)
const route = useRoute()
const router = useRouter()

const isPending = computed(() => order.value && ['PENDING_PAYMENT', 'pending'].includes(order.value.status))

const loadOrder = async () => {
  try {
    order.value = await request.get(`/orders/${route.params.id}`)
  } finally {
    loading.value = false
  }
}

const pay = async () => {
  paying.value = true
  try {
    const message = await request.post(`/orders/${route.params.id}/pay`)
    alert(message)
    await loadOrder()
    router.push('/orders')
  } finally {
    paying.value = false
  }
}

onMounted(loadOrder)
</script>

<style scoped>
.payment-page { display: grid; grid-template-columns: minmax(320px, 1fr) minmax(320px, .8fr); gap: 24px; padding: 30px 0; }
.order-summary, .payment-box { padding: 32px; border: 1px solid #e8ebf0; border-radius: 16px; background: white; }
.eyebrow { margin: 0 0 8px; color: #e67e22; font-size: 12px; font-weight: 700; letter-spacing: 2px; }
h1 { margin: 0; color: #172033; font-size: 34px; }
.order-no { margin: 8px 0 28px; color: #8a93a2; }
.items { border-top: 1px solid #edf0f3; border-bottom: 1px solid #edf0f3; }
.item, .total { display: flex; justify-content: space-between; padding: 14px 0; color: #687386; }
.total { margin-top: 18px; align-items: center; font-weight: 700; }
.total strong { color: #e74c3c; font-size: 32px; }
.payment-box { display: flex; flex-direction: column; align-items: center; justify-content: center; text-align: center; }
.payment-icon, .success-icon { display: grid; width: 70px; height: 70px; place-items: center; border-radius: 50%; background: #fff3dc; color: #d88700; font-size: 34px; font-weight: 800; }
.success-icon { background: #e9f8ef; color: #168347; }
.payment-box h2 { margin: 20px 0 10px; color: #172033; }
.payment-box p { color: #7b8494; line-height: 1.7; }
.payment-box button, .payment-box a { width: 100%; box-sizing: border-box; margin-top: 18px; padding: 13px; border: 0; border-radius: 9px; background: #f39c12; color: white; font-size: 16px; text-align: center; text-decoration: none; cursor: pointer; }
.payment-box button:disabled { opacity: .6; cursor: wait; }
.state { padding: 100px 20px; color: #7b8494; text-align: center; }
@media (max-width: 760px) {
  .payment-page { grid-template-columns: 1fr; }
}
</style>

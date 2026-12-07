<template>
  <div>
    <div class="page-head">
      <div>
        <p class="eyebrow">ORDER HISTORY</p>
        <h1>我的订单</h1>
      </div>
      <button class="refresh" @click="loadOrders">刷新</button>
    </div>

    <div v-if="orders.length === 0" class="empty">
      暂无订单记录，去首页挑选商品吧。
    </div>
    <div v-else class="order-list">
      <article class="order" v-for="order in orders" :key="order.id">
        <header>
          <div>
            <strong>订单 #{{ order.id }}</strong>
            <span>{{ order.createdAt }}</span>
          </div>
          <span class="status" :class="statusClass(order.status)">{{ statusLabel(order.status) }}</span>
        </header>
        <div class="items">
          <div class="item" v-for="item in order.items" :key="item.id">
            <span>{{ item.productName || `商品 #${item.productId}` }}</span>
            <span>¥{{ item.price }} × {{ item.quantity }}</span>
          </div>
        </div>
        <footer>
          <span>实付金额 <strong>¥{{ order.totalPrice }}</strong></span>
          <router-link v-if="isPending(order.status)" :to="`/payment/${order.id}`" class="pay">
            去付款
          </router-link>
        </footer>
      </article>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import request from '../api/request'

const orders = ref([])

const loadOrders = async () => {
  orders.value = await request.get('/orders')
}

const isPending = (status) => ['PENDING_PAYMENT', 'pending'].includes(status)

const statusLabel = (status) => {
  const labels = {
    PENDING_PAYMENT: '待付款',
    pending: '待付款',
    PAID: '已付款',
    SHIPPED: '已发货',
    COMPLETED: '已完成',
    CANCELLED: '已取消'
  }
  return labels[status] || status
}

const statusClass = (status) => {
  if (isPending(status)) return 'pending'
  if (status === 'CANCELLED') return 'cancelled'
  return 'paid'
}

onMounted(loadOrders)
</script>

<style scoped>
.page-head { display: flex; justify-content: space-between; align-items: end; margin: 10px 0 26px; }
.eyebrow { margin: 0 0 8px; color: #e67e22; font-size: 12px; font-weight: 700; letter-spacing: 2px; }
h1 { margin: 0; color: #172033; font-size: 34px; }
.refresh { padding: 9px 18px; border: 1px solid #d6dbe3; border-radius: 8px; background: white; color: #596273; cursor: pointer; }
.order-list { display: flex; flex-direction: column; gap: 18px; }
.order { overflow: hidden; border: 1px solid #e8ebf0; border-radius: 14px; background: white; }
.order header, .order footer { display: flex; justify-content: space-between; align-items: center; padding: 16px 20px; }
.order header { gap: 16px; border-bottom: 1px solid #edf0f3; background: #fafbfc; }
.order header div { display: flex; gap: 14px; align-items: center; }
.order header div span { color: #8a93a2; font-size: 13px; }
.status { padding: 5px 10px; border-radius: 99px; font-size: 12px; font-weight: 700; }
.status.pending { background: #fff3dc; color: #b86d00; }
.status.paid { background: #e9f8ef; color: #168347; }
.status.cancelled { background: #f2f3f5; color: #777f8e; }
.items { padding: 8px 20px; }
.item { display: flex; justify-content: space-between; padding: 10px 0; border-bottom: 1px dashed #edf0f3; color: #687386; font-size: 14px; }
.item:last-child { border-bottom: 0; }
.order footer { border-top: 1px solid #edf0f3; color: #687386; }
.order footer strong { color: #e74c3c; font-size: 21px; }
.pay { padding: 9px 20px; border-radius: 8px; background: #f39c12; color: white; text-decoration: none; }
.empty { padding: 80px; border: 1px dashed #ccd2dc; border-radius: 14px; color: #8a93a2; text-align: center; }
@media (max-width: 640px) {
  .order header div { flex-direction: column; align-items: flex-start; gap: 4px; }
}
</style>

<template>
  <div>
    <h2>我的订单</h2>
    <div v-if="orders.length === 0" style="text-align:center; color:#999;">暂无订单记录</div>
    <div class="order-card" v-for="order in orders" :key="order.id">
      <div class="order-header">
        <span>订单编号: {{ order.id }}</span>
        <span>总金额: <b style="color:#e4393c">¥{{ order.totalPrice }}</b></span>
        <span class="status">{{ order.status === 'pending' ? '待付款' : order.status }}</span>
      </div>
      <div class="order-items">
        <div v-for="item in order.items" :key="item.id" class="item">
          商品ID: {{ item.productId }} | 数量: {{ item.quantity }} | 下单时单价: ¥{{ item.price }}
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../api/request'

const orders = ref([])

onMounted(async () => {
  try {
    orders.value = await request.get('/orders')
  } catch (e) {}
})
</script>

<style scoped>
.order-card { border: 1px solid #ddd; margin-bottom: 20px; border-radius: 8px; overflow: hidden; }
.order-header { display: flex; justify-content: space-between; background: #f9f9f9; padding: 15px; font-weight: bold; border-bottom: 1px solid #ddd;}
.status { color: #e4393c; }
.order-items { padding: 15px; }
.item { padding: 8px 0; border-bottom: 1px dashed #eee; font-size: 14px; color: #666; }
.item:last-child { border-bottom: none; }
</style>
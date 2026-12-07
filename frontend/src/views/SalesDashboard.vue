<template>
  <div class="sales-page">
    <header class="page-head">
      <div>
        <p class="eyebrow">SALES WORKSPACE</p>
        <h1>销售管理后台</h1>
        <p class="subtitle">维护商品、跟进订单并分析客户行为。</p>
      </div>
      <div class="head-actions">
        <button class="secondary" @click="loadAll">刷新数据</button>
        <button class="primary" @click="$router.push('/add-product')">＋ 发布商品</button>
      </div>
    </header>

    <nav class="tabs">
      <button :class="{ active: tab === 'overview' }" @click="tab = 'overview'">经营概览</button>
      <button :class="{ active: tab === 'products' }" @click="tab = 'products'">商品目录</button>
      <button :class="{ active: tab === 'orders' }" @click="tab = 'orders'">订单管理</button>
      <button :class="{ active: tab === 'customers' }" @click="tab = 'customers'">客户管理</button>
    </nav>

    <section v-if="tab === 'overview'" class="panel">
      <div class="stats-grid" v-if="stats">
        <article>
          <span>销售总额</span>
          <strong>¥{{ money(stats.totalRevenue) }}</strong>
          <small>已付款订单累计</small>
        </article>
        <article>
          <span>有效订单</span>
          <strong>{{ stats.paidOrderCount }}</strong>
          <small>{{ stats.pendingOrderCount }} 笔待付款</small>
        </article>
        <article>
          <span>客户数量</span>
          <strong>{{ stats.customerCount }}</strong>
          <small>全部注册顾客</small>
        </article>
        <article>
          <span>在售商品</span>
          <strong>{{ stats.productCount }}</strong>
          <small>商品目录总量</small>
        </article>
      </div>
      <div class="report-grid" v-if="stats">
        <div>
          <div class="section-title">
            <h2>近 7 天销售</h2>
            <span>按下单日期统计已付款订单</span>
          </div>
          <div class="daily-list">
            <div class="daily-row" v-for="day in stats.dailySales" :key="day.date">
              <span>{{ day.date }}</span>
              <div class="bar-track">
                <div class="bar" :style="{ width: `${barWidth(day.revenue)}%` }"></div>
              </div>
              <strong>¥{{ money(day.revenue) }}</strong>
              <small>{{ day.orderCount }} 单</small>
            </div>
          </div>
        </div>
        <aside class="insight">
          <p class="insight-label">经营提示</p>
          <h2>{{ businessHint }}</h2>
          <p>订单状态由销售人员统一维护。取消订单时会自动恢复对应商品库存。</p>
          <button @click="tab = 'orders'">处理订单</button>
        </aside>
      </div>
    </section>

    <section v-if="tab === 'products'" class="panel">
      <div class="section-title">
        <h2>商品目录</h2>
        <button class="primary small" @click="$router.push('/add-product')">新增商品</button>
      </div>
      <div class="table-wrap">
        <table>
          <thead><tr><th>商品</th><th>价格</th><th>库存</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="product in products" :key="product.id">
              <td>
                <div class="product-cell">
                  <img :src="getImageUrl(product.imageUrl)" @error="handleImgError" />
                  <div><strong>{{ product.name }}</strong><small>#{{ product.id }}</small></div>
                </div>
              </td>
              <td>¥{{ product.price }}</td>
              <td :class="{ danger: product.stock <= 5 }">{{ product.stock }}</td>
              <td class="actions">
                <button @click="$router.push(`/add-product?id=${product.id}`)">编辑</button>
                <button class="danger-text" @click="deleteProduct(product)">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

    <section v-if="tab === 'orders'" class="panel">
      <div class="section-title">
        <h2>订单管理</h2>
        <span>共 {{ orders.length }} 笔订单</span>
      </div>
      <div class="table-wrap">
        <table>
          <thead><tr><th>订单</th><th>客户</th><th>商品</th><th>金额</th><th>时间</th><th>状态</th></tr></thead>
          <tbody>
            <tr v-for="order in orders" :key="order.id">
              <td><strong>#{{ order.id }}</strong></td>
              <td><div class="stack"><strong>{{ order.username }}</strong><small>{{ order.email || '未填写邮箱' }}</small></div></td>
              <td>{{ order.items?.length || 0 }} 件</td>
              <td>¥{{ order.totalPrice }}</td>
              <td>{{ order.createdAt }}</td>
              <td>
                <select :value="normalizeStatus(order.status)" @change="changeStatus(order, $event.target.value)">
                  <option v-for="status in availableStatuses(order)" :key="status" :value="status">{{ statusLabel(status) }}</option>
                </select>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

    <section v-if="tab === 'customers'" class="panel">
      <div class="section-title">
        <h2>客户管理</h2>
        <span>查看客户状态、订单与浏览记录</span>
      </div>
      <div class="table-wrap">
        <table>
          <thead><tr><th>客户</th><th>联系方式</th><th>订单</th><th>消费</th><th>浏览</th><th>状态</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="customer in customers" :key="customer.id">
              <td><div class="stack"><strong>{{ customer.username }}</strong><small>#{{ customer.id }} · {{ customer.createdAt }}</small></div></td>
              <td><div class="stack"><span>{{ customer.email || '-' }}</span><small>{{ customer.phone || '未填写电话' }}</small></div></td>
              <td>{{ customer.orderCount }}</td>
              <td>¥{{ money(customer.totalSpent) }}</td>
              <td>{{ customer.browseCount }}</td>
              <td><span class="state-tag" :class="{ off: !customer.enabled }">{{ customer.enabled ? '正常' : '已停用' }}</span></td>
              <td class="actions">
                <button @click="openCustomer(customer.id)">查看日志</button>
                <button class="danger-text" @click="toggleCustomer(customer)">{{ customer.enabled ? '停用' : '启用' }}</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <aside v-if="activity" class="activity">
        <header>
          <div>
            <p class="eyebrow">CUSTOMER ACTIVITY</p>
            <h2>{{ activity.customer.username }} 的活动记录</h2>
          </div>
          <button @click="activity = null">关闭</button>
        </header>
        <div class="activity-grid">
          <div>
            <h3>购买记录</h3>
            <div v-if="activity.orders.length === 0" class="muted">暂无购买记录</div>
            <div class="log-card" v-for="order in activity.orders" :key="order.id">
              <strong>订单 #{{ order.id }} · ¥{{ order.totalPrice }}</strong>
              <span>{{ statusLabel(order.status) }} · {{ order.createdAt }}</span>
            </div>
          </div>
          <div>
            <h3>浏览记录</h3>
            <div v-if="activity.browseLogs.length === 0" class="muted">暂无浏览记录</div>
            <div class="log-card" v-for="log in activity.browseLogs" :key="log.id">
              <strong>{{ log.productName || `商品 #${log.productId}` }}</strong>
              <span>{{ log.createdAt }}</span>
            </div>
          </div>
        </div>
      </aside>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import request from '../api/request'

const tab = ref('overview')
const stats = ref(null)
const products = ref([])
const orders = ref([])
const customers = ref([])
const activity = ref(null)

const transitions = {
  PENDING_PAYMENT: ['PENDING_PAYMENT', 'PAID', 'CANCELLED'],
  PAID: ['PAID', 'SHIPPED', 'COMPLETED', 'CANCELLED'],
  SHIPPED: ['SHIPPED', 'COMPLETED'],
  COMPLETED: ['COMPLETED'],
  CANCELLED: ['CANCELLED']
}

const maxDailyRevenue = computed(() => {
  if (!stats.value) return 1
  return Math.max(1, ...stats.value.dailySales.map(day => Number(day.revenue)))
})

const businessHint = computed(() => {
  if (!stats.value) return '正在汇总经营数据'
  if (stats.value.pendingOrderCount > 0) {
    return `有 ${stats.value.pendingOrderCount} 笔订单等待付款`
  }
  if (stats.value.paidOrderCount > 0) return '订单状态整体正常'
  return '发布商品后即可开始经营'
})

const loadAll = async () => {
  const [statsData, productData, orderData, customerData] = await Promise.all([
    request.get('/sales/stats'),
    request.get('/products'),
    request.get('/sales/orders'),
    request.get('/sales/customers')
  ])
  stats.value = statsData
  products.value = productData
  orders.value = orderData
  customers.value = customerData
}

const deleteProduct = async (product) => {
  if (!confirm(`确定删除商品“${product.name}”吗？`)) return
  await request.delete(`/products/${product.id}`)
  await loadAll()
}

const changeStatus = async (order, status) => {
  try {
    await request.put(`/sales/orders/${order.id}/status`, { status })
    order.status = status
    await loadAll()
  } catch (e) {
    await loadAll()
  }
}

const toggleCustomer = async (customer) => {
  const target = !customer.enabled
  if (!confirm(`确定${target ? '启用' : '停用'}客户“${customer.username}”吗？`)) return
  await request.put(`/sales/customers/${customer.id}/status`, { enabled: target })
  customer.enabled = target
}

const openCustomer = async (id) => {
  activity.value = await request.get(`/sales/customers/${id}`)
}

const normalizeStatus = (status) => status === 'pending' ? 'PENDING_PAYMENT' : status
const availableStatuses = (order) => transitions[normalizeStatus(order.status)] || [normalizeStatus(order.status)]
const statusLabel = (status) => ({
  PENDING_PAYMENT: '待付款',
  pending: '待付款',
  PAID: '已付款',
  SHIPPED: '已发货',
  COMPLETED: '已完成',
  CANCELLED: '已取消'
}[status] || status)

const money = (value) => Number(value || 0).toFixed(2)
const barWidth = (value) => Math.max(2, (Number(value) / maxDailyRevenue.value) * 100)

const getImageUrl = (url) => {
  if (!url) return 'https://via.placeholder.com/80?text=No+Image'
  return url.startsWith('http') ? url : `http://localhost:8080${url}`
}
const handleImgError = (event) => {
  event.target.src = 'https://via.placeholder.com/80?text=No+Image'
}

onMounted(loadAll)
</script>

<style scoped>
.sales-page { padding-bottom: 40px; }
.page-head { display: flex; justify-content: space-between; gap: 20px; align-items: end; margin: 10px 0 26px; }
.eyebrow { margin: 0 0 8px; color: #e67e22; font-size: 12px; font-weight: 700; letter-spacing: 2px; }
h1 { margin: 0; color: #172033; font-size: 34px; }
.subtitle { margin: 9px 0 0; color: #7b8494; }
.head-actions { display: flex; gap: 10px; }
button { font: inherit; cursor: pointer; }
.primary, .secondary { padding: 10px 17px; border-radius: 8px; border: 1px solid #d6dbe3; background: white; }
.primary { border-color: #f39c12; background: #f39c12; color: white; }
.small { padding: 8px 14px; }
.tabs { display: flex; gap: 8px; margin-bottom: 18px; padding: 6px; border-radius: 12px; background: #eef1f5; }
.tabs button { flex: 1; padding: 11px; border: 0; border-radius: 8px; background: transparent; color: #687386; }
.tabs button.active { background: white; color: #172033; font-weight: 700; box-shadow: 0 3px 12px rgba(23, 32, 51, .08); }
.panel { padding: 24px; border: 1px solid #e8ebf0; border-radius: 16px; background: white; }
.stats-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 14px; }
.stats-grid article { padding: 20px; border-radius: 12px; background: #f7f8fa; }
.stats-grid span, .stats-grid small { display: block; color: #7b8494; font-size: 12px; }
.stats-grid strong { display: block; margin: 10px 0 8px; color: #172033; font-size: 30px; }
.report-grid { display: grid; grid-template-columns: 1fr 280px; gap: 24px; margin-top: 28px; }
.section-title { display: flex; justify-content: space-between; gap: 16px; align-items: center; margin-bottom: 18px; }
.section-title h2 { margin: 0; color: #172033; }
.section-title span { color: #8a93a2; font-size: 12px; }
.daily-list { display: flex; flex-direction: column; gap: 14px; }
.daily-row { display: grid; grid-template-columns: 92px 1fr 90px 48px; gap: 12px; align-items: center; color: #687386; font-size: 13px; }
.daily-row strong { text-align: right; color: #172033; }
.daily-row small { color: #8a93a2; text-align: right; }
.bar-track { height: 9px; overflow: hidden; border-radius: 9px; background: #f0f2f5; }
.bar { height: 100%; border-radius: 9px; background: linear-gradient(90deg, #f7b733, #e98217); }
.insight { padding: 24px; border-radius: 14px; background: #172033; color: white; }
.insight-label { margin: 0; color: #ffb43a; font-size: 11px; font-weight: 700; letter-spacing: 2px; }
.insight h2 { margin: 14px 0; line-height: 1.45; }
.insight p { color: #bfc7d5; font-size: 13px; line-height: 1.7; }
.insight button { width: 100%; margin-top: 10px; padding: 10px; border: 0; border-radius: 8px; background: #f39c12; color: white; }
.table-wrap { overflow-x: auto; }
table { width: 100%; border-collapse: collapse; min-width: 760px; }
th, td { padding: 13px 12px; border-bottom: 1px solid #edf0f3; text-align: left; color: #596273; font-size: 13px; }
th { color: #8a93a2; font-size: 11px; letter-spacing: .5px; text-transform: uppercase; }
.product-cell { display: flex; gap: 12px; align-items: center; }
.product-cell img { width: 54px; height: 44px; border-radius: 7px; object-fit: cover; background: #f1f3f6; }
.product-cell div, .stack { display: flex; flex-direction: column; gap: 4px; }
.product-cell strong, .stack strong { color: #172033; }
.product-cell small, .stack small { color: #8a93a2; }
.actions { white-space: nowrap; }
.actions button { padding: 5px 8px; border: 0; background: transparent; color: #2868c7; }
.actions .danger-text, .danger-text { color: #c0392b; }
td.danger { color: #c0392b; font-weight: 700; }
select { padding: 7px 9px; border: 1px solid #d6dbe3; border-radius: 7px; background: white; color: #596273; }
.state-tag { padding: 4px 9px; border-radius: 99px; background: #e9f8ef; color: #168347; font-size: 12px; }
.state-tag.off { background: #f2f3f5; color: #777f8e; }
.activity { margin-top: 24px; padding: 24px; border-radius: 14px; background: #f7f8fa; }
.activity header { display: flex; justify-content: space-between; gap: 16px; align-items: start; }
.activity header h2 { margin: 0; color: #172033; }
.activity header button { border: 0; background: transparent; color: #8a93a2; }
.activity-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 24px; margin-top: 20px; }
.activity-grid h3 { margin: 0 0 12px; color: #596273; font-size: 14px; }
.log-card { display: flex; flex-direction: column; gap: 5px; margin-bottom: 8px; padding: 11px 13px; border-radius: 8px; background: white; }
.log-card strong { color: #172033; font-size: 13px; }
.log-card span, .muted { color: #8a93a2; font-size: 12px; }
@media (max-width: 900px) {
  .stats-grid { grid-template-columns: repeat(2, 1fr); }
  .report-grid { grid-template-columns: 1fr; }
}
@media (max-width: 650px) {
  .page-head { flex-direction: column; align-items: stretch; }
  .tabs { overflow-x: auto; }
  .tabs button { min-width: 110px; }
  .stats-grid, .activity-grid { grid-template-columns: 1fr; }
}
</style>

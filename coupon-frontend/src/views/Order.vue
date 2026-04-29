<template>
  <div class="order-page">
    <h2 class="page-title">模拟下单</h2>

    <div class="order-section">
      <h3 class="section-title">选择商品</h3>
      <div class="product-list">
        <div
          v-for="product in products"
          :key="product.id"
          class="product-item"
          :class="{ selected: selectedProductIds.includes(product.id) }"
          @click="toggleProduct(product.id)"
        >
          <div class="product-info">
            <div class="product-name">{{ product.name }}</div>
            <div class="product-price">¥{{ product.price }}</div>
          </div>
          <div class="product-check" v-if="selectedProductIds.includes(product.id)">
            <span>✓</span>
          </div>
        </div>
      </div>
    </div>

    <div class="order-section">
      <h3 class="section-title">订单金额</h3>
      <div class="amount-section">
        <div class="amount-row">
          <span class="label">商品总价：</span>
          <span class="value">¥{{ totalAmount }}</span>
        </div>
        <div class="amount-row discount" v-if="selectedCoupon">
          <span class="label">优惠券减免：</span>
          <span class="value">-¥{{ discountAmount }}</span>
        </div>
        <div class="amount-row total">
          <span class="label">应付金额：</span>
          <span class="value">¥{{ payableAmount }}</span>
        </div>
      </div>
    </div>

    <div class="order-section">
      <h3 class="section-title">选择优惠券</h3>
      <div class="coupon-selector" @click="openCouponSelector">
        <div v-if="selectedCoupon" class="selected-coupon-info">
          <span class="coupon-name">{{ selectedCoupon.template?.name }}</span>
          <span class="coupon-value">-¥{{ discountAmount }}</span>
          <span class="change-btn">更换</span>
        </div>
        <div v-else class="no-coupon">
          <span>点击选择优惠券</span>
          <span class="arrow">›</span>
        </div>
      </div>
    </div>

    <div class="order-section">
      <h3 class="section-title">订单操作</h3>
      <div class="action-buttons">
        <button
          class="btn-create"
          :disabled="selectedProductIds.length === 0"
          @click="createOrder"
        >
          创建订单
        </button>
      </div>
    </div>

    <div class="order-section">
      <h3 class="section-title">我的订单</h3>
      <div class="order-list" v-if="orders.length > 0">
        <div v-for="order in orders" :key="order.id" class="order-card">
          <div class="order-header">
            <span class="order-id">订单号：{{ order.id }}</span>
            <span class="order-status" :class="order.status.toLowerCase()">{{ getStatusText(order.status) }}</span>
          </div>
          <div class="order-body">
            <div class="order-row">
              <span class="label">商品：</span>
              <span>{{ order.productIds?.join(', ') }}</span>
            </div>
            <div class="order-row">
              <span class="label">金额：</span>
              <span>¥{{ order.totalAmount }}</span>
            </div>
            <div class="order-row" v-if="order.discountAmount">
              <span class="label">优惠：</span>
              <span class="discount">-¥{{ order.discountAmount }}</span>
            </div>
            <div class="order-row total">
              <span class="label">实付：</span>
              <span class="highlight">¥{{ order.payableAmount }}</span>
            </div>
            <div class="order-row">
              <span class="label">创建时间：</span>
              <span>{{ formatDate(order.createTime) }}</span>
            </div>
          </div>
          <div class="order-actions" v-if="order.status === 'PENDING'">
            <button class="btn-pay" @click="payOrder(order.id)">支付</button>
            <button class="btn-cancel" @click="cancelOrder(order.id)">取消</button>
          </div>
        </div>
      </div>
      <div v-else class="empty-tip">
        暂无订单
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { orderApi, productApi, getCurrentUser } from '../api'

const router = useRouter()

const products = ref([])

const selectedProductIds = ref([])
const selectedCoupon = ref(null)
const orders = ref([])
const currentUser = ref(getCurrentUser())

const totalAmount = computed(() => {
  let sum = 0
  for (const pid of selectedProductIds.value) {
    const product = products.value.find(p => p.id === pid)
    if (product) sum += product.price
  }
  return sum
})

const discountAmount = computed(() => {
  if (!selectedCoupon.value) return 0
  const template = selectedCoupon.value.template
  if (template?.discountAmount) {
    return template.discountAmount
  } else if (template?.discountRate) {
    return Math.round(totalAmount.value * (1 - template.discountRate) * 100) / 100
  }
  return 0
})

const payableAmount = computed(() => {
  return Math.max(0, totalAmount.value - discountAmount.value)
})

const toggleProduct = (productId) => {
  const index = selectedProductIds.value.indexOf(productId)
  if (index > -1) {
    selectedProductIds.value.splice(index, 1)
  } else {
    selectedProductIds.value.push(productId)
  }
}

const openCouponSelector = () => {
  if (selectedProductIds.value.length === 0 || totalAmount.value === 0) {
    alert('请先选择商品')
    return
  }
  router.push({
    path: '/select-coupon',
    query: {
      totalAmount: totalAmount.value,
      productIds: selectedProductIds.value.join(',')
    }
  })
}

const createOrder = async () => {
  if (selectedProductIds.value.length === 0) {
    alert('请先选择商品')
    return
  }
  try {
    const res = await orderApi.create(
      currentUser.value,
      selectedProductIds.value,
      totalAmount.value,
      selectedCoupon.value?.userCoupon?.id
    )
    if (res.data.code === 200) {
      alert('订单创建成功！')
      selectedCoupon.value = null
      loadOrders()
    } else {
      alert('创建失败：' + res.data.message)
    }
  } catch (err) {
    alert('创建失败：' + (err.response?.data?.message || err.message))
  }
}

const payOrder = async (orderId) => {
  try {
    const res = await orderApi.pay(orderId)
    if (res.data.code === 200) {
      alert('支付成功！')
      loadOrders()
    } else {
      alert('支付失败：' + res.data.message)
    }
  } catch (err) {
    alert('支付失败：' + (err.response?.data?.message || err.message))
  }
}

const cancelOrder = async (orderId) => {
  try {
    const res = await orderApi.cancel(orderId)
    if (res.data.code === 200) {
      alert('订单已取消！')
      loadOrders()
    } else {
      alert('取消失败：' + res.data.message)
    }
  } catch (err) {
    alert('取消失败：' + (err.response?.data?.message || err.message))
  }
}

const loadOrders = async () => {
  try {
    const res = await orderApi.list(currentUser.value)
    if (res.data.code === 200) {
      orders.value = res.data.data
    }
  } catch (err) {
    console.error('加载订单失败', err)
  }
}

const loadProducts = async () => {
  try {
    const res = await productApi.list()
    if (res.data.code === 200) {
      products.value = res.data.data
    }
  } catch (err) {
    console.error('加载商品失败', err)
  }
}

const getStatusText = (status) => {
  const map = {
    'PENDING': '待支付',
    'PAID': '已支付',
    'CANCELLED': '已取消'
  }
  return map[status] || status
}

const formatDate = (date) => {
  if (!date) return '-'
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}

onMounted(() => {
  currentUser.value = getCurrentUser()
  loadProducts()
  loadOrders()
})

watch(() => router.currentRoute.value.query, (query) => {
  if (query.selectedCoupon) {
    try {
      selectedCoupon.value = JSON.parse(query.selectedCoupon)
    } catch (e) {
      selectedCoupon.value = null
    }
  }
}, { immediate: true })
</script>

<style scoped>
.order-page {
  padding: 0 16px;
}

.page-title {
  font-size: 1.5rem;
  margin-bottom: 24px;
  color: #333;
}

.order-section {
  background: white;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.section-title {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.product-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 12px;
}

.product-item {
  padding: 16px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
}

.product-item:hover {
  border-color: #667eea;
}

.product-item.selected {
  border-color: #667eea;
  background: rgba(102, 126, 234, 0.05);
}

.product-name {
  font-size: 14px;
  color: #333;
  margin-bottom: 8px;
}

.product-price {
  font-size: 18px;
  font-weight: bold;
  color: #ff4757;
}

.product-check {
  position: absolute;
  top: 8px;
  right: 8px;
  width: 24px;
  height: 24px;
  background: #667eea;
  border-radius: 50%;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
}

.amount-section {
  font-size: 14px;
}

.amount-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
}

.amount-row.discount {
  color: #ff4757;
}

.amount-row.total {
  font-size: 16px;
  font-weight: bold;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.amount-row .label {
  color: #666;
}

.amount-row .value {
  color: #333;
}

.coupon-selector {
  padding: 16px;
  border: 2px dashed #ddd;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  justify-content: space-between;
  align-items: center;
  transition: all 0.3s;
}

.coupon-selector:hover {
  border-color: #667eea;
  background: rgba(102, 126, 234, 0.05);
}

.selected-coupon-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.selected-coupon-info .coupon-name {
  color: #333;
}

.selected-coupon-info .coupon-value {
  color: #ff4757;
  font-weight: bold;
}

.selected-coupon-info .change-btn {
  color: #667eea;
  font-size: 12px;
}

.no-coupon {
  width: 100%;
  display: flex;
  justify-content: space-between;
  color: #999;
}

.arrow {
  font-size: 18px;
}

.action-buttons {
  display: flex;
  gap: 12px;
}

.btn-create {
  flex: 1;
  padding: 14px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
}

.btn-create:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.order-card {
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  overflow: hidden;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: #f9f9f9;
  font-size: 13px;
}

.order-id {
  color: #666;
}

.order-status {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.order-status.pending {
  background: #fff3e0;
  color: #ef6c00;
}

.order-status.paid {
  background: #e8f5e9;
  color: #2e7d32;
}

.order-status.cancelled {
  background: #f5f5f5;
  color: #999;
}

.order-body {
  padding: 16px;
  font-size: 14px;
}

.order-row {
  margin-bottom: 8px;
  display: flex;
}

.order-row .label {
  color: #999;
  width: 70px;
}

.order-row .discount {
  color: #ff4757;
}

.order-row .highlight {
  color: #ff4757;
  font-weight: bold;
  font-size: 16px;
}

.order-row.total {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px dashed #eee;
}

.order-actions {
  display: flex;
  gap: 12px;
  padding: 12px 16px;
  border-top: 1px solid #f0f0f0;
}

.btn-pay,
.btn-cancel {
  padding: 8px 24px;
  border-radius: 6px;
  border: none;
  cursor: pointer;
  font-size: 14px;
}

.btn-pay {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.btn-cancel {
  background: #f5f5f5;
  color: #666;
}

.empty-tip {
  text-align: center;
  padding: 40px;
  color: #999;
  font-size: 14px;
}
</style>

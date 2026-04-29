<template>
  <div class="select-coupon-page">
    <div class="page-header">
      <button class="back-btn" @click="goBack">‹ 返回</button>
      <h2 class="page-title">选择优惠券</h2>
    </div>

    <div class="order-summary">
      <div class="summary-row">
        <span class="label">订单金额：</span>
        <span class="value">¥{{ totalAmount }}</span>
      </div>
      <div class="summary-row">
        <span class="label">商品：</span>
        <span class="value">{{ productNames }}</span>
      </div>
    </div>

    <div class="coupon-list">
      <div
        v-for="item in applicableCoupons"
        :key="item.userCoupon.id"
        class="coupon-item"
        :class="{ selected: selectedId === item.userCoupon.id }"
        @click="selectCoupon(item)"
      >
        <div class="coupon-left" :class="getCouponTypeClass(item.template?.type)">
          <div class="coupon-value">
            <template v-if="item.discountAmount">
              <span class="amount">-¥{{ item.discountAmount }}</span>
            </template>
            <template v-else-if="item.template?.discountAmount">
              <span class="amount">-¥{{ item.template.discountAmount }}</span>
            </template>
            <template v-else-if="item.template?.discountRate">
              <span class="amount">{{ Math.round(item.template.discountRate * 10) }}折</span>
            </template>
          </div>
          <div class="coupon-type-tag">{{ getTypeText(item.template?.type) }}</div>
        </div>
        <div class="coupon-right">
          <div class="coupon-name">{{ item.template?.name }}</div>
          <div class="coupon-info">
            <div class="info-row">
              <span class="label">使用门槛：</span>
              <span>{{ item.template?.minOrderAmount > 0 ? '满' + item.template.minOrderAmount : '无门槛' }}</span>
            </div>
            <div class="info-row">
              <span class="label">有效期：</span>
              <span>{{ formatDate(item.template?.validStartTime) }} ~ {{ formatDate(item.template?.validEndTime) }}</span>
            </div>
          </div>
        </div>
        <div class="coupon-check" v-if="selectedId === item.userCoupon.id">
          <span>✓</span>
        </div>
      </div>

      <div class="coupon-item no-use" @click="selectNoCoupon">
        <div class="no-use-content">
          <span class="icon">✕</span>
          <span>不使用优惠券</span>
        </div>
        <div class="coupon-check" v-if="selectedId === null">
          <span>✓</span>
        </div>
      </div>
    </div>

    <div v-if="applicableCoupons.length === 0" class="empty-tip">
      暂无可用优惠券
    </div>

    <div class="bottom-action">
      <button class="confirm-btn" @click="confirmSelection">
        确定选择
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { orderApi, getCurrentUser } from '../api'

const router = useRouter()
const route = useRoute()

const totalAmount = ref(0)
const productIds = ref([])
const selectedId = ref(null)
const selectedCoupon = ref(null)
const applicableCoupons = ref([])
const currentUser = ref(getCurrentUser())

const productNames = computed(() => {
  const nameMap = {
    'product_a': '商品A',
    'product_b': '商品B',
    'product_c': '商品C'
  }
  return productIds.value.map(id => nameMap[id] || id).join(', ')
})

const getTypeText = (type) => {
  const map = {
    'FULL_REDUCTION': '满减券',
    'DISCOUNT': '折扣券',
    'SPECIFIED_PRODUCT': '指定商品券',
    'TIME_LIMITED': '限时券',
    'USER_LEVEL': '等级券'
  }
  return map[type] || type
}

const getCouponTypeClass = (type) => {
  const map = {
    'FULL_REDUCTION': 'type-full',
    'DISCOUNT': 'type-discount',
    'SPECIFIED_PRODUCT': 'type-specified',
    'TIME_LIMITED': 'type-time',
    'USER_LEVEL': 'type-level'
  }
  return map[type] || ''
}

const formatDate = (date) => {
  if (!date) return '-'
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

const loadApplicableCoupons = async () => {
  try {
    const res = await orderApi.applicableCoupons(
      currentUser.value,
      totalAmount.value,
      productIds.value
    )
    if (res.data.code === 200) {
      applicableCoupons.value = res.data.data
    }
  } catch (err) {
    console.error('加载可用优惠券失败', err)
  }
}

const selectCoupon = (item) => {
  selectedId.value = item.userCoupon.id
  selectedCoupon.value = item
}

const selectNoCoupon = () => {
  selectedId.value = null
  selectedCoupon.value = null
}

const confirmSelection = () => {
  if (selectedCoupon.value) {
    router.push({
      path: '/order',
      query: {
        selectedCoupon: JSON.stringify(selectedCoupon.value)
      }
    })
  } else {
    router.push({
      path: '/order',
      query: {}
    })
  }
}

const goBack = () => {
  router.back()
}

onMounted(() => {
  const query = route.query
  if (query.totalAmount) {
    totalAmount.value = parseFloat(query.totalAmount)
  }
  if (query.productIds) {
    productIds.value = query.productIds.split(',')
  }
  loadApplicableCoupons()
})
</script>

<style scoped>
.select-coupon-page {
  padding: 0 16px 80px;
}

.page-header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  position: relative;
}

.back-btn {
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  font-size: 24px;
  color: #667eea;
  cursor: pointer;
}

.page-title {
  width: 100%;
  text-align: center;
  font-size: 1.25rem;
  color: #333;
}

.order-summary {
  background: white;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.summary-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 14px;
}

.summary-row .label {
  color: #666;
}

.summary-row .value {
  color: #333;
}

.coupon-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.coupon-item {
  display: flex;
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  position: relative;
  cursor: pointer;
  border: 2px solid transparent;
  transition: all 0.3s;
}

.coupon-item.selected {
  border-color: #667eea;
}

.coupon-left {
  width: 100px;
  padding: 16px 12px;
  color: white;
  text-align: center;
  position: relative;
}

.coupon-left::after {
  content: '';
  position: absolute;
  right: -6px;
  top: 50%;
  transform: translateY(-50%);
  width: 12px;
  height: 12px;
  background: #f5f5f5;
  border-radius: 50%;
}

.coupon-left.type-full {
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a6f 100%);
}

.coupon-left.type-discount {
  background: linear-gradient(135deg, #4ecdc4 0%, #44a08d 100%);
}

.coupon-left.type-specified {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.coupon-left.type-time {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
}

.coupon-left.type-level {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.amount {
  display: block;
  font-size: 24px;
  font-weight: bold;
  line-height: 1.2;
}

.coupon-type-tag {
  display: block;
  font-size: 11px;
  opacity: 0.9;
  margin-top: 6px;
}

.coupon-right {
  flex: 1;
  padding: 16px;
}

.coupon-name {
  font-size: 15px;
  font-weight: 500;
  color: #333;
  margin-bottom: 8px;
}

.coupon-info {
  font-size: 12px;
  color: #999;
}

.info-row {
  margin-bottom: 4px;
}

.coupon-check {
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

.no-use {
  padding: 16px;
  align-items: center;
  justify-content: space-between;
}

.no-use-content {
  display: flex;
  align-items: center;
  gap: 12px;
}

.no-use-content .icon {
  width: 32px;
  height: 32px;
  background: #f0f0f0;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  font-size: 16px;
}

.empty-tip {
  text-align: center;
  padding: 40px;
  color: #999;
  font-size: 14px;
}

.bottom-action {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 16px 20px;
  background: white;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.08);
}

.confirm-btn {
  width: 100%;
  padding: 14px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
}
</style>

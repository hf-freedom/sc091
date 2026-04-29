<template>
  <div class="my-coupons-page">
    <h2 class="page-title">我的优惠券</h2>

    <div class="tab-bar">
      <button
        class="tab-btn"
        :class="{ active: currentTab === 'all' }"
        @click="currentTab = 'all'"
      >
        全部
      </button>
      <button
        class="tab-btn"
        :class="{ active: currentTab === 'available' }"
        @click="currentTab = 'available'"
      >
        未使用
      </button>
      <button
        class="tab-btn"
        :class="{ active: currentTab === 'frozen' }"
        @click="currentTab = 'frozen'"
      >
        冻结中
      </button>
      <button
        class="tab-btn"
        :class="{ active: currentTab === 'used' }"
        @click="currentTab = 'used'"
      >
        已使用
      </button>
      <button
        class="tab-btn"
        :class="{ active: currentTab === 'expired' }"
        @click="currentTab = 'expired'"
      >
        已过期
      </button>
    </div>

    <div class="coupon-list">
      <div
        v-for="item in filteredCoupons"
        :key="item.userCoupon.id"
        class="coupon-item"
        :class="'status-' + item.userCoupon.status.toLowerCase()"
      >
        <div class="coupon-left" :class="getCouponTypeClass(item.template?.type)">
          <div class="coupon-value">
            <template v-if="item.template?.discountAmount">
              <span class="amount">¥{{ item.template.discountAmount }}</span>
            </template>
            <template v-else-if="item.template?.discountRate">
              <span class="amount">{{ Math.round(item.template.discountRate * 10) }}折</span>
            </template>
          </div>
          <div class="coupon-type-tag">{{ getTypeText(item.template?.type) }}</div>
        </div>
        <div class="coupon-right">
          <div class="coupon-name">{{ item.template?.name }}</div>
          <div class="coupon-status">
            <span :class="getStatusClass(item.userCoupon.status)">{{ getStatusText(item.userCoupon.status) }}</span>
          </div>
          <div class="coupon-detail">
            <div class="detail-row">
              <span class="label">使用门槛：</span>
              <span>{{ item.template?.minOrderAmount > 0 ? '满' + item.template.minOrderAmount : '无门槛' }}</span>
            </div>
            <div class="detail-row">
              <span class="label">有效期：</span>
              <span>{{ formatDate(item.template?.validStartTime) }} ~ {{ formatDate(item.template?.validEndTime) }}</span>
            </div>
            <div class="detail-row" v-if="item.userCoupon.frozenOrderId">
              <span class="label">冻结订单：</span>
              <span>{{ item.userCoupon.frozenOrderId }}</span>
            </div>
            <div class="detail-row" v-if="item.userCoupon.usedOrderId">
              <span class="label">使用订单：</span>
              <span>{{ item.userCoupon.usedOrderId }}</span>
            </div>
            <div class="detail-row">
              <span class="label">领取时间：</span>
              <span>{{ formatDate(item.userCoupon.receiveTime) }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="filteredCoupons.length === 0" class="empty-tip">
      暂无{{ currentTab === 'all' ? '' : getTabText(currentTab) }}优惠券
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { userCouponApi, getCurrentUser } from '../api'

const coupons = ref([])
const currentTab = ref('all')
const currentUser = ref(getCurrentUser())

const loadCoupons = async () => {
  try {
    const res = await userCouponApi.list(currentUser.value)
    if (res.data.code === 200) {
      coupons.value = res.data.data
    }
  } catch (err) {
    console.error('加载我的优惠券失败', err)
  }
}

const filteredCoupons = computed(() => {
  if (currentTab.value === 'all') {
    return coupons.value
  }
  const statusMap = {
    'available': 'AVAILABLE',
    'frozen': 'FROZEN',
    'used': 'USED',
    'expired': 'EXPIRED'
  }
  return coupons.value.filter(c => c.userCoupon.status === statusMap[currentTab.value])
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

const getStatusText = (status) => {
  const map = {
    'AVAILABLE': '未使用',
    'FROZEN': '冻结中',
    'USED': '已使用',
    'EXPIRED': '已过期'
  }
  return map[status] || status
}

const getStatusClass = (status) => {
  const map = {
    'AVAILABLE': 'status-available',
    'FROZEN': 'status-frozen',
    'USED': 'status-used',
    'EXPIRED': 'status-expired'
  }
  return map[status] || ''
}

const getTabText = (tab) => {
  const map = {
    'available': '未使用',
    'frozen': '冻结中',
    'used': '已使用',
    'expired': '已过期'
  }
  return map[tab] || ''
}

const formatDate = (date) => {
  if (!date) return '-'
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}

onMounted(() => {
  currentUser.value = getCurrentUser()
  loadCoupons()
})
</script>

<style scoped>
.my-coupons-page {
  padding: 0 16px;
}

.page-title {
  font-size: 1.5rem;
  margin-bottom: 24px;
  color: #333;
}

.tab-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
  flex-wrap: wrap;
}

.tab-btn {
  padding: 8px 20px;
  border: 1px solid #ddd;
  background: white;
  border-radius: 20px;
  cursor: pointer;
  font-size: 14px;
  color: #666;
  transition: all 0.3s;
}

.tab-btn:hover {
  border-color: #667eea;
  color: #667eea;
}

.tab-btn.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-color: transparent;
}

.coupon-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.coupon-item {
  display: flex;
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.coupon-item.status-used,
.coupon-item.status-expired {
  opacity: 0.7;
}

.coupon-left {
  width: 120px;
  padding: 20px 16px;
  color: white;
  text-align: center;
  position: relative;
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

.amount {
  display: block;
  font-size: 32px;
  font-weight: bold;
  line-height: 1.2;
}

.coupon-type-tag {
  display: block;
  font-size: 12px;
  opacity: 0.9;
  margin-top: 8px;
}

.coupon-right {
  flex: 1;
  padding: 16px 24px;
  position: relative;
}

.coupon-name {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  margin-bottom: 8px;
}

.coupon-status {
  position: absolute;
  top: 16px;
  right: 24px;
}

.coupon-status span {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
}

.status-available {
  background: #e8f5e9;
  color: #2e7d32;
}

.status-frozen {
  background: #fff3e0;
  color: #ef6c00;
}

.status-used {
  background: #e3f2fd;
  color: #1565c0;
}

.status-expired {
  background: #ffebee;
  color: #c62828;
}

.coupon-detail {
  font-size: 13px;
  color: #666;
}

.detail-row {
  margin-bottom: 4px;
}

.detail-row .label {
  color: #999;
}

.empty-tip {
  text-align: center;
  padding: 60px;
  color: #999;
  font-size: 16px;
}
</style>

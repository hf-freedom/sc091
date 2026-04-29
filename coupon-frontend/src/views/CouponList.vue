<template>
  <div class="coupon-list-page">
    <h2 class="page-title">优惠券列表</h2>
    <div class="coupon-grid">
      <div
        v-for="template in templates"
        :key="template.id"
        class="coupon-card"
      >
        <div class="coupon-header" :class="getCouponTypeClass(template.type)">
          <span class="coupon-type">{{ getTypeText(template.type) }}</span>
          <span class="coupon-name">{{ template.name }}</span>
        </div>
        <div class="coupon-body">
          <div class="coupon-value">
            <template v-if="template.discountAmount">
              <span class="amount">¥{{ template.discountAmount }}</span>
              <span class="condition">满{{ template.minOrderAmount }}可用</span>
            </template>
            <template v-else-if="template.discountRate">
              <span class="amount">{{ Math.round(template.discountRate * 10) }}折</span>
              <span class="condition" v-if="template.minOrderAmount > 0">满{{ template.minOrderAmount }}可用</span>
            </template>
          </div>
          <div class="coupon-info">
            <div class="info-item">
              <span class="label">库存：</span>
              <span>{{ template.remainingStock }} / {{ template.totalStock }}</span>
            </div>
            <div class="info-item">
              <span class="label">限领：</span>
              <span>每人{{ template.perUserLimit }}张</span>
            </div>
            <div class="info-item">
              <span class="label">等级：</span>
              <span>需要等级{{ template.requiredUserLevel }}</span>
            </div>
            <div class="info-item" v-if="template.applicableProductIds && template.applicableProductIds.length">
              <span class="label">适用：</span>
              <span>{{ template.applicableProductIds.join(', ') }}</span>
            </div>
          </div>
        </div>
        <div class="coupon-footer">
          <button
            class="receive-btn"
            :disabled="template.remainingStock <= 0"
            @click="receiveCoupon(template.id)"
          >
            {{ template.remainingStock > 0 ? '立即领取' : '已抢完' }}
          </button>
        </div>
      </div>
    </div>
    <div v-if="templates.length === 0" class="empty-tip">
      暂无优惠券
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { templateApi, userCouponApi, getCurrentUser } from '../api'

const templates = ref([])
const currentUser = ref(getCurrentUser())

const loadTemplates = async () => {
  try {
    const res = await templateApi.list()
    if (res.data.code === 200) {
      templates.value = res.data.data
    }
  } catch (err) {
    console.error('加载优惠券列表失败', err)
  }
}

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

const receiveCoupon = async (templateId) => {
  try {
    const res = await userCouponApi.receive(currentUser.value, templateId)
    if (res.data.code === 200) {
      alert('领取成功！')
      loadTemplates()
    } else {
      alert('领取失败：' + res.data.message)
    }
  } catch (err) {
    alert('领取失败：' + (err.response?.data?.message || err.message))
  }
}

onMounted(() => {
  currentUser.value = getCurrentUser()
  loadTemplates()
})
</script>

<style scoped>
.coupon-list-page {
  padding: 0 16px;
}

.page-title {
  font-size: 1.5rem;
  margin-bottom: 24px;
  color: #333;
}

.coupon-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 24px;
}

.coupon-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  transition: transform 0.3s, box-shadow 0.3s;
}

.coupon-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.12);
}

.coupon-header {
  padding: 16px 20px;
  color: white;
}

.coupon-header.type-full {
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a6f 100%);
}

.coupon-header.type-discount {
  background: linear-gradient(135deg, #4ecdc4 0%, #44a08d 100%);
}

.coupon-header.type-specified {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.coupon-header.type-time {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
}

.coupon-header.type-level {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.coupon-type {
  display: inline-block;
  background: rgba(255, 255, 255, 0.25);
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  margin-bottom: 8px;
}

.coupon-name {
  display: block;
  font-size: 16px;
  font-weight: 500;
}

.coupon-body {
  padding: 20px;
}

.coupon-value {
  text-align: center;
  padding: 16px 0;
  border-bottom: 1px dashed #eee;
  margin-bottom: 16px;
}

.amount {
  display: block;
  font-size: 36px;
  font-weight: bold;
  color: #ff4757;
}

.condition {
  display: block;
  font-size: 14px;
  color: #999;
  margin-top: 8px;
}

.coupon-info {
  font-size: 13px;
  color: #666;
}

.info-item {
  margin-bottom: 6px;
}

.info-item .label {
  color: #999;
}

.coupon-footer {
  padding: 16px 20px;
  border-top: 1px solid #f0f0f0;
  text-align: center;
}

.receive-btn {
  width: 100%;
  padding: 12px 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: opacity 0.3s;
}

.receive-btn:hover:not(:disabled) {
  opacity: 0.9;
}

.receive-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.empty-tip {
  text-align: center;
  padding: 60px;
  color: #999;
  font-size: 16px;
}
</style>

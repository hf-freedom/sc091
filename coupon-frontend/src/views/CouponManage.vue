<template>
  <div class="manage-page">
    <div class="page-header">
      <h2 class="page-title">优惠券管理</h2>
      <div class="header-buttons">
        <button class="btn-scan" @click="triggerExpireScan" :disabled="triggeringTask">
          {{ triggeringTask ? '扫描中...' : '🔄 扫描过期优惠券' }}
        </button>
        <button class="btn-create" @click="showCreateForm = true">
          + 新增优惠券
        </button>
      </div>
    </div>

    <div class="template-list" v-if="templates.length > 0">
      <div v-for="template in templates" :key="template.id" class="template-card">
        <div class="template-header" :class="getCouponTypeClass(template.type)">
          <span class="template-type">{{ getTypeText(template.type) }}</span>
          <span class="template-name">{{ template.name }}</span>
          <span class="status-badge" :class="template.isActive ? 'active' : 'inactive'">
            {{ template.isActive ? '启用' : '停用' }}
          </span>
        </div>
        <div class="template-body">
          <div class="template-row">
            <span class="label">优惠值：</span>
            <span class="value">
              <template v-if="template.discountAmount">
                满{{ template.minOrderAmount }}减{{ template.discountAmount }}
              </template>
              <template v-else-if="template.discountRate">
                {{ Math.round(template.discountRate * 10) }}折
                <template v-if="template.minOrderAmount > 0">
                  (满{{ template.minOrderAmount }})
                </template>
              </template>
            </span>
          </div>
          <div class="template-row">
            <span class="label">库存：</span>
            <span>剩余 {{ template.remainingStock }} / 总量 {{ template.totalStock }}</span>
          </div>
          <div class="template-row">
            <span class="label">限领：</span>
            <span>每人 {{ template.perUserLimit }} 张</span>
          </div>
          <div class="template-row">
            <span class="label">用户等级：</span>
            <span>需要等级 {{ template.requiredUserLevel }}</span>
          </div>
          <div class="template-row" v-if="template.applicableProductIds && template.applicableProductIds.length">
            <span class="label">适用商品：</span>
            <span>{{ getProductNames(template.applicableProductIds) }}</span>
          </div>
          <div class="template-row" v-else>
            <span class="label">适用商品：</span>
            <span class="all-products">全场通用</span>
          </div>
          <div class="template-row" v-if="template.mutuallyExclusiveTypes && template.mutuallyExclusiveTypes.length">
            <span class="label">互斥类型：</span>
            <span>{{ template.mutuallyExclusiveTypes.map(t => getTypeText(t)).join(', ') }}</span>
          </div>
          <div class="template-row">
            <span class="label">有效期：</span>
            <span>{{ formatDate(template.validStartTime) }} ~ {{ formatDate(template.validEndTime) }}</span>
          </div>
        </div>
      </div>
    </div>

    <div v-else class="empty-tip">
      暂无优惠券模板
    </div>

    <div v-if="showCreateForm" class="modal-overlay" @click.self="showCreateForm = false">
      <div class="modal-content">
        <div class="modal-header">
          <h3>新增优惠券</h3>
          <button class="btn-close" @click="showCreateForm = false">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label class="form-label">优惠券名称 <span class="required">*</span></label>
            <input
              type="text"
              class="form-input"
              v-model="form.name"
              placeholder="请输入优惠券名称"
            />
          </div>

          <div class="form-row">
            <div class="form-group half">
              <label class="form-label">优惠券类型 <span class="required">*</span></label>
              <select class="form-select" v-model="form.type">
                <option value="FULL_REDUCTION">满减券</option>
                <option value="DISCOUNT">折扣券</option>
                <option value="SPECIFIED_PRODUCT">指定商品券</option>
                <option value="TIME_LIMITED">限时券</option>
                <option value="USER_LEVEL">用户等级券</option>
              </select>
            </div>

            <div class="form-group half">
              <label class="form-label">需要用户等级</label>
              <select class="form-select" v-model="form.requiredUserLevel">
                <option :value="1">等级1</option>
                <option :value="2">等级2</option>
                <option :value="3">等级3</option>
              </select>
            </div>
          </div>

          <div class="form-group">
            <label class="form-label">优惠设置</label>
            <div class="discount-options">
              <template v-if="form.type === 'DISCOUNT'">
                <div class="discount-input-group">
                  <input
                    type="number"
                    class="form-input small"
                    v-model="discountInput"
                    placeholder="如：8表示8折"
                    min="1"
                    max="9.9"
                    step="0.1"
                  />
                  <span class="unit">折</span>
                </div>
              </template>
              <template v-else>
                <div class="discount-input-group">
                  <span class="unit">满</span>
                  <input
                    type="number"
                    class="form-input small"
                    v-model.number="form.minOrderAmount"
                    placeholder="0"
                    min="0"
                  />
                  <span class="unit">元减</span>
                  <input
                    type="number"
                    class="form-input small"
                    v-model.number="discountAmountInput"
                    placeholder="0"
                    min="0"
                  />
                  <span class="unit">元</span>
                </div>
              </template>
            </div>
          </div>

          <div class="form-row">
            <div class="form-group half">
              <label class="form-label">总库存 <span class="required">*</span></label>
              <input
                type="number"
                class="form-input"
                v-model.number="form.totalStock"
                placeholder="请输入总库存"
                min="1"
              />
            </div>
            <div class="form-group half">
              <label class="form-label">每人限领 <span class="required">*</span></label>
              <input
                type="number"
                class="form-input"
                v-model.number="form.perUserLimit"
                placeholder="请输入每人限领数量"
                min="1"
              />
            </div>
          </div>

          <div class="form-row">
            <div class="form-group half">
              <label class="form-label">有效期开始 <span class="required">*</span></label>
              <input
                type="datetime-local"
                class="form-input"
                v-model="form.validStartTimeStr"
              />
            </div>
            <div class="form-group half">
              <label class="form-label">有效期结束 <span class="required">*</span></label>
              <input
                type="datetime-local"
                class="form-input"
                v-model="form.validEndTimeStr"
              />
            </div>
          </div>

          <div class="form-group">
            <label class="form-label">适用商品范围</label>
            <div class="product-select-section">
              <div class="select-all-option">
                <label class="checkbox-label">
                  <input type="checkbox" v-model="selectAllProducts" @change="onSelectAllChange" />
                  <span>全场通用</span>
                </label>
              </div>
              <div class="product-grid" v-if="!selectAllProducts">
                <div
                  v-for="product in products"
                  :key="product.id"
                  class="product-checkbox"
                  :class="{ selected: form.applicableProductIds.includes(product.id) }"
                  @click="toggleProduct(product.id)"
                >
                  <div class="check-icon" v-if="form.applicableProductIds.includes(product.id)">✓</div>
                  <div class="product-info">
                    <div class="product-name">{{ product.name }}</div>
                    <div class="product-meta">
                      <span class="product-price">¥{{ product.price }}</span>
                      <span class="product-category">{{ product.category }}</span>
                    </div>
                  </div>
                </div>
              </div>
              <div class="selected-info" v-if="!selectAllProducts && form.applicableProductIds.length > 0">
                已选择 {{ form.applicableProductIds.length }} 件商品
              </div>
            </div>
          </div>

          <div class="form-group">
            <label class="form-label">互斥规则（选择后与哪些类型的优惠券不能同时使用）</label>
            <div class="mutex-options">
              <label
                v-for="type in couponTypes"
                :key="type.value"
                class="checkbox-label"
              >
                <input
                  type="checkbox"
                  :value="type.value"
                  v-model="form.mutuallyExclusiveTypes"
                />
                <span>{{ type.label }}</span>
              </label>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn-cancel" @click="showCreateForm = false">取消</button>
          <button class="btn-confirm" @click="submitForm" :disabled="submitting">
            {{ submitting ? '创建中...' : '确认创建' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { templateApi, productApi, taskApi } from '../api'

const templates = ref([])
const products = ref([])
const showCreateForm = ref(false)
const submitting = ref(false)
const triggeringTask = ref(false)
const selectAllProducts = ref(true)
const discountInput = ref(8)
const discountAmountInput = ref(20)

const couponTypes = [
  { value: 'FULL_REDUCTION', label: '满减券' },
  { value: 'DISCOUNT', label: '折扣券' },
  { value: 'SPECIFIED_PRODUCT', label: '指定商品券' },
  { value: 'TIME_LIMITED', label: '限时券' },
  { value: 'USER_LEVEL', label: '用户等级券' }
]

const form = ref({
  name: '',
  type: 'FULL_REDUCTION',
  totalStock: 100,
  perUserLimit: 1,
  requiredUserLevel: 1,
  minOrderAmount: 100,
  validStartTimeStr: '',
  validEndTimeStr: '',
  applicableProductIds: [],
  mutuallyExclusiveTypes: []
})

const getTypeText = (type) => {
  const map = {
    'FULL_REDUCTION': '满减券',
    'DISCOUNT': '折扣券',
    'SPECIFIED_PRODUCT': '指定商品券',
    'TIME_LIMITED': '限时券',
    'USER_LEVEL': '用户等级券'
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

const getProductNames = (ids) => {
  const names = []
  for (const id of ids) {
    const product = products.value.find(p => p.id === id)
    if (product) {
      names.push(product.name)
    }
  }
  return names.length > 0 ? names.join(', ') : ids.join(', ')
}

const formatDate = (date) => {
  if (!date) return '-'
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}

const formatDateTimeForInput = (date) => {
  const d = new Date(date)
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`
}

const formatDateTimeToString = (datetimeLocalStr) => {
  if (!datetimeLocalStr) return null
  return datetimeLocalStr.replace('T', ' ') + ':00'
}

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

const loadProducts = async () => {
  try {
    const res = await productApi.list()
    if (res.data.code === 200) {
      products.value = res.data.data
    }
  } catch (err) {
    console.error('加载商品列表失败', err)
  }
}

const toggleProduct = (productId) => {
  const index = form.value.applicableProductIds.indexOf(productId)
  if (index > -1) {
    form.value.applicableProductIds.splice(index, 1)
  } else {
    form.value.applicableProductIds.push(productId)
  }
}

const onSelectAllChange = () => {
  if (selectAllProducts.value) {
    form.value.applicableProductIds = []
  }
}

const resetForm = () => {
  const now = new Date()
  const nextMonth = new Date(now.getTime() + 30 * 24 * 60 * 60 * 1000)

  form.value = {
    name: '',
    type: 'FULL_REDUCTION',
    totalStock: 100,
    perUserLimit: 1,
    requiredUserLevel: 1,
    minOrderAmount: 100,
    validStartTimeStr: formatDateTimeForInput(now),
    validEndTimeStr: formatDateTimeForInput(nextMonth),
    applicableProductIds: [],
    mutuallyExclusiveTypes: []
  }
  selectAllProducts.value = true
  discountInput.value = 8
  discountAmountInput.value = 20
}

const submitForm = async () => {
  if (!form.value.name.trim()) {
    alert('请输入优惠券名称')
    return
  }
  if (form.value.totalStock <= 0) {
    alert('总库存必须大于0')
    return
  }
  if (form.value.perUserLimit <= 0) {
    alert('每人限领数量必须大于0')
    return
  }
  if (!form.value.validStartTimeStr || !form.value.validEndTimeStr) {
    alert('请选择有效期')
    return
  }

  const submitData = {
    name: form.value.name,
    type: form.value.type,
    totalStock: form.value.totalStock,
    remainingStock: form.value.totalStock,
    perUserLimit: form.value.perUserLimit,
    requiredUserLevel: form.value.requiredUserLevel,
    minOrderAmount: form.value.type === 'DISCOUNT' ? 0 : form.value.minOrderAmount,
    discountAmount: form.value.type === 'DISCOUNT' ? null : discountAmountInput.value,
    discountRate: form.value.type === 'DISCOUNT' ? (discountInput.value / 10) : null,
    validStartTime: formatDateTimeToString(form.value.validStartTimeStr),
    validEndTime: formatDateTimeToString(form.value.validEndTimeStr),
    applicableProductIds: selectAllProducts.value ? [] : [...form.value.applicableProductIds],
    mutuallyExclusiveTypes: [...form.value.mutuallyExclusiveTypes],
    isActive: true
  }

  submitting.value = true
  try {
    const res = await templateApi.create(submitData)
    if (res.data.code === 200) {
      alert('创建成功！')
      showCreateForm.value = false
      loadTemplates()
    } else {
      alert('创建失败：' + res.data.message)
    }
  } catch (err) {
    alert('创建失败：' + (err.response?.data?.message || err.message))
  } finally {
    submitting.value = false
  }
}

const triggerExpireScan = async () => {
  if (triggeringTask.value) return
  triggeringTask.value = true
  try {
    const res = await taskApi.triggerExpire()
    if (res.data.code === 200) {
      const { expiredCount, releasedCount } = res.data.data
      alert(`扫描完成！\n- 已处理过期优惠券：${expiredCount} 张\n- 已释放冻结超时优惠券：${releasedCount} 张`)
      loadTemplates()
    } else {
      alert('扫描失败：' + res.data.message)
    }
  } catch (err) {
    alert('扫描失败：' + (err.response?.data?.message || err.message))
  } finally {
    triggeringTask.value = false
  }
}

watch(showCreateForm, (val) => {
  if (val) {
    resetForm()
  }
})

onMounted(() => {
  loadTemplates()
  loadProducts()
})
</script>

<style scoped>
.manage-page {
  padding: 0 16px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-title {
  font-size: 1.5rem;
  color: #333;
}

.header-buttons {
  display: flex;
  gap: 12px;
}

.btn-scan {
  padding: 10px 20px;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: opacity 0.3s;
}

.btn-scan:hover:not(:disabled) {
  opacity: 0.9;
}

.btn-scan:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-create {
  padding: 10px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
}

.template-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: 20px;
}

.template-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.template-header {
  padding: 16px 20px;
  color: white;
  display: flex;
  align-items: center;
  gap: 12px;
}

.template-header.type-full {
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a6f 100%);
}

.template-header.type-discount {
  background: linear-gradient(135deg, #4ecdc4 0%, #44a08d 100%);
}

.template-header.type-specified {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.template-header.type-time {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
}

.template-header.type-level {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.template-type {
  background: rgba(255, 255, 255, 0.25);
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.template-name {
  flex: 1;
  font-size: 16px;
  font-weight: 500;
}

.status-badge {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.status-badge.active {
  background: rgba(255, 255, 255, 0.9);
  color: #2e7d32;
}

.status-badge.inactive {
  background: rgba(0, 0, 0, 0.1);
  color: #999;
}

.template-body {
  padding: 16px 20px;
  font-size: 13px;
  color: #666;
}

.template-row {
  margin-bottom: 8px;
  display: flex;
}

.template-row .label {
  color: #999;
  min-width: 80px;
}

.template-row .value {
  color: #333;
  font-weight: 500;
}

.all-products {
  color: #667eea;
  font-weight: 500;
}

.empty-tip {
  text-align: center;
  padding: 60px;
  color: #999;
  font-size: 16px;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 12px;
  width: 90%;
  max-width: 600px;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
}

.modal-header h3 {
  font-size: 18px;
  color: #333;
}

.btn-close {
  background: none;
  border: none;
  font-size: 24px;
  color: #999;
  cursor: pointer;
}

.modal-body {
  padding: 20px;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 20px;
  border-top: 1px solid #f0f0f0;
}

.form-group {
  margin-bottom: 16px;
}

.form-row {
  display: flex;
  gap: 16px;
}

.form-row .form-group.half {
  flex: 1;
}

.form-label {
  display: block;
  font-size: 14px;
  color: #333;
  margin-bottom: 8px;
}

.form-label .required {
  color: #ff4757;
}

.form-input,
.form-select {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  box-sizing: border-box;
}

.form-input:focus,
.form-select:focus {
  outline: none;
  border-color: #667eea;
}

.form-input.small {
  width: 80px;
}

.discount-options {
  display: flex;
  align-items: center;
}

.discount-input-group {
  display: flex;
  align-items: center;
  gap: 8px;
}

.discount-input-group .unit {
  color: #666;
}

.product-select-section {
  border: 1px dashed #ddd;
  border-radius: 8px;
  padding: 12px;
}

.select-all-option {
  margin-bottom: 12px;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 14px;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: 10px;
}

.product-checkbox {
  position: relative;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  padding: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.product-checkbox:hover {
  border-color: #667eea;
}

.product-checkbox.selected {
  border-color: #667eea;
  background: rgba(102, 126, 234, 0.05);
}

.check-icon {
  position: absolute;
  top: 8px;
  right: 8px;
  width: 20px;
  height: 20px;
  background: #667eea;
  border-radius: 50%;
  color: white;
  font-size: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.product-info .product-name {
  font-size: 14px;
  color: #333;
  margin-bottom: 6px;
}

.product-meta {
  display: flex;
  gap: 8px;
  font-size: 12px;
}

.product-price {
  color: #ff4757;
  font-weight: 500;
}

.product-category {
  color: #999;
}

.selected-info {
  margin-top: 12px;
  text-align: center;
  color: #667eea;
  font-size: 13px;
}

.mutex-options {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.btn-cancel,
.btn-confirm {
  padding: 10px 24px;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  border: none;
}

.btn-cancel {
  background: #f5f5f5;
  color: #666;
}

.btn-confirm {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.btn-confirm:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>

import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

export const getCurrentUser = () => {
  return localStorage.getItem('currentUser') || 'user1'
}

export const templateApi = {
  list: () => api.get('/template/list'),
  get: (id) => api.get(`/template/${id}`),
  create: (data) => api.post('/template/create', data)
}

export const userCouponApi = {
  receive: (userId, templateId) =>
    api.post(`/user-coupon/receive?userId=${userId}&templateId=${templateId}`),
  list: (userId) => api.get(`/user-coupon/list?userId=${userId}`),
  available: (userId) => api.get(`/user-coupon/available?userId=${userId}`)
}

export const orderApi = {
  create: (userId, productIds, totalAmount, userCouponId) => {
    const params = new URLSearchParams()
    params.append('userId', userId)
    params.append('totalAmount', totalAmount)
    if (userCouponId) {
      params.append('userCouponId', userCouponId)
    }
    productIds.forEach((id) => params.append('productIds', id))
    return api.post('/order/create', params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
    })
  },
  pay: (orderId) => api.post(`/order/pay?orderId=${orderId}`),
  cancel: (orderId) => api.post(`/order/cancel?orderId=${orderId}`),
  get: (orderId) => api.get(`/order/${orderId}`),
  list: (userId) => api.get(`/order/list?userId=${userId}`),
  applicableCoupons: (userId, totalAmount, productIds) => {
    const params = new URLSearchParams()
    params.append('userId', userId)
    params.append('totalAmount', totalAmount)
    productIds.forEach((id) => params.append('productIds', id))
    return api.post('/order/applicable-coupons', params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
    })
  }
}

export const logApi = {
  getUserLogs: (userId) => api.get(`/log/user/${userId}`),
  getCouponLogs: (userCouponId) => api.get(`/log/coupon/${userCouponId}`)
}

export const productApi = {
  list: () => api.get('/product/list'),
  get: (id) => api.get(`/product/${id}`),
  categories: () => api.get('/product/categories')
}

export const taskApi = {
  triggerExpire: () => api.post('/task/expire'),
  triggerReleaseFrozen: () => api.post('/task/release-frozen')
}

export default api

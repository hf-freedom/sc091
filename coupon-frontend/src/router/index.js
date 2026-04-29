import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'CouponList',
    component: () => import('../views/CouponList.vue')
  },
  {
    path: '/my-coupons',
    name: 'MyCoupons',
    component: () => import('../views/MyCoupons.vue')
  },
  {
    path: '/order',
    name: 'Order',
    component: () => import('../views/Order.vue')
  },
  {
    path: '/select-coupon',
    name: 'SelectCoupon',
    component: () => import('../views/SelectCoupon.vue')
  },
  {
    path: '/manage',
    name: 'CouponManage',
    component: () => import('../views/CouponManage.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router

package com.coupon.service;

import com.coupon.entity.CouponTemplate;
import com.coupon.entity.Order;
import com.coupon.entity.UserCoupon;
import com.coupon.enums.CouponStatus;
import com.coupon.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    @Autowired
    private CouponUsageService couponUsageService;

    @Autowired
    private CouponTemplateService templateService;

    private final DataStore dataStore = DataStore.getInstance();

    public String createOrder(String userId, List<String> productIds, BigDecimal totalAmount, String userCouponId) {
        String orderId = UUID.randomUUID().toString().replace("-", "");
        Order order = new Order();
        order.setId(orderId);
        order.setUserId(userId);
        order.setProductIds(productIds);
        order.setTotalAmount(totalAmount);
        order.setStatus("PENDING");
        order.setCreateTime(LocalDateTime.now());
        order.setPayableAmount(totalAmount);

        if (userCouponId != null && !userCouponId.isEmpty()) {
            String result = couponUsageService.freezeCoupon(userCouponId, orderId, userId, totalAmount, productIds);
            if (!"SUCCESS".equals(result)) {
                return result;
            }

            BigDecimal discount = couponUsageService.calculateDiscount(userCouponId, totalAmount);
            order.setUserCouponId(userCouponId);
            order.setDiscountAmount(discount);
            order.setPayableAmount(totalAmount.subtract(discount));
            if (order.getPayableAmount().compareTo(BigDecimal.ZERO) < 0) {
                order.setPayableAmount(BigDecimal.ZERO);
            }
        }

        dataStore.getOrders().put(orderId, order);
        return "SUCCESS:" + orderId;
    }

    public String payOrder(String orderId) {
        Order order = dataStore.getOrders().get(orderId);
        if (order == null) {
            return "订单不存在";
        }
        if (!"PENDING".equals(order.getStatus())) {
            return "订单状态不正确";
        }

        if (order.getUserCouponId() != null) {
            String result = couponUsageService.useCoupon(order.getUserCouponId(), orderId);
            if (!"SUCCESS".equals(result)) {
                return result;
            }
        }

        order.setStatus("PAID");
        order.setPayTime(LocalDateTime.now());
        return "SUCCESS";
    }

    public String cancelOrder(String orderId) {
        Order order = dataStore.getOrders().get(orderId);
        if (order == null) {
            return "订单不存在";
        }

        if ("PAID".equals(order.getStatus())) {
            return "已支付订单无法取消";
        }

        if (order.getUserCouponId() != null) {
            couponUsageService.unfreezeCoupon(order.getUserCouponId(), orderId, "订单取消，优惠券解冻");
        }

        order.setStatus("CANCELLED");
        order.setCancelTime(LocalDateTime.now());
        return "SUCCESS";
    }

    public Order getOrder(String orderId) {
        return dataStore.getOrders().get(orderId);
    }

    public List<Order> getUserOrders(String userId) {
        List<Order> result = new ArrayList<>();
        for (Order order : dataStore.getOrders().values()) {
            if (userId.equals(order.getUserId())) {
                result.add(order);
            }
        }
        result.sort((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()));
        return result;
    }

    public List<UserCoupon> getApplicableCouponsForOrder(String userId, BigDecimal totalAmount, List<String> productIds) {
        List<UserCoupon> available = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (UserCoupon coupon : dataStore.getUserCoupons().values()) {
            if (userId.equals(coupon.getUserId())
                    && coupon.getStatus() == CouponStatus.AVAILABLE
                    && (coupon.getExpireTime() == null || now.isBefore(coupon.getExpireTime()))) {

                CouponTemplate template = templateService.getTemplate(coupon.getTemplateId());
                if (template == null) continue;

                if (template.getMinOrderAmount() != null
                        && totalAmount.compareTo(template.getMinOrderAmount()) < 0) {
                    continue;
                }

                if (template.getApplicableProductIds() != null && !template.getApplicableProductIds().isEmpty()) {
                    boolean hasMatch = false;
                    for (String pid : productIds) {
                        if (template.getApplicableProductIds().contains(pid)) {
                            hasMatch = true;
                            break;
                        }
                    }
                    if (!hasMatch) continue;
                }

                available.add(coupon);
            }
        }
        return available;
    }
}

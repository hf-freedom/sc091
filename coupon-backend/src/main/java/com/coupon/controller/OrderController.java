package com.coupon.controller;

import com.coupon.common.Result;
import com.coupon.entity.CouponTemplate;
import com.coupon.entity.Order;
import com.coupon.entity.UserCoupon;
import com.coupon.service.CouponTemplateService;
import com.coupon.service.CouponUsageService;
import com.coupon.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private CouponUsageService couponUsageService;

    @Autowired
    private CouponTemplateService templateService;

    @PostMapping("/create")
    public Result<Map<String, Object>> createOrder(
            @RequestParam String userId,
            @RequestParam List<String> productIds,
            @RequestParam BigDecimal totalAmount,
            @RequestParam(required = false) String userCouponId) {
        String result = orderService.createOrder(userId, productIds, totalAmount, userCouponId);
        if (result.startsWith("SUCCESS:")) {
            String orderId = result.substring("SUCCESS:".length());
            Order order = orderService.getOrder(orderId);
            Map<String, Object> data = new HashMap<>();
            data.put("orderId", orderId);
            data.put("order", order);
            return Result.success(data);
        }
        return Result.error(result);
    }

    @PostMapping("/pay")
    public Result<String> payOrder(@RequestParam String orderId) {
        String result = orderService.payOrder(orderId);
        if ("SUCCESS".equals(result)) {
            return Result.success("支付成功");
        }
        return Result.error(result);
    }

    @PostMapping("/cancel")
    public Result<String> cancelOrder(@RequestParam String orderId) {
        String result = orderService.cancelOrder(orderId);
        if ("SUCCESS".equals(result)) {
            return Result.success("订单已取消");
        }
        return Result.error(result);
    }

    @GetMapping("/{orderId}")
    public Result<Order> getOrder(@PathVariable String orderId) {
        Order order = orderService.getOrder(orderId);
        if (order == null) {
            return Result.error("订单不存在");
        }
        return Result.success(order);
    }

    @GetMapping("/list")
    public Result<List<Order>> listUserOrders(@RequestParam String userId) {
        List<Order> orders = orderService.getUserOrders(userId);
        return Result.success(orders);
    }

    @PostMapping("/applicable-coupons")
    public Result<List<Map<String, Object>>> getApplicableCoupons(
            @RequestParam String userId,
            @RequestParam BigDecimal totalAmount,
            @RequestParam List<String> productIds) {
        List<UserCoupon> coupons = orderService.getApplicableCouponsForOrder(userId, totalAmount, productIds);
        List<Map<String, Object>> result = new ArrayList<>();
        for (UserCoupon coupon : coupons) {
            Map<String, Object> map = new HashMap<>();
            map.put("userCoupon", coupon);
            CouponTemplate template = templateService.getTemplate(coupon.getTemplateId());
            map.put("template", template);
            if (template != null) {
                BigDecimal discount = couponUsageService.calculateDiscount(coupon.getId(), totalAmount);
                map.put("discountAmount", discount);
            }
            result.add(map);
        }
        return Result.success(result);
    }
}

package com.coupon.store;

import com.coupon.entity.CouponTemplate;
import com.coupon.entity.CouponUsageLog;
import com.coupon.entity.Order;
import com.coupon.entity.Product;
import com.coupon.entity.UserCoupon;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DataStore {
    private static final DataStore INSTANCE = new DataStore();

    private final Map<String, CouponTemplate> couponTemplates = new ConcurrentHashMap<>();
    private final Map<String, UserCoupon> userCoupons = new ConcurrentHashMap<>();
    private final Map<String, CouponUsageLog> usageLogs = new ConcurrentHashMap<>();
    private final Map<String, Order> orders = new ConcurrentHashMap<>();
    private final Map<String, Integer> userLevels = new ConcurrentHashMap<>();
    private final Map<String, Product> products = new ConcurrentHashMap<>();

    private DataStore() {
        userLevels.put("user1", 1);
        userLevels.put("user2", 2);
        userLevels.put("user3", 3);

        Product p1 = new Product();
        p1.setId("product_a");
        p1.setName("商品A");
        p1.setPrice(new BigDecimal("100"));
        p1.setCategory("电子产品");
        products.put(p1.getId(), p1);

        Product p2 = new Product();
        p2.setId("product_b");
        p2.setName("商品B");
        p2.setPrice(new BigDecimal("150"));
        p2.setCategory("服装");
        products.put(p2.getId(), p2);

        Product p3 = new Product();
        p3.setId("product_c");
        p3.setName("商品C");
        p3.setPrice(new BigDecimal("200"));
        p3.setCategory("食品");
        products.put(p3.getId(), p3);

        Product p4 = new Product();
        p4.setId("product_d");
        p4.setName("商品D");
        p4.setPrice(new BigDecimal("300"));
        p4.setCategory("电子产品");
        products.put(p4.getId(), p4);

        Product p5 = new Product();
        p5.setId("product_e");
        p5.setName("商品E");
        p5.setPrice(new BigDecimal("50"));
        p5.setCategory("日用品");
        products.put(p5.getId(), p5);
    }

    public static DataStore getInstance() {
        return INSTANCE;
    }

    public Map<String, CouponTemplate> getCouponTemplates() {
        return couponTemplates;
    }

    public Map<String, UserCoupon> getUserCoupons() {
        return userCoupons;
    }

    public Map<String, CouponUsageLog> getUsageLogs() {
        return usageLogs;
    }

    public Map<String, Order> getOrders() {
        return orders;
    }

    public Map<String, Integer> getUserLevels() {
        return userLevels;
    }

    public Map<String, Product> getProducts() {
        return products;
    }
}

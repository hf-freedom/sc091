package com.coupon.controller;

import com.coupon.common.Result;
import com.coupon.entity.CouponTemplate;
import com.coupon.entity.UserCoupon;
import com.coupon.service.CouponReceiveService;
import com.coupon.service.CouponTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user-coupon")
public class UserCouponController {

    @Autowired
    private CouponReceiveService receiveService;

    @Autowired
    private CouponTemplateService templateService;

    @PostMapping("/receive")
    public Result<String> receiveCoupon(
            @RequestParam String userId,
            @RequestParam String templateId) {
        String result = receiveService.receiveCoupon(userId, templateId);
        if (result.startsWith("SUCCESS:")) {
            return Result.success(result.substring("SUCCESS:".length()));
        }
        return Result.error(result);
    }

    @GetMapping("/list")
    public Result<List<Map<String, Object>>> listUserCoupons(@RequestParam String userId) {
        List<UserCoupon> coupons = receiveService.getUserCoupons(userId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (UserCoupon coupon : coupons) {
            Map<String, Object> map = new HashMap<>();
            map.put("userCoupon", coupon);
            CouponTemplate template = templateService.getTemplate(coupon.getTemplateId());
            map.put("template", template);
            result.add(map);
        }
        return Result.success(result);
    }

    @GetMapping("/available")
    public Result<List<Map<String, Object>>> listAvailableCoupons(@RequestParam String userId) {
        List<UserCoupon> coupons = receiveService.getUserAvailableCoupons(userId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (UserCoupon coupon : coupons) {
            Map<String, Object> map = new HashMap<>();
            map.put("userCoupon", coupon);
            CouponTemplate template = templateService.getTemplate(coupon.getTemplateId());
            map.put("template", template);
            result.add(map);
        }
        return Result.success(result);
    }
}

package com.coupon.controller;

import com.coupon.common.Result;
import com.coupon.entity.CouponUsageLog;
import com.coupon.service.CouponLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/log")
public class LogController {

    @Autowired
    private CouponLogService logService;

    @GetMapping("/user/{userId}")
    public Result<List<CouponUsageLog>> getUserLogs(@PathVariable String userId) {
        List<CouponUsageLog> logs = logService.getLogsByUser(userId);
        return Result.success(logs);
    }

    @GetMapping("/coupon/{userCouponId}")
    public Result<List<CouponUsageLog>> getCouponLogs(@PathVariable String userCouponId) {
        List<CouponUsageLog> logs = logService.getLogsByUserCoupon(userCouponId);
        return Result.success(logs);
    }
}

package com.coupon.entity;

import com.coupon.enums.CouponStatus;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class UserCoupon implements Serializable {
    private String id;
    private String userId;
    private String templateId;
    private CouponStatus status;
    private LocalDateTime receiveTime;
    private LocalDateTime freezeTime;
    private LocalDateTime useTime;
    private LocalDateTime expireTime;
    private String frozenOrderId;
    private String usedOrderId;
}

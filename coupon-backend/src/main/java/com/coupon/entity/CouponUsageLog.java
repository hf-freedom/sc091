package com.coupon.entity;

import com.coupon.enums.CouponActionType;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class CouponUsageLog implements Serializable {
    private String id;
    private String userCouponId;
    private String userId;
    private String templateId;
    private CouponActionType actionType;
    private String orderId;
    private String remark;
    private LocalDateTime createTime;
}

package com.coupon.entity;

import com.coupon.enums.CouponType;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CouponTemplate implements Serializable {
    private String id;
    private String name;
    private CouponType type;
    private Integer totalStock;
    private Integer remainingStock;
    private Integer perUserLimit;
    private LocalDateTime validStartTime;
    private LocalDateTime validEndTime;
    private BigDecimal minOrderAmount;
    private BigDecimal discountAmount;
    private BigDecimal discountRate;
    private List<String> applicableProductIds;
    private Integer requiredUserLevel;
    private List<String> mutuallyExclusiveTypes;
    private LocalDateTime createTime;
    private Boolean isActive;
}

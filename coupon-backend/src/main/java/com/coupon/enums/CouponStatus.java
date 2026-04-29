package com.coupon.enums;

public enum CouponStatus {
    AVAILABLE("未使用"),
    FROZEN("冻结中"),
    USED("已使用"),
    EXPIRED("已过期");

    private final String description;

    CouponStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

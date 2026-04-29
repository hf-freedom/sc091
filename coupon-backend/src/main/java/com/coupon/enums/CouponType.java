package com.coupon.enums;

public enum CouponType {
    FULL_REDUCTION("满减券"),
    DISCOUNT("折扣券"),
    SPECIFIED_PRODUCT("指定商品券"),
    TIME_LIMITED("限时券"),
    USER_LEVEL("用户等级券");

    private final String description;

    CouponType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

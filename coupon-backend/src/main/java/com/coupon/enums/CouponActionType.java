package com.coupon.enums;

public enum CouponActionType {
    RECEIVE("领取"),
    FREEZE("冻结"),
    UNFREEZE("解冻"),
    USE("使用"),
    EXPIRE("过期"),
    ROLLBACK("回滚");

    private final String description;

    CouponActionType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

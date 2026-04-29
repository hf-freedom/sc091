package com.coupon.service;

import com.coupon.entity.CouponTemplate;
import com.coupon.entity.UserCoupon;
import com.coupon.enums.CouponActionType;
import com.coupon.enums.CouponStatus;
import com.coupon.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CouponUsageService {

    @Autowired
    private CouponTemplateService templateService;

    @Autowired
    private CouponLogService logService;

    @Autowired
    private CouponMutexService mutexService;

    private final DataStore dataStore = DataStore.getInstance();

    public String freezeCoupon(String userCouponId, String orderId, String userId,
                                BigDecimal orderAmount, List<String> productIds) {
        UserCoupon coupon = dataStore.getUserCoupons().get(userCouponId);
        if (coupon == null) {
            return "优惠券不存在";
        }

        if (!userId.equals(coupon.getUserId())) {
            return "无权操作此优惠券";
        }

        if (coupon.getStatus() != CouponStatus.AVAILABLE) {
            return "优惠券状态不可用，当前状态：" + coupon.getStatus().getDescription();
        }

        CouponTemplate template = templateService.getTemplate(coupon.getTemplateId());
        if (template == null) {
            return "优惠券模板不存在";
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(coupon.getExpireTime())) {
            return "优惠券已过期";
        }

        if (template.getMinOrderAmount() != null
                && orderAmount.compareTo(template.getMinOrderAmount()) < 0) {
            return "订单金额不满足使用门槛，需要满" + template.getMinOrderAmount();
        }

        if (template.getApplicableProductIds() != null && !template.getApplicableProductIds().isEmpty()) {
            boolean hasApplicableProduct = false;
            for (String productId : productIds) {
                if (template.getApplicableProductIds().contains(productId)) {
                    hasApplicableProduct = true;
                    break;
                }
            }
            if (!hasApplicableProduct) {
                return "订单中没有适用的商品";
            }
        }

        Integer userLevel = dataStore.getUserLevels().get(userId);
        if (userLevel == null) {
            userLevel = 1;
        }
        if (template.getRequiredUserLevel() != null && userLevel < template.getRequiredUserLevel()) {
            return "用户等级不足";
        }

        coupon.setStatus(CouponStatus.FROZEN);
        coupon.setFreezeTime(LocalDateTime.now());
        coupon.setFrozenOrderId(orderId);

        logService.logAction(userCouponId, userId, template.getId(),
                CouponActionType.FREEZE, orderId, "优惠券已冻结");

        return "SUCCESS";
    }

    public String unfreezeCoupon(String userCouponId, String orderId, String remark) {
        UserCoupon coupon = dataStore.getUserCoupons().get(userCouponId);
        if (coupon == null) {
            return "优惠券不存在";
        }

        if (coupon.getStatus() != CouponStatus.FROZEN) {
            return "优惠券不是冻结状态";
        }

        CouponTemplate template = templateService.getTemplate(coupon.getTemplateId());

        coupon.setStatus(CouponStatus.AVAILABLE);
        coupon.setFrozenOrderId(null);

        logService.logAction(userCouponId, coupon.getUserId(),
                template != null ? template.getId() : null,
                CouponActionType.UNFREEZE, orderId,
                remark != null ? remark : "优惠券已解冻");

        return "SUCCESS";
    }

    public String useCoupon(String userCouponId, String orderId) {
        UserCoupon coupon = dataStore.getUserCoupons().get(userCouponId);
        if (coupon == null) {
            return "优惠券不存在";
        }

        if (coupon.getStatus() != CouponStatus.FROZEN) {
            return "优惠券不是冻结状态，无法使用";
        }

        CouponTemplate template = templateService.getTemplate(coupon.getTemplateId());

        coupon.setStatus(CouponStatus.USED);
        coupon.setUseTime(LocalDateTime.now());
        coupon.setUsedOrderId(orderId);

        logService.logAction(userCouponId, coupon.getUserId(),
                template != null ? template.getId() : null,
                CouponActionType.USE, orderId, "优惠券已使用");

        return "SUCCESS";
    }

    public String rollbackCoupon(String userCouponId, String orderId) {
        UserCoupon coupon = dataStore.getUserCoupons().get(userCouponId);
        if (coupon == null) {
            return "优惠券不存在";
        }

        if (coupon.getStatus() != CouponStatus.USED) {
            return "优惠券不是已使用状态，无法回滚";
        }

        CouponTemplate template = templateService.getTemplate(coupon.getTemplateId());

        coupon.setStatus(CouponStatus.AVAILABLE);
        coupon.setUsedOrderId(null);
        coupon.setUseTime(null);

        if (template != null) {
            templateService.updateStock(template.getId(), 1);
        }

        logService.logAction(userCouponId, coupon.getUserId(),
                template != null ? template.getId() : null,
                CouponActionType.ROLLBACK, orderId, "优惠券已回滚");

        return "SUCCESS";
    }

    public BigDecimal calculateDiscount(String userCouponId, BigDecimal orderAmount) {
        UserCoupon coupon = dataStore.getUserCoupons().get(userCouponId);
        if (coupon == null) {
            return BigDecimal.ZERO;
        }

        CouponTemplate template = templateService.getTemplate(coupon.getTemplateId());
        if (template == null) {
            return BigDecimal.ZERO;
        }

        if (template.getDiscountAmount() != null) {
            return template.getDiscountAmount();
        } else if (template.getDiscountRate() != null) {
            return orderAmount.multiply(BigDecimal.ONE.subtract(template.getDiscountRate()));
        }
        return BigDecimal.ZERO;
    }

    public UserCoupon getUserCoupon(String id) {
        return dataStore.getUserCoupons().get(id);
    }
}

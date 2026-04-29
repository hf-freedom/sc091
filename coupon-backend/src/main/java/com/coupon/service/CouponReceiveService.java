package com.coupon.service;

import com.coupon.entity.CouponTemplate;
import com.coupon.entity.UserCoupon;
import com.coupon.enums.CouponActionType;
import com.coupon.enums.CouponStatus;
import com.coupon.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class CouponReceiveService {

    @Autowired
    private CouponTemplateService templateService;

    @Autowired
    private CouponLogService logService;

    private final DataStore dataStore = DataStore.getInstance();

    public String receiveCoupon(String userId, String templateId) {
        CouponTemplate template = templateService.getTemplate(templateId);
        if (template == null) {
            return "优惠券模板不存在";
        }

        if (!Boolean.TRUE.equals(template.getIsActive())) {
            return "优惠券模板已停用";
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(template.getValidStartTime())) {
            return "优惠券还未开始发放";
        }
        if (now.isAfter(template.getValidEndTime())) {
            return "优惠券已过期";
        }

        Integer userLevel = dataStore.getUserLevels().get(userId);
        if (userLevel == null) {
            userLevel = 1;
        }
        if (template.getRequiredUserLevel() != null && userLevel < template.getRequiredUserLevel()) {
            return "用户等级不足，无法领取此优惠券";
        }

        long userReceiveCount = countUserReceiveByTemplate(userId, templateId);
        if (userReceiveCount >= template.getPerUserLimit()) {
            return "已达到每人限领数量";
        }

        if (hasSameTypeCouponAvailable(userId, template.getType().name())) {
            return "您已领取过同类型且未使用的优惠券";
        }

        if (!templateService.updateStock(templateId, -1)) {
            return "优惠券库存不足";
        }

        try {
            String id = UUID.randomUUID().toString().replace("-", "");
            UserCoupon userCoupon = new UserCoupon();
            userCoupon.setId(id);
            userCoupon.setUserId(userId);
            userCoupon.setTemplateId(templateId);
            userCoupon.setStatus(CouponStatus.AVAILABLE);
            userCoupon.setReceiveTime(LocalDateTime.now());
            userCoupon.setExpireTime(template.getValidEndTime());

            dataStore.getUserCoupons().put(id, userCoupon);

            logService.logAction(userCoupon.getId(), userId, templateId,
                    CouponActionType.RECEIVE, null, "用户领取优惠券");

            return "SUCCESS:" + id;
        } catch (Exception e) {
            templateService.updateStock(templateId, 1);
            return "领取失败：" + e.getMessage();
        }
    }

    public List<UserCoupon> getUserCoupons(String userId) {
        List<UserCoupon> result = new ArrayList<>();
        for (UserCoupon coupon : dataStore.getUserCoupons().values()) {
            if (userId.equals(coupon.getUserId())) {
                result.add(coupon);
            }
        }
        return result;
    }

    public List<UserCoupon> getUserAvailableCoupons(String userId) {
        List<UserCoupon> result = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (UserCoupon coupon : dataStore.getUserCoupons().values()) {
            if (userId.equals(coupon.getUserId())
                    && coupon.getStatus() == CouponStatus.AVAILABLE
                    && (coupon.getExpireTime() == null || now.isBefore(coupon.getExpireTime()))) {
                result.add(coupon);
            }
        }
        return result;
    }

    private long countUserReceiveByTemplate(String userId, String templateId) {
        return dataStore.getUserCoupons().values().stream()
                .filter(c -> userId.equals(c.getUserId()) && templateId.equals(c.getTemplateId()))
                .count();
    }

    private boolean hasSameTypeCouponAvailable(String userId, String typeName) {
        for (UserCoupon coupon : dataStore.getUserCoupons().values()) {
            if (userId.equals(coupon.getUserId()) && coupon.getStatus() == CouponStatus.AVAILABLE) {
                CouponTemplate template = templateService.getTemplate(coupon.getTemplateId());
                if (template != null && typeName.equals(template.getType().name())) {
                    return true;
                }
            }
        }
        return false;
    }
}

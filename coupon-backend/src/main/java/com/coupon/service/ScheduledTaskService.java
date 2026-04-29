package com.coupon.service;

import com.coupon.entity.CouponTemplate;
import com.coupon.entity.UserCoupon;
import com.coupon.enums.CouponActionType;
import com.coupon.enums.CouponStatus;
import com.coupon.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

@Service
public class ScheduledTaskService {

    @Autowired
    private CouponTemplateService templateService;

    @Autowired
    private CouponLogService logService;

    private final DataStore dataStore = DataStore.getInstance();

    private static final int FREEZE_TIMEOUT_MINUTES = 30;

    @Scheduled(fixedRate = 60000)
    public void expireCoupons() {
        executeExpireCoupons();
    }

    private int executeExpireCoupons() {
        int count = 0;
        LocalDateTime now = LocalDateTime.now();
        for (UserCoupon coupon : dataStore.getUserCoupons().values()) {
            if (coupon.getStatus() == CouponStatus.AVAILABLE
                    && coupon.getExpireTime() != null
                    && now.isAfter(coupon.getExpireTime())) {

                coupon.setStatus(CouponStatus.EXPIRED);

                CouponTemplate template = templateService.getTemplate(coupon.getTemplateId());

                logService.logAction(coupon.getId(), coupon.getUserId(),
                        template != null ? template.getId() : null,
                        CouponActionType.EXPIRE, null, "优惠券已过期");
                count++;
            }
        }
        return count;
    }

    @Scheduled(fixedRate = 60000)
    public void releaseFrozenCoupons() {
        executeReleaseFrozenCoupons();
    }

    private int executeReleaseFrozenCoupons() {
        int count = 0;
        LocalDateTime now = LocalDateTime.now();
        for (UserCoupon coupon : dataStore.getUserCoupons().values()) {
            if (coupon.getStatus() == CouponStatus.FROZEN
                    && coupon.getFreezeTime() != null) {

                long minutes = ChronoUnit.MINUTES.between(coupon.getFreezeTime(), now);
                if (minutes >= FREEZE_TIMEOUT_MINUTES) {
                    coupon.setStatus(CouponStatus.AVAILABLE);
                    String frozenOrderId = coupon.getFrozenOrderId();
                    coupon.setFrozenOrderId(null);

                    CouponTemplate template = templateService.getTemplate(coupon.getTemplateId());

                    logService.logAction(coupon.getId(), coupon.getUserId(),
                            template != null ? template.getId() : null,
                            CouponActionType.UNFREEZE, frozenOrderId, "冻结超时，自动解冻");
                    count++;
                }
            }
        }
        return count;
    }

    public Map<String, Integer> manualTriggerExpire() {
        int expiredCount = executeExpireCoupons();
        int releasedCount = executeReleaseFrozenCoupons();
        Map<String, Integer> result = new HashMap<>();
        result.put("expiredCount", expiredCount);
        result.put("releasedCount", releasedCount);
        return result;
    }

    public Map<String, Integer> manualTriggerReleaseFrozen() {
        int count = executeReleaseFrozenCoupons();
        Map<String, Integer> result = new HashMap<>();
        result.put("releasedCount", count);
        return result;
    }
}

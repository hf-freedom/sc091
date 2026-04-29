package com.coupon.service;

import com.coupon.entity.CouponUsageLog;
import com.coupon.enums.CouponActionType;
import com.coupon.store.DataStore;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class CouponLogService {

    private final DataStore dataStore = DataStore.getInstance();

    public void logAction(String userCouponId, String userId, String templateId,
                          CouponActionType actionType, String orderId, String remark) {
        CouponUsageLog log = new CouponUsageLog();
        log.setId(UUID.randomUUID().toString().replace("-", ""));
        log.setUserCouponId(userCouponId);
        log.setUserId(userId);
        log.setTemplateId(templateId);
        log.setActionType(actionType);
        log.setOrderId(orderId);
        log.setRemark(remark);
        log.setCreateTime(LocalDateTime.now());
        dataStore.getUsageLogs().put(log.getId(), log);
    }

    public List<CouponUsageLog> getLogsByUser(String userId) {
        List<CouponUsageLog> result = new ArrayList<>();
        for (CouponUsageLog log : dataStore.getUsageLogs().values()) {
            if (userId.equals(log.getUserId())) {
                result.add(log);
            }
        }
        result.sort((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()));
        return result;
    }

    public List<CouponUsageLog> getLogsByUserCoupon(String userCouponId) {
        List<CouponUsageLog> result = new ArrayList<>();
        for (CouponUsageLog log : dataStore.getUsageLogs().values()) {
            if (userCouponId.equals(log.getUserCouponId())) {
                result.add(log);
            }
        }
        result.sort((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()));
        return result;
    }
}

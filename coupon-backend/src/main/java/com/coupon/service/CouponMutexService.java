package com.coupon.service;

import com.coupon.entity.CouponTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CouponMutexService {

    @Autowired
    private CouponTemplateService templateService;

    public boolean areMutuallyExclusive(String templateId1, String templateId2) {
        CouponTemplate t1 = templateService.getTemplate(templateId1);
        CouponTemplate t2 = templateService.getTemplate(templateId2);

        if (t1 == null || t2 == null) {
            return false;
        }

        String type1 = t1.getType().name();
        String type2 = t2.getType().name();

        if (t1.getMutuallyExclusiveTypes() != null
                && t1.getMutuallyExclusiveTypes().contains(type2)) {
            return true;
        }

        if (t2.getMutuallyExclusiveTypes() != null
                && t2.getMutuallyExclusiveTypes().contains(type1)) {
            return true;
        }

        return false;
    }

    public String checkMutexForSelection(List<String> templateIds) {
        for (int i = 0; i < templateIds.size(); i++) {
            for (int j = i + 1; j < templateIds.size(); j++) {
                String id1 = templateIds.get(i);
                String id2 = templateIds.get(j);
                if (areMutuallyExclusive(id1, id2)) {
                    CouponTemplate t1 = templateService.getTemplate(id1);
                    CouponTemplate t2 = templateService.getTemplate(id2);
                    String name1 = t1 != null ? t1.getName() : "优惠券" + id1;
                    String name2 = t2 != null ? t2.getName() : "优惠券" + id2;
                    return name1 + " 和 " + name2 + " 不能同时使用";
                }
            }
        }
        return null;
    }
}

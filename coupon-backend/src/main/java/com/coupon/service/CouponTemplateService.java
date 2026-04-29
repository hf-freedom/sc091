package com.coupon.service;

import com.coupon.entity.CouponTemplate;
import com.coupon.enums.CouponType;
import com.coupon.store.DataStore;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class CouponTemplateService {

    private final DataStore dataStore = DataStore.getInstance();

    public CouponTemplate createTemplate(CouponTemplate template) {
        String id = UUID.randomUUID().toString().replace("-", "");
        template.setId(id);
        template.setCreateTime(LocalDateTime.now());
        template.setIsActive(true);
        if (template.getRemainingStock() == null) {
            template.setRemainingStock(template.getTotalStock());
        }
        if (template.getMutuallyExclusiveTypes() == null) {
            template.setMutuallyExclusiveTypes(new ArrayList<>());
        }
        dataStore.getCouponTemplates().put(id, template);
        return template;
    }

    public CouponTemplate getTemplate(String id) {
        return dataStore.getCouponTemplates().get(id);
    }

    public List<CouponTemplate> getAllActiveTemplates() {
        List<CouponTemplate> result = new ArrayList<>();
        for (CouponTemplate template : dataStore.getCouponTemplates().values()) {
            if (Boolean.TRUE.equals(template.getIsActive())) {
                result.add(template);
            }
        }
        return result;
    }

    public boolean updateStock(String templateId, int delta) {
        CouponTemplate template = dataStore.getCouponTemplates().get(templateId);
        if (template == null) {
            return false;
        }
        synchronized (template) {
            int newStock = template.getRemainingStock() + delta;
            if (newStock < 0) {
                return false;
            }
            template.setRemainingStock(newStock);
            return true;
        }
    }

    public void initSampleTemplates() {
        CouponTemplate t1 = new CouponTemplate();
        t1.setName("满100减20满减券");
        t1.setType(CouponType.FULL_REDUCTION);
        t1.setTotalStock(100);
        t1.setRemainingStock(100);
        t1.setPerUserLimit(2);
        t1.setValidStartTime(LocalDateTime.now().minusDays(1));
        t1.setValidEndTime(LocalDateTime.now().plusDays(30));
        t1.setMinOrderAmount(new java.math.BigDecimal("100"));
        t1.setDiscountAmount(new java.math.BigDecimal("20"));
        t1.setRequiredUserLevel(1);
        List<String> exclusive = new ArrayList<>();
        exclusive.add(CouponType.DISCOUNT.name());
        t1.setMutuallyExclusiveTypes(exclusive);
        createTemplate(t1);

        CouponTemplate t2 = new CouponTemplate();
        t2.setName("8折折扣券");
        t2.setType(CouponType.DISCOUNT);
        t2.setTotalStock(50);
        t2.setRemainingStock(50);
        t2.setPerUserLimit(1);
        t2.setValidStartTime(LocalDateTime.now().minusDays(1));
        t2.setValidEndTime(LocalDateTime.now().plusDays(15));
        t2.setMinOrderAmount(new java.math.BigDecimal("50"));
        t2.setDiscountRate(new java.math.BigDecimal("0.8"));
        t2.setRequiredUserLevel(2);
        List<String> exclusive2 = new ArrayList<>();
        exclusive2.add(CouponType.FULL_REDUCTION.name());
        t2.setMutuallyExclusiveTypes(exclusive2);
        createTemplate(t2);

        CouponTemplate t3 = new CouponTemplate();
        t3.setName("指定商品A满200减50");
        t3.setType(CouponType.SPECIFIED_PRODUCT);
        t3.setTotalStock(30);
        t3.setRemainingStock(30);
        t3.setPerUserLimit(1);
        t3.setValidStartTime(LocalDateTime.now().minusDays(1));
        t3.setValidEndTime(LocalDateTime.now().plusDays(20));
        t3.setMinOrderAmount(new java.math.BigDecimal("200"));
        t3.setDiscountAmount(new java.math.BigDecimal("50"));
        t3.setRequiredUserLevel(1);
        List<String> products = new ArrayList<>();
        products.add("product_a");
        t3.setApplicableProductIds(products);
        createTemplate(t3);

        CouponTemplate t4 = new CouponTemplate();
        t4.setName("限时7折券");
        t4.setType(CouponType.TIME_LIMITED);
        t4.setTotalStock(20);
        t4.setRemainingStock(20);
        t4.setPerUserLimit(1);
        t4.setValidStartTime(LocalDateTime.now());
        t4.setValidEndTime(LocalDateTime.now().plusHours(24));
        t4.setMinOrderAmount(new java.math.BigDecimal("0"));
        t4.setDiscountRate(new java.math.BigDecimal("0.7"));
        t4.setRequiredUserLevel(1);
        createTemplate(t4);

        CouponTemplate t5 = new CouponTemplate();
        t5.setName("VIP专属满500减100");
        t5.setType(CouponType.USER_LEVEL);
        t5.setTotalStock(10);
        t5.setRemainingStock(10);
        t5.setPerUserLimit(1);
        t5.setValidStartTime(LocalDateTime.now().minusDays(1));
        t5.setValidEndTime(LocalDateTime.now().plusDays(60));
        t5.setMinOrderAmount(new java.math.BigDecimal("500"));
        t5.setDiscountAmount(new java.math.BigDecimal("100"));
        t5.setRequiredUserLevel(3);
        createTemplate(t5);
    }
}

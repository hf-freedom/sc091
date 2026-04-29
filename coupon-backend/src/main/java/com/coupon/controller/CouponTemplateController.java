package com.coupon.controller;

import com.coupon.common.Result;
import com.coupon.entity.CouponTemplate;
import com.coupon.service.CouponTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.PostConstruct;
import java.util.List;

@RestController
@RequestMapping("/api/template")
public class CouponTemplateController {

    @Autowired
    private CouponTemplateService templateService;

    @PostConstruct
    public void init() {
        templateService.initSampleTemplates();
    }

    @PostMapping("/create")
    public Result<CouponTemplate> createTemplate(@RequestBody CouponTemplate template) {
        CouponTemplate created = templateService.createTemplate(template);
        return Result.success(created);
    }

    @GetMapping("/{id}")
    public Result<CouponTemplate> getTemplate(@PathVariable String id) {
        CouponTemplate template = templateService.getTemplate(id);
        if (template == null) {
            return Result.error("模板不存在");
        }
        return Result.success(template);
    }

    @GetMapping("/list")
    public Result<List<CouponTemplate>> listActiveTemplates() {
        List<CouponTemplate> templates = templateService.getAllActiveTemplates();
        return Result.success(templates);
    }
}

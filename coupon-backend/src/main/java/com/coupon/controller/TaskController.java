package com.coupon.controller;

import com.coupon.common.Result;
import com.coupon.service.ScheduledTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/task")
public class TaskController {

    @Autowired
    private ScheduledTaskService scheduledTaskService;

    @PostMapping("/expire")
    public Result<Map<String, Integer>> manualTriggerExpire() {
        Map<String, Integer> result = scheduledTaskService.manualTriggerExpire();
        return Result.success(result);
    }

    @PostMapping("/release-frozen")
    public Result<Map<String, Integer>> manualTriggerReleaseFrozen() {
        Map<String, Integer> result = scheduledTaskService.manualTriggerReleaseFrozen();
        return Result.success(result);
    }
}

package com.food.supervision.controller;

import com.food.supervision.common.Result;
import com.food.supervision.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 仪表盘控制器
 * 提供首页统计数据汇总接口
 */
@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin
public class DashboardController {

    @Autowired
    private FoodInfoService foodInfoService;

    @Autowired
    private FoodStockService foodStockService;

    @Autowired
    private ExpiryHandleService expiryHandleService;

    @Autowired
    private SupervisionRecordService supervisionRecordService;

    @Autowired
    private ComplaintService complaintService;

    @Autowired
    private SysUserService sysUserService;

    /**
     * 获取仪表盘统计数据
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> statsMap = new HashMap<>();
        statsMap.put("countByCategory", foodInfoService.countByCategoryId());
        statsMap.put("countByWarning", foodStockService.countByWarningStatus());
        statsMap.put("countByHandleType", expiryHandleService.countByHandleType());
        statsMap.put("countByCheckResult", supervisionRecordService.countByCheckResult());
        statsMap.put("countByComplaintStatus", complaintService.countByStatus());
        statsMap.put("countByRole", sysUserService.countByRoleId());
        statsMap.put("stockTrend", expiryHandleService.countByHandleType());
        return Result.success(statsMap);
    }
}

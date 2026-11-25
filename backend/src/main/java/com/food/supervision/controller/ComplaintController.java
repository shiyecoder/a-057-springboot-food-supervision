package com.food.supervision.controller;

import com.food.supervision.common.PageResult;
import com.food.supervision.common.Result;
import com.food.supervision.entity.Complaint;
import com.food.supervision.service.ComplaintService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 投诉反馈控制器
 * 处理投诉建议的增删改查及统计等相关请求
 */
@RestController
@RequestMapping("/api/complaint")
@CrossOrigin
public class ComplaintController {

    @Autowired
    private ComplaintService complaintService;

    /**
     * 分页查询投诉记录列表
     */
    @GetMapping("/list")
    public Result<PageResult<Complaint>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String complaintType,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long userId) {
        PageResult<Complaint> pageResult = complaintService.getList(pageNum, pageSize, complaintType, status, userId);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询投诉记录信息
     */
    @GetMapping("/info/{id}")
    public Result<Complaint> info(@PathVariable Long id) {
        Complaint complaint = complaintService.getById(id);
        return Result.success(complaint);
    }

    /**
     * 保存投诉记录（新增或更新）
     */
    @PostMapping("/save")
    public Result<?> save(@RequestBody Complaint complaint) {
        boolean success = complaintService.save(complaint);
        if (success) {
            return Result.success();
        }
        return Result.error("保存失败");
    }

    /**
     * 根据ID删除投诉记录
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        boolean success = complaintService.deleteById(id);
        if (success) {
            return Result.success();
        }
        return Result.error("删除失败");
    }

    /**
     * 按状态统计投诉数量
     */
    @GetMapping("/countByStatus")
    public Result<List<Map<String, Object>>> countByStatus() {
        List<Map<String, Object>> result = complaintService.countByStatus();
        return Result.success(result);
    }
}

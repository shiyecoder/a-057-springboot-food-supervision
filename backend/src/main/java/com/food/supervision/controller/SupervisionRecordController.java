package com.food.supervision.controller;

import com.food.supervision.common.PageResult;
import com.food.supervision.common.Result;
import com.food.supervision.entity.SupervisionRecord;
import com.food.supervision.service.SupervisionRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 监管检查记录控制器
 * 处理食品安全监管检查记录的增删改查及统计等相关请求
 */
@RestController
@RequestMapping("/api/supervision")
@CrossOrigin
public class SupervisionRecordController {

    @Autowired
    private SupervisionRecordService supervisionRecordService;

    /**
     * 分页查询监管检查记录列表
     */
    @GetMapping("/list")
    public Result<PageResult<SupervisionRecord>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long targetUserId,
            @RequestParam(required = false) String checkResult,
            @RequestParam(required = false) Integer rectifyStatus,
            @RequestParam(required = false) Long supervisorId) {
        PageResult<SupervisionRecord> pageResult = supervisionRecordService.getList(pageNum, pageSize, targetUserId, checkResult, rectifyStatus, supervisorId);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询监管记录信息
     */
    @GetMapping("/info/{id}")
    public Result<SupervisionRecord> info(@PathVariable Long id) {
        SupervisionRecord record = supervisionRecordService.getById(id);
        return Result.success(record);
    }

    /**
     * 保存监管记录（新增或更新）
     */
    @PostMapping("/save")
    public Result<?> save(@RequestBody SupervisionRecord supervisionRecord) {
        boolean success = supervisionRecordService.save(supervisionRecord);
        if (success) {
            return Result.success();
        }
        return Result.error("保存失败");
    }

    /**
     * 根据ID删除监管记录
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        boolean success = supervisionRecordService.deleteById(id);
        if (success) {
            return Result.success();
        }
        return Result.error("删除失败");
    }

    /**
     * 按检查结果统计监管记录数量
     */
    @GetMapping("/countByResult")
    public Result<List<Map<String, Object>>> countByResult() {
        List<Map<String, Object>> result = supervisionRecordService.countByCheckResult();
        return Result.success(result);
    }
}

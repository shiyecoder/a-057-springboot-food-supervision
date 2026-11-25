package com.food.supervision.controller;

import com.food.supervision.common.PageResult;
import com.food.supervision.common.Result;
import com.food.supervision.entity.StockRecord;
import com.food.supervision.service.StockRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 库存操作记录控制器
 * 处理库存出入库记录的增删改查等相关请求
 */
@RestController
@RequestMapping("/api/stockRecord")
@CrossOrigin
public class StockRecordController {

    @Autowired
    private StockRecordService stockRecordService;

    /**
     * 分页查询库存操作记录列表
     */
    @GetMapping("/list")
    public Result<PageResult<StockRecord>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long foodId,
            @RequestParam(required = false) Integer recordType,
            @RequestParam(required = false) Long userId) {
        PageResult<StockRecord> pageResult = stockRecordService.getList(pageNum, pageSize, foodId, recordType, userId);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询操作记录信息
     */
    @GetMapping("/info/{id}")
    public Result<StockRecord> info(@PathVariable Long id) {
        StockRecord stockRecord = stockRecordService.getById(id);
        return Result.success(stockRecord);
    }

    /**
     * 保存库存操作记录
     */
    @PostMapping("/save")
    public Result<?> save(@RequestBody StockRecord stockRecord) {
        boolean success = stockRecordService.save(stockRecord);
        if (success) {
            return Result.success();
        }
        return Result.error("保存失败");
    }

    /**
     * 根据ID删除操作记录
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        boolean success = stockRecordService.deleteById(id);
        if (success) {
            return Result.success();
        }
        return Result.error("删除失败");
    }
}

package com.food.supervision.controller;

import com.food.supervision.common.PageResult;
import com.food.supervision.common.Result;
import com.food.supervision.entity.FoodStock;
import com.food.supervision.service.FoodStockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 食品库存控制器
 * 处理库存管理、临期预警等相关请求
 */
@RestController
@RequestMapping("/api/stock")
@CrossOrigin
public class FoodStockController {

    @Autowired
    private FoodStockService foodStockService;

    /**
     * 分页查询库存列表
     */
    @GetMapping("/list")
    public Result<PageResult<FoodStock>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long foodId,
            @RequestParam(required = false) Integer warningStatus,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer status) {
        PageResult<FoodStock> pageResult = foodStockService.getList(pageNum, pageSize, foodId, warningStatus, userId, status);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询库存信息
     */
    @GetMapping("/info/{id}")
    public Result<FoodStock> info(@PathVariable Long id) {
        FoodStock foodStock = foodStockService.getById(id);
        return Result.success(foodStock);
    }

    /**
     * 保存库存信息（新增或更新）
     */
    @PostMapping("/save")
    public Result<?> save(@RequestBody FoodStock foodStock) {
        boolean success = foodStockService.save(foodStock);
        if (success) {
            return Result.success();
        }
        return Result.error("保存失败");
    }

    /**
     * 根据ID删除库存记录
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        boolean success = foodStockService.deleteById(id);
        if (success) {
            return Result.success();
        }
        return Result.error("删除失败");
    }

    /**
     * 分页查询临期预警库存列表
     */
    @GetMapping("/warning")
    public Result<PageResult<FoodStock>> warning(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer warningStatus) {
        PageResult<FoodStock> pageResult = foodStockService.getWarningList(pageNum, pageSize, warningStatus);
        return Result.success(pageResult);
    }

    /**
     * 按预警状态统计库存数量
     */
    @GetMapping("/countByWarning")
    public Result<List<Map<String, Object>>> countByWarning() {
        List<Map<String, Object>> result = foodStockService.countByWarningStatus();
        return Result.success(result);
    }
}

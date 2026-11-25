package com.food.supervision.controller;

import com.food.supervision.common.PageResult;
import com.food.supervision.common.Result;
import com.food.supervision.entity.FoodInfo;
import com.food.supervision.service.FoodInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 食品信息控制器
 * 处理食品信息的增删改查及统计等相关请求
 */
@RestController
@RequestMapping("/api/food")
@CrossOrigin
public class FoodInfoController {

    @Autowired
    private FoodInfoService foodInfoService;

    /**
     * 分页查询食品信息列表
     */
    @GetMapping("/list")
    public Result<PageResult<FoodInfo>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long enterpriseId) {
        PageResult<FoodInfo> pageResult = foodInfoService.getList(pageNum, pageSize, name, categoryId, status, enterpriseId);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询食品信息
     */
    @GetMapping("/info/{id}")
    public Result<FoodInfo> info(@PathVariable Long id) {
        FoodInfo foodInfo = foodInfoService.getById(id);
        return Result.success(foodInfo);
    }

    /**
     * 保存食品信息（新增或更新）
     */
    @PostMapping("/save")
    public Result<?> save(@RequestBody FoodInfo foodInfo) {
        boolean success = foodInfoService.save(foodInfo);
        if (success) {
            return Result.success();
        }
        return Result.error("保存失败");
    }

    /**
     * 根据ID删除食品信息
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        boolean success = foodInfoService.deleteById(id);
        if (success) {
            return Result.success();
        }
        return Result.error("删除失败");
    }

    /**
     * 按分类统计食品数量
     */
    @GetMapping("/countByCategory")
    public Result<List<Map<String, Object>>> countByCategory() {
        List<Map<String, Object>> result = foodInfoService.countByCategoryId();
        return Result.success(result);
    }
}

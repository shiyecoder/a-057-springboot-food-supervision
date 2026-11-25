package com.food.supervision.controller;

import com.food.supervision.common.PageResult;
import com.food.supervision.common.Result;
import com.food.supervision.entity.FoodCategory;
import com.food.supervision.service.FoodCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 食品分类控制器
 * 处理食品分类的增删改查等相关请求
 */
@RestController
@RequestMapping("/api/category")
@CrossOrigin
public class FoodCategoryController {

    @Autowired
    private FoodCategoryService foodCategoryService;

    /**
     * 分页查询食品分类列表
     */
    @GetMapping("/list")
    public Result<PageResult<FoodCategory>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        PageResult<FoodCategory> pageResult = foodCategoryService.getList(pageNum, pageSize, name, status);
        return Result.success(pageResult);
    }

    /**
     * 查询所有食品分类
     */
    @GetMapping("/all")
    public Result<List<FoodCategory>> all() {
        List<FoodCategory> categories = foodCategoryService.getAll();
        return Result.success(categories);
    }

    /**
     * 根据ID查询食品分类信息
     */
    @GetMapping("/info/{id}")
    public Result<FoodCategory> info(@PathVariable Long id) {
        FoodCategory category = foodCategoryService.getById(id);
        return Result.success(category);
    }

    /**
     * 保存食品分类信息（新增或更新）
     */
    @PostMapping("/save")
    public Result<?> save(@RequestBody FoodCategory foodCategory) {
        boolean success = foodCategoryService.save(foodCategory);
        if (success) {
            return Result.success();
        }
        return Result.error("保存失败");
    }

    /**
     * 根据ID删除食品分类
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        boolean success = foodCategoryService.deleteById(id);
        if (success) {
            return Result.success();
        }
        return Result.error("删除失败");
    }
}

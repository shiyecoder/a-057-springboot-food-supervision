package com.food.supervision.controller;

import com.food.supervision.common.PageResult;
import com.food.supervision.common.Result;
import com.food.supervision.entity.ExpiryHandle;
import com.food.supervision.service.ExpiryHandleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 临期食品处理控制器
 * 处理临期食品的处理记录管理及统计等相关请求
 */
@RestController
@RequestMapping("/api/expiryHandle")
@CrossOrigin
public class ExpiryHandleController {

    @Autowired
    private ExpiryHandleService expiryHandleService;

    /**
     * 分页查询临期处理记录列表
     */
    @GetMapping("/list")
    public Result<PageResult<ExpiryHandle>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long foodId,
            @RequestParam(required = false) String handleType,
            @RequestParam(required = false) Long userId) {
        PageResult<ExpiryHandle> pageResult = expiryHandleService.getList(pageNum, pageSize, foodId, handleType, userId);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询临期处理记录信息
     */
    @GetMapping("/info/{id}")
    public Result<ExpiryHandle> info(@PathVariable Long id) {
        ExpiryHandle expiryHandle = expiryHandleService.getById(id);
        return Result.success(expiryHandle);
    }

    /**
     * 保存临期处理记录（新增或更新）
     */
    @PostMapping("/save")
    public Result<?> save(@RequestBody ExpiryHandle expiryHandle) {
        try {
            boolean success = expiryHandleService.save(expiryHandle);
            if (success) {
                return Result.success();
            }
            return Result.error("保存失败");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除临期处理记录
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        boolean success = expiryHandleService.deleteById(id);
        if (success) {
            return Result.success();
        }
        return Result.error("删除失败");
    }

    /**
     * 按处理方式统计临期处理数量
     */
    @GetMapping("/countByType")
    public Result<List<Map<String, Object>>> countByType() {
        List<Map<String, Object>> result = expiryHandleService.countByHandleType();
        return Result.success(result);
    }
}

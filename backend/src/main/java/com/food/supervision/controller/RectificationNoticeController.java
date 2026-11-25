package com.food.supervision.controller;

import com.food.supervision.common.PageResult;
import com.food.supervision.common.Result;
import com.food.supervision.entity.RectificationNotice;
import com.food.supervision.service.RectificationNoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 整改通知控制器
 * 处理监管人员向企业/商户发送整改通知、企业/商户提交整改结果等请求
 */
@RestController
@RequestMapping("/api/rectification")
@CrossOrigin
public class RectificationNoticeController {

    @Autowired
    private RectificationNoticeService rectificationNoticeService;

    /**
     * 分页查询整改通知列表
     */
    @GetMapping("/list")
    public Result<PageResult<RectificationNotice>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long targetUserId,
            @RequestParam(required = false) Long supervisorId,
            @RequestParam(required = false) Integer status) {
        PageResult<RectificationNotice> pageResult = rectificationNoticeService.getList(pageNum, pageSize, targetUserId, supervisorId, status);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询整改通知详情
     */
    @GetMapping("/info/{id}")
    public Result<RectificationNotice> info(@PathVariable Long id) {
        RectificationNotice notice = rectificationNoticeService.getById(id);
        return Result.success(notice);
    }

    /**
     * 保存整改通知（新增或更新）
     */
    @PostMapping("/save")
    public Result<?> save(@RequestBody RectificationNotice notice) {
        boolean success = rectificationNoticeService.save(notice);
        if (success) {
            return Result.success();
        }
        return Result.error("保存失败");
    }

    /**
     * 根据ID删除整改通知
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        boolean success = rectificationNoticeService.deleteById(id);
        if (success) {
            return Result.success();
        }
        return Result.error("删除失败");
    }
}

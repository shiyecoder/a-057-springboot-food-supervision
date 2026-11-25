package com.food.supervision.controller;

import com.food.supervision.common.PageResult;
import com.food.supervision.common.Result;
import com.food.supervision.entity.Notice;
import com.food.supervision.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 公告通知控制器
 * 处理系统公告通知的增删改查等相关请求
 */
@RestController
@RequestMapping("/api/notice")
@CrossOrigin
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    /**
     * 分页查询公告列表
     */
    @GetMapping("/list")
    public Result<PageResult<Notice>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String noticeType,
            @RequestParam(required = false) Integer status) {
        PageResult<Notice> pageResult = noticeService.getList(pageNum, pageSize, title, noticeType, status);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询公告信息
     */
    @GetMapping("/info/{id}")
    public Result<Notice> info(@PathVariable Long id) {
        Notice notice = noticeService.getById(id);
        return Result.success(notice);
    }

    /**
     * 保存公告信息（新增或更新）
     */
    @PostMapping("/save")
    public Result<?> save(@RequestBody Notice notice) {
        boolean success = noticeService.save(notice);
        if (success) {
            return Result.success();
        }
        return Result.error("保存失败");
    }

    /**
     * 根据ID删除公告
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        boolean success = noticeService.deleteById(id);
        if (success) {
            return Result.success();
        }
        return Result.error("删除失败");
    }
}

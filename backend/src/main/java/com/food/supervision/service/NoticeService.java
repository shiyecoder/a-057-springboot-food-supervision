package com.food.supervision.service;

import com.food.supervision.common.PageResult;
import com.food.supervision.entity.Notice;

/**
 * 公告Service接口
 */
public interface NoticeService {

    /**
     * 根据ID查询公告
     */
    Notice getById(Long id);

    /**
     * 分页条件查询公告列表
     */
    PageResult<Notice> getList(int pageNum, int pageSize, String title, String noticeType, Integer status);

    /**
     * 保存公告信息（新增或更新）
     */
    boolean save(Notice notice);

    /**
     * 根据ID删除公告
     */
    boolean deleteById(Long id);
}

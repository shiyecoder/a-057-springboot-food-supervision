package com.food.supervision.service;

import com.food.supervision.common.PageResult;
import com.food.supervision.entity.RectificationNotice;

/**
 * 整改通知Service接口
 */
public interface RectificationNoticeService {

    /** 根据ID查询整改通知 */
    RectificationNotice getById(Long id);

    /** 分页条件查询整改通知列表 */
    PageResult<RectificationNotice> getList(int pageNum, int pageSize, Long targetUserId, Long supervisorId, Integer status);

    /** 保存整改通知（新增或更新） */
    boolean save(RectificationNotice notice);

    /** 根据ID删除整改通知 */
    boolean deleteById(Long id);
}

package com.food.supervision.service;

import com.food.supervision.common.PageResult;
import com.food.supervision.entity.StockRecord;

/**
 * 库存操作记录Service接口
 */
public interface StockRecordService {

    /**
     * 根据ID查询操作记录
     */
    StockRecord getById(Long id);

    /**
     * 分页条件查询操作记录列表
     */
    PageResult<StockRecord> getList(int pageNum, int pageSize, Long foodId, Integer recordType, Long userId);

    /**
     * 保存操作记录
     */
    boolean save(StockRecord stockRecord);

    /**
     * 根据ID删除操作记录
     */
    boolean deleteById(Long id);
}

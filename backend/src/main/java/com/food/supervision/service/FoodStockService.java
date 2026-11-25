package com.food.supervision.service;

import com.food.supervision.common.PageResult;
import com.food.supervision.entity.FoodStock;

import java.util.List;
import java.util.Map;

/**
 * 食品库存Service接口
 */
public interface FoodStockService {

    /**
     * 根据ID查询库存信息
     */
    FoodStock getById(Long id);

    /**
     * 分页条件查询库存列表
     */
    PageResult<FoodStock> getList(int pageNum, int pageSize, Long foodId, Integer warningStatus, Long userId, Integer status);

    /**
     * 保存库存信息（新增或更新）
     */
    boolean save(FoodStock foodStock);

    /**
     * 根据ID删除库存记录
     */
    boolean deleteById(Long id);

    /**
     * 分页查询临期预警库存列表
     */
    PageResult<FoodStock> getWarningList(int pageNum, int pageSize, Integer warningStatus);

    /**
     * 按预警状态统计库存数量
     */
    List<Map<String, Object>> countByWarningStatus();
}

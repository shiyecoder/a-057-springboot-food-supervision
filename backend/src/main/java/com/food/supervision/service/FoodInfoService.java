package com.food.supervision.service;

import com.food.supervision.common.PageResult;
import com.food.supervision.entity.FoodInfo;

import java.util.List;
import java.util.Map;

/**
 * 食品信息Service接口
 */
public interface FoodInfoService {

    /**
     * 根据ID查询食品信息
     */
    FoodInfo getById(Long id);

    /**
     * 分页条件查询食品信息列表
     */
    PageResult<FoodInfo> getList(int pageNum, int pageSize, String name, Long categoryId, Integer status, Long enterpriseId);

    /**
     * 保存食品信息（新增或更新）
     */
    boolean save(FoodInfo foodInfo);

    /**
     * 根据ID删除食品信息
     */
    boolean deleteById(Long id);

    /**
     * 按分类统计食品数量
     */
    List<Map<String, Object>> countByCategoryId();
}

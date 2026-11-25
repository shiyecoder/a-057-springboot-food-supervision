package com.food.supervision.service;

import com.food.supervision.common.PageResult;
import com.food.supervision.entity.FoodCategory;

import java.util.List;

/**
 * 食品分类Service接口
 */
public interface FoodCategoryService {

    /**
     * 根据ID查询食品分类
     */
    FoodCategory getById(Long id);

    /**
     * 分页条件查询食品分类列表
     */
    PageResult<FoodCategory> getList(int pageNum, int pageSize, String name, Integer status);

    /**
     * 查询所有食品分类
     */
    List<FoodCategory> getAll();

    /**
     * 保存食品分类信息（新增或更新）
     */
    boolean save(FoodCategory foodCategory);

    /**
     * 根据ID删除食品分类
     */
    boolean deleteById(Long id);
}

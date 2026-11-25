package com.food.supervision.service.impl;

import com.food.supervision.common.PageResult;
import com.food.supervision.entity.FoodCategory;
import com.food.supervision.mapper.FoodCategoryMapper;
import com.food.supervision.service.FoodCategoryService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 食品分类Service实现类
 */
@Service
public class FoodCategoryServiceImpl implements FoodCategoryService {

    @Autowired
    private FoodCategoryMapper foodCategoryMapper;

    /**
     * 根据ID查询食品分类
     */
    @Override
    public FoodCategory getById(Long id) {
        return foodCategoryMapper.selectById(id);
    }

    /**
     * 分页条件查询食品分类列表
     */
    @Override
    public PageResult<FoodCategory> getList(int pageNum, int pageSize, String name, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<FoodCategory> list = foodCategoryMapper.selectList(name, status);
        PageInfo<FoodCategory> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageNum, pageSize);
    }

    /**
     * 查询所有食品分类
     */
    @Override
    public List<FoodCategory> getAll() {
        return foodCategoryMapper.selectAll();
    }

    /**
     * 保存食品分类信息（新增或更新）
     */
    @Override
    public boolean save(FoodCategory foodCategory) {
        if (foodCategory.getId() != null) {
            return foodCategoryMapper.update(foodCategory) > 0;
        } else {
            return foodCategoryMapper.insert(foodCategory) > 0;
        }
    }

    /**
     * 根据ID删除食品分类
     */
    @Override
    public boolean deleteById(Long id) {
        return foodCategoryMapper.deleteById(id) > 0;
    }
}

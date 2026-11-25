package com.food.supervision.service.impl;

import com.food.supervision.common.PageResult;
import com.food.supervision.entity.FoodCategory;
import com.food.supervision.entity.FoodInfo;
import com.food.supervision.mapper.FoodCategoryMapper;
import com.food.supervision.mapper.FoodInfoMapper;
import com.food.supervision.service.FoodInfoService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 食品信息Service实现类
 */
@Service
public class FoodInfoServiceImpl implements FoodInfoService {

    @Autowired
    private FoodInfoMapper foodInfoMapper;

    @Autowired
    private FoodCategoryMapper foodCategoryMapper;

    /**
     * 根据ID查询食品信息
     */
    @Override
    public FoodInfo getById(Long id) {
        return foodInfoMapper.selectById(id);
    }

    /**
     * 分页条件查询食品信息列表
     */
    @Override
    public PageResult<FoodInfo> getList(int pageNum, int pageSize, String name, Long categoryId, Integer status, Long enterpriseId) {
        PageHelper.startPage(pageNum, pageSize);
        List<FoodInfo> list = foodInfoMapper.selectList(name, categoryId, status, enterpriseId);
        PageInfo<FoodInfo> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageNum, pageSize);
    }

    /**
     * 保存食品信息（新增或更新）
     */
    @Override
    public boolean save(FoodInfo foodInfo) {
        if (foodInfo.getId() != null) {
            return foodInfoMapper.update(foodInfo) > 0;
        } else {
            return foodInfoMapper.insert(foodInfo) > 0;
        }
    }

    /**
     * 根据ID删除食品信息
     */
    @Override
    public boolean deleteById(Long id) {
        return foodInfoMapper.deleteById(id) > 0;
    }

    /**
     * 按分类统计食品数量
     */
    @Override
    public List<Map<String, Object>> countByCategoryId() {
        List<FoodCategory> categories = foodCategoryMapper.selectAll();
        List<Map<String, Object>> result = new ArrayList<>();
        for (FoodCategory category : categories) {
            Map<String, Object> map = new HashMap<>();
            map.put("name", category.getName());
            map.put("value", foodInfoMapper.countByCategoryId(category.getId()));
            result.add(map);
        }
        return result;
    }
}

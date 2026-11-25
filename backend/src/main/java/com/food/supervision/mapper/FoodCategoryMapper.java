package com.food.supervision.mapper;

import com.food.supervision.entity.FoodCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 食品分类Mapper接口
 */
@Mapper
public interface FoodCategoryMapper {

    /**
     * 根据ID查询食品分类
     */
    FoodCategory selectById(@Param("id") Long id);

    /**
     * 条件查询食品分类列表
     */
    List<FoodCategory> selectList(@Param("name") String name,
                                  @Param("status") Integer status);

    /**
     * 查询所有食品分类
     */
    List<FoodCategory> selectAll();

    /**
     * 新增食品分类
     */
    int insert(FoodCategory foodCategory);

    /**
     * 更新食品分类信息
     */
    int update(FoodCategory foodCategory);

    /**
     * 根据ID删除食品分类
     */
    int deleteById(@Param("id") Long id);
}

package com.food.supervision.mapper;

import com.food.supervision.entity.FoodInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 食品信息Mapper接口
 */
@Mapper
public interface FoodInfoMapper {

    /**
     * 根据ID查询食品信息
     */
    FoodInfo selectById(@Param("id") Long id);

    /**
     * 条件查询食品信息列表
     */
    List<FoodInfo> selectList(@Param("name") String name,
                              @Param("categoryId") Long categoryId,
                              @Param("status") Integer status,
                              @Param("enterpriseId") Long enterpriseId);

    /**
     * 查询所有食品信息
     */
    List<FoodInfo> selectAll();

    /**
     * 新增食品信息
     */
    int insert(FoodInfo foodInfo);

    /**
     * 更新食品信息
     */
    int update(FoodInfo foodInfo);

    /**
     * 根据ID删除食品信息
     */
    int deleteById(@Param("id") Long id);

    /**
     * 根据分类ID统计食品数量
     */
    int countByCategoryId(@Param("categoryId") Long categoryId);
}

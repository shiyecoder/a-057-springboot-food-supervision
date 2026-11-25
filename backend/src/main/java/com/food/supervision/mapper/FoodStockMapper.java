package com.food.supervision.mapper;

import com.food.supervision.entity.FoodStock;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 食品库存Mapper接口
 */
@Mapper
public interface FoodStockMapper {

    /** 根据ID查询库存信息 */
    FoodStock selectById(@Param("id") Long id);

    /** 条件查询库存列表 */
    List<FoodStock> selectList(@Param("foodId") Long foodId,
                               @Param("warningStatus") Integer warningStatus,
                               @Param("userId") Long userId,
                               @Param("status") Integer status);

    /** 查询所有库存信息 */
    List<FoodStock> selectAll();

    /** 新增库存记录 */
    int insert(FoodStock foodStock);

    /** 更新库存信息 */
    int update(FoodStock foodStock);

    /** 根据ID删除库存记录 */
    int deleteById(@Param("id") Long id);

    /** 查询临期预警库存列表 */
    List<FoodStock> selectWarningList(@Param("warningStatus") Integer warningStatus);

    /** 按预警状态分组统计数量 */
    List<Map<String, Object>> countByWarningStatus();
}

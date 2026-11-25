package com.food.supervision.mapper;

import com.food.supervision.entity.StockRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 库存操作记录Mapper接口
 */
@Mapper
public interface StockRecordMapper {

    /**
     * 根据ID查询操作记录
     */
    StockRecord selectById(@Param("id") Long id);

    /**
     * 条件查询操作记录列表
     */
    List<StockRecord> selectList(@Param("foodId") Long foodId,
                                 @Param("recordType") Integer recordType,
                                 @Param("userId") Long userId);

    /**
     * 新增操作记录
     */
    int insert(StockRecord stockRecord);

    /**
     * 根据ID删除操作记录
     */
    int deleteById(@Param("id") Long id);
}

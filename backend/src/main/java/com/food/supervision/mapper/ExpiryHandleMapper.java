package com.food.supervision.mapper;

import com.food.supervision.entity.ExpiryHandle;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 临期处理记录Mapper接口
 */
@Mapper
public interface ExpiryHandleMapper {

    /** 根据ID查询临期处理记录 */
    ExpiryHandle selectById(@Param("id") Long id);

    /** 条件查询临期处理记录列表 */
    List<ExpiryHandle> selectList(@Param("foodId") Long foodId,
                                  @Param("handleType") String handleType,
                                  @Param("userId") Long userId);

    /** 新增临期处理记录 */
    int insert(ExpiryHandle expiryHandle);

    /** 更新临期处理记录 */
    int update(ExpiryHandle expiryHandle);

    /** 根据ID删除临期处理记录 */
    int deleteById(@Param("id") Long id);

    /** 按处理方式分组统计数量 */
    List<Map<String, Object>> countByHandleType();
}

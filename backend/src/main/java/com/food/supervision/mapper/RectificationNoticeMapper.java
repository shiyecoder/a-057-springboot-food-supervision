package com.food.supervision.mapper;

import com.food.supervision.entity.RectificationNotice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 整改通知Mapper接口
 */
@Mapper
public interface RectificationNoticeMapper {

    /** 根据ID查询整改通知 */
    RectificationNotice selectById(@Param("id") Long id);

    /** 条件查询整改通知列表 */
    List<RectificationNotice> selectList(@Param("targetUserId") Long targetUserId,
                                         @Param("supervisorId") Long supervisorId,
                                         @Param("status") Integer status);

    /** 新增整改通知 */
    int insert(RectificationNotice notice);

    /** 更新整改通知 */
    int update(RectificationNotice notice);

    /** 根据ID删除整改通知 */
    int deleteById(@Param("id") Long id);
}

package com.food.supervision.mapper;

import com.food.supervision.entity.Notice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 公告Mapper接口
 */
@Mapper
public interface NoticeMapper {

    /**
     * 根据ID查询公告
     */
    Notice selectById(@Param("id") Long id);

    /**
     * 条件查询公告列表
     */
    List<Notice> selectList(@Param("title") String title,
                            @Param("noticeType") String noticeType,
                            @Param("status") Integer status);

    /**
     * 新增公告
     */
    int insert(Notice notice);

    /**
     * 更新公告信息
     */
    int update(Notice notice);

    /**
     * 根据ID删除公告
     */
    int deleteById(@Param("id") Long id);
}

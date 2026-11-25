package com.food.supervision.mapper;

import com.food.supervision.entity.Complaint;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 投诉反馈Mapper接口
 */
@Mapper
public interface ComplaintMapper {

    /** 根据ID查询投诉记录 */
    Complaint selectById(@Param("id") Long id);

    /** 条件查询投诉记录列表 */
    List<Complaint> selectList(@Param("complaintType") String complaintType,
                               @Param("status") Integer status,
                               @Param("userId") Long userId);

    /** 新增投诉记录 */
    int insert(Complaint complaint);

    /** 更新投诉记录 */
    int update(Complaint complaint);

    /** 根据ID删除投诉记录 */
    int deleteById(@Param("id") Long id);

    /** 按状态分组统计投诉数量 */
    List<Map<String, Object>> countByStatus();
}

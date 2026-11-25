package com.food.supervision.mapper;

import com.food.supervision.entity.SupervisionRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 监管检查记录Mapper接口
 */
@Mapper
public interface SupervisionRecordMapper {

    /** 根据ID查询监管记录 */
    SupervisionRecord selectById(@Param("id") Long id);

    /** 条件查询监管记录列表 */
    List<SupervisionRecord> selectList(@Param("targetUserId") Long targetUserId,
                                       @Param("checkResult") String checkResult,
                                       @Param("rectifyStatus") Integer rectifyStatus,
                                       @Param("supervisorId") Long supervisorId);

    /** 新增监管记录 */
    int insert(SupervisionRecord supervisionRecord);

    /** 更新监管记录 */
    int update(SupervisionRecord supervisionRecord);

    /** 根据ID删除监管记录 */
    int deleteById(@Param("id") Long id);

    /** 按检查结果分组统计数量 */
    List<Map<String, Object>> countByCheckResult();
}

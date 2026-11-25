package com.food.supervision.service;

import com.food.supervision.common.PageResult;
import com.food.supervision.entity.SupervisionRecord;

import java.util.List;
import java.util.Map;

/**
 * 监管检查记录Service接口
 */
public interface SupervisionRecordService {

    /**
     * 根据ID查询监管记录
     */
    SupervisionRecord getById(Long id);

    /**
     * 分页条件查询监管记录列表
     */
    PageResult<SupervisionRecord> getList(int pageNum, int pageSize, Long targetUserId, String checkResult, Integer rectifyStatus, Long supervisorId);

    /**
     * 保存监管记录（新增或更新）
     */
    boolean save(SupervisionRecord supervisionRecord);

    /**
     * 根据ID删除监管记录
     */
    boolean deleteById(Long id);

    /**
     * 按检查结果统计监管记录数量
     */
    List<Map<String, Object>> countByCheckResult();
}

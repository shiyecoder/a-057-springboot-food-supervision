package com.food.supervision.service;

import com.food.supervision.common.PageResult;
import com.food.supervision.entity.Complaint;

import java.util.List;
import java.util.Map;

/**
 * 投诉反馈Service接口
 */
public interface ComplaintService {

    /**
     * 根据ID查询投诉记录
     */
    Complaint getById(Long id);

    /**
     * 分页条件查询投诉记录列表
     */
    PageResult<Complaint> getList(int pageNum, int pageSize, String complaintType, Integer status, Long userId);

    /**
     * 保存投诉记录（新增或更新）
     */
    boolean save(Complaint complaint);

    /**
     * 根据ID删除投诉记录
     */
    boolean deleteById(Long id);

    /**
     * 按状态统计投诉数量
     */
    List<Map<String, Object>> countByStatus();
}

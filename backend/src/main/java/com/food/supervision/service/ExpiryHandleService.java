package com.food.supervision.service;

import com.food.supervision.common.PageResult;
import com.food.supervision.entity.ExpiryHandle;

import java.util.List;
import java.util.Map;

/**
 * 临期处理记录Service接口
 */
public interface ExpiryHandleService {

    /**
     * 根据ID查询临期处理记录
     */
    ExpiryHandle getById(Long id);

    /**
     * 分页条件查询临期处理记录列表
     */
    PageResult<ExpiryHandle> getList(int pageNum, int pageSize, Long foodId, String handleType, Long userId);

    /**
     * 保存临期处理记录（新增或更新）
     */
    boolean save(ExpiryHandle expiryHandle);

    /**
     * 根据ID删除临期处理记录
     */
    boolean deleteById(Long id);

    /**
     * 按处理方式统计临期处理数量
     */
    List<Map<String, Object>> countByHandleType();
}

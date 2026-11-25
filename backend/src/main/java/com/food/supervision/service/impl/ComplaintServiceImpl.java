package com.food.supervision.service.impl;

import com.food.supervision.common.PageResult;
import com.food.supervision.entity.Complaint;
import com.food.supervision.mapper.ComplaintMapper;
import com.food.supervision.service.ComplaintService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 投诉反馈Service实现类
 */
@Service
public class ComplaintServiceImpl implements ComplaintService {

    @Autowired
    private ComplaintMapper complaintMapper;

    /**
     * 根据ID查询投诉记录
     */
    @Override
    public Complaint getById(Long id) {
        return complaintMapper.selectById(id);
    }

    /**
     * 分页条件查询投诉记录列表
     */
    @Override
    public PageResult<Complaint> getList(int pageNum, int pageSize, String complaintType, Integer status, Long userId) {
        PageHelper.startPage(pageNum, pageSize);
        List<Complaint> list = complaintMapper.selectList(complaintType, status, userId);
        PageInfo<Complaint> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageNum, pageSize);
    }

    /**
     * 保存投诉记录（新增或更新）
     */
    @Override
    public boolean save(Complaint complaint) {
        if (complaint.getId() != null) {
            return complaintMapper.update(complaint) > 0;
        } else {
            return complaintMapper.insert(complaint) > 0;
        }
    }

    /**
     * 根据ID删除投诉记录
     */
    @Override
    public boolean deleteById(Long id) {
        return complaintMapper.deleteById(id) > 0;
    }

    /**
     * 按状态统计投诉数量
     */
    @Override
    public List<Map<String, Object>> countByStatus() {
        return complaintMapper.countByStatus();
    }
}

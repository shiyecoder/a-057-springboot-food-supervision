package com.food.supervision.service.impl;

import com.food.supervision.common.PageResult;
import com.food.supervision.entity.SupervisionRecord;
import com.food.supervision.mapper.SupervisionRecordMapper;
import com.food.supervision.service.SupervisionRecordService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 监管检查记录Service实现类
 */
@Service
public class SupervisionRecordServiceImpl implements SupervisionRecordService {

    @Autowired
    private SupervisionRecordMapper supervisionRecordMapper;

    /**
     * 根据ID查询监管记录
     */
    @Override
    public SupervisionRecord getById(Long id) {
        return supervisionRecordMapper.selectById(id);
    }

    /**
     * 分页条件查询监管记录列表
     */
    @Override
    public PageResult<SupervisionRecord> getList(int pageNum, int pageSize, Long targetUserId, String checkResult, Integer rectifyStatus, Long supervisorId) {
        PageHelper.startPage(pageNum, pageSize);
        List<SupervisionRecord> list = supervisionRecordMapper.selectList(targetUserId, checkResult, rectifyStatus, supervisorId);
        PageInfo<SupervisionRecord> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageNum, pageSize);
    }

    /**
     * 保存监管记录（新增或更新）
     */
    @Override
    public boolean save(SupervisionRecord supervisionRecord) {
        if (supervisionRecord.getId() != null) {
            return supervisionRecordMapper.update(supervisionRecord) > 0;
        } else {
            return supervisionRecordMapper.insert(supervisionRecord) > 0;
        }
    }

    /**
     * 根据ID删除监管记录
     */
    @Override
    public boolean deleteById(Long id) {
        return supervisionRecordMapper.deleteById(id) > 0;
    }

    /**
     * 按检查结果统计监管记录数量
     */
    @Override
    public List<Map<String, Object>> countByCheckResult() {
        return supervisionRecordMapper.countByCheckResult();
    }
}

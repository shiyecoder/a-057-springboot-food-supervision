package com.food.supervision.service.impl;

import com.food.supervision.common.PageResult;
import com.food.supervision.entity.StockRecord;
import com.food.supervision.mapper.StockRecordMapper;
import com.food.supervision.service.StockRecordService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 库存操作记录Service实现类
 */
@Service
public class StockRecordServiceImpl implements StockRecordService {

    @Autowired
    private StockRecordMapper stockRecordMapper;

    /**
     * 根据ID查询操作记录
     */
    @Override
    public StockRecord getById(Long id) {
        return stockRecordMapper.selectById(id);
    }

    /**
     * 分页条件查询操作记录列表
     */
    @Override
    public PageResult<StockRecord> getList(int pageNum, int pageSize, Long foodId, Integer recordType, Long userId) {
        PageHelper.startPage(pageNum, pageSize);
        List<StockRecord> list = stockRecordMapper.selectList(foodId, recordType, userId);
        PageInfo<StockRecord> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageNum, pageSize);
    }

    /**
     * 保存操作记录
     */
    @Override
    public boolean save(StockRecord stockRecord) {
        return stockRecordMapper.insert(stockRecord) > 0;
    }

    /**
     * 根据ID删除操作记录
     */
    @Override
    public boolean deleteById(Long id) {
        return stockRecordMapper.deleteById(id) > 0;
    }
}

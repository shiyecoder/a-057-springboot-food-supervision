package com.food.supervision.service.impl;

import com.food.supervision.common.PageResult;
import com.food.supervision.entity.ExpiryHandle;
import com.food.supervision.entity.FoodStock;
import com.food.supervision.mapper.ExpiryHandleMapper;
import com.food.supervision.mapper.FoodStockMapper;
import com.food.supervision.service.ExpiryHandleService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 临期处理记录Service实现类
 */
@Service
public class ExpiryHandleServiceImpl implements ExpiryHandleService {

    @Autowired
    private ExpiryHandleMapper expiryHandleMapper;

    @Autowired
    private FoodStockMapper foodStockMapper;

    /**
     * 根据ID查询临期处理记录
     */
    @Override
    public ExpiryHandle getById(Long id) {
        return expiryHandleMapper.selectById(id);
    }

    /**
     * 分页条件查询临期处理记录列表
     */
    @Override
    public PageResult<ExpiryHandle> getList(int pageNum, int pageSize, Long foodId, String handleType, Long userId) {
        PageHelper.startPage(pageNum, pageSize);
        List<ExpiryHandle> list = expiryHandleMapper.selectList(foodId, handleType, userId);
        PageInfo<ExpiryHandle> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageNum, pageSize);
    }

    /**
     * 保存临期处理记录（新增或更新）
     * 新增时：处理数量必须 > 0 且不超过库存数量
     */
    @Override
    public boolean save(ExpiryHandle expiryHandle) {
        if (expiryHandle.getId() != null) {
            return expiryHandleMapper.update(expiryHandle) > 0;
        } else {
            // 校验：处理数量必须为正整数，且不能超过库存数量
            Integer qty = expiryHandle.getHandleQuantity();
            if (qty == null || qty <= 0) {
                throw new IllegalArgumentException("处理数量必须大于 0");
            }
            if (expiryHandle.getStockId() != null) {
                FoodStock stock = foodStockMapper.selectById(expiryHandle.getStockId());
                if (stock == null) {
                    throw new IllegalArgumentException("关联库存不存在");
                }
                Integer stockQty = stock.getQuantity() == null ? 0 : stock.getQuantity();
                if (qty > stockQty) {
                    throw new IllegalArgumentException("处理数量不能超过库存数量(" + stockQty + ")");
                }
            }
            boolean result = expiryHandleMapper.insert(expiryHandle) > 0;
            if (result && expiryHandle.getStockId() != null) {
                FoodStock stock = foodStockMapper.selectById(expiryHandle.getStockId());
                if (stock != null) {
                    int remaining = stock.getQuantity() - expiryHandle.getHandleQuantity();
                    stock.setQuantity(Math.max(remaining, 0));
                    if (remaining <= 0) {
                        stock.setStatus(0);
                    }
                    foodStockMapper.update(stock);
                }
            }
            return result;
        }
    }

    /**
     * 根据ID删除临期处理记录
     */
    @Override
    public boolean deleteById(Long id) {
        return expiryHandleMapper.deleteById(id) > 0;
    }

    /**
     * 按处理方式统计临期处理数量
     */
    @Override
    public List<Map<String, Object>> countByHandleType() {
        return expiryHandleMapper.countByHandleType();
    }
}

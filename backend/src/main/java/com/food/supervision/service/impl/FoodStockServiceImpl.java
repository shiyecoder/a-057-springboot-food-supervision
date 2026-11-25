package com.food.supervision.service.impl;

import com.food.supervision.common.PageResult;
import com.food.supervision.entity.FoodInfo;
import com.food.supervision.entity.FoodStock;
import com.food.supervision.mapper.FoodInfoMapper;
import com.food.supervision.mapper.FoodStockMapper;
import com.food.supervision.service.FoodStockService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 食品库存Service实现类
 */
@Service
public class FoodStockServiceImpl implements FoodStockService {

    @Autowired
    private FoodStockMapper foodStockMapper;

    @Autowired
    private FoodInfoMapper foodInfoMapper;

    /**
     * 根据ID查询库存信息
     */
    @Override
    public FoodStock getById(Long id) {
        return foodStockMapper.selectById(id);
    }

    /**
     * 分页条件查询库存列表
     */
    @Override
    public PageResult<FoodStock> getList(int pageNum, int pageSize, Long foodId, Integer warningStatus, Long userId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<FoodStock> list = foodStockMapper.selectList(foodId, warningStatus, userId, status);
        PageInfo<FoodStock> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageNum, pageSize);
    }

    /**
     * 保存库存信息（新增或更新）
     * 新增时：若未填写过期日期，则根据食品保质期(shelfLife) + 生产日期 自动计算
     * 更新时：保留生产日期、过期日期、关联食品、批次号等关键字段，仅允许修改数量、预警天数、预警状态、状态
     */
    @Override
    public boolean save(FoodStock foodStock) {
        if (foodStock.getId() != null) {
            // 编辑：从数据库取出原记录，强制保留关键字段不可改
            FoodStock existing = foodStockMapper.selectById(foodStock.getId());
            if (existing == null) {
                return false;
            }
            foodStock.setFoodId(existing.getFoodId());
            foodStock.setBatchNo(existing.getBatchNo());
            foodStock.setProductionDate(existing.getProductionDate());
            foodStock.setExpiryDate(existing.getExpiryDate());
            foodStock.setUserId(existing.getUserId());
            return foodStockMapper.update(foodStock) > 0;
        } else {
            // 新增：根据食品保质期自动计算过期日期
            if (foodStock.getProductionDate() != null && foodStock.getFoodId() != null) {
                FoodInfo food = foodInfoMapper.selectById(foodStock.getFoodId());
                if (food != null && food.getShelfLife() != null && food.getShelfLife() > 0) {
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(foodStock.getProductionDate());
                    cal.add(Calendar.DAY_OF_MONTH, food.getShelfLife());
                    foodStock.setExpiryDate(cal.getTime());
                }
            }
            return foodStockMapper.insert(foodStock) > 0;
        }
    }

    /**
     * 根据ID删除库存记录
     */
    @Override
    public boolean deleteById(Long id) {
        return foodStockMapper.deleteById(id) > 0;
    }

    /**
     * 分页查询临期预警库存列表
     */
    @Override
    public PageResult<FoodStock> getWarningList(int pageNum, int pageSize, Integer warningStatus) {
        PageHelper.startPage(pageNum, pageSize);
        List<FoodStock> list = foodStockMapper.selectWarningList(warningStatus);
        PageInfo<FoodStock> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageNum, pageSize);
    }

    /**
     * 按预警状态统计库存数量
     */
    @Override
    public List<Map<String, Object>> countByWarningStatus() {
        return foodStockMapper.countByWarningStatus();
    }
}

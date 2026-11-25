package com.food.supervision.service.impl;

import com.food.supervision.common.PageResult;
import com.food.supervision.entity.RectificationNotice;
import com.food.supervision.mapper.RectificationNoticeMapper;
import com.food.supervision.service.RectificationNoticeService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 整改通知Service实现类
 */
@Service
public class RectificationNoticeServiceImpl implements RectificationNoticeService {

    @Autowired
    private RectificationNoticeMapper rectificationNoticeMapper;

    @Override
    public RectificationNotice getById(Long id) {
        return rectificationNoticeMapper.selectById(id);
    }

    @Override
    public PageResult<RectificationNotice> getList(int pageNum, int pageSize, Long targetUserId, Long supervisorId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<RectificationNotice> list = rectificationNoticeMapper.selectList(targetUserId, supervisorId, status);
        PageInfo<RectificationNotice> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageNum, pageSize);
    }

    @Override
    public boolean save(RectificationNotice notice) {
        if (notice.getId() != null) {
            return rectificationNoticeMapper.update(notice) > 0;
        } else {
            if (notice.getStatus() == null) {
                notice.setStatus(0);
            }
            return rectificationNoticeMapper.insert(notice) > 0;
        }
    }

    @Override
    public boolean deleteById(Long id) {
        return rectificationNoticeMapper.deleteById(id) > 0;
    }
}

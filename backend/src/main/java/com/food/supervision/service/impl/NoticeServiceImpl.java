package com.food.supervision.service.impl;

import com.food.supervision.common.PageResult;
import com.food.supervision.entity.Notice;
import com.food.supervision.mapper.NoticeMapper;
import com.food.supervision.service.NoticeService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 公告Service实现类
 */
@Service
public class NoticeServiceImpl implements NoticeService {

    @Autowired
    private NoticeMapper noticeMapper;

    /**
     * 根据ID查询公告
     */
    @Override
    public Notice getById(Long id) {
        return noticeMapper.selectById(id);
    }

    /**
     * 分页条件查询公告列表
     */
    @Override
    public PageResult<Notice> getList(int pageNum, int pageSize, String title, String noticeType, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Notice> list = noticeMapper.selectList(title, noticeType, status);
        PageInfo<Notice> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageNum, pageSize);
    }

    /**
     * 保存公告信息（新增或更新）
     */
    @Override
    public boolean save(Notice notice) {
        if (notice.getId() != null) {
            return noticeMapper.update(notice) > 0;
        } else {
            return noticeMapper.insert(notice) > 0;
        }
    }

    /**
     * 根据ID删除公告
     */
    @Override
    public boolean deleteById(Long id) {
        return noticeMapper.deleteById(id) > 0;
    }
}

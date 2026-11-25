package com.food.supervision.common;

import lombok.Data;
import java.util.List;

/**
 * 分页结果封装
 * 统一分页数据返回格式，包含列表数据和分页信息
 */
@Data
public class PageResult<T> {
    /** 数据列表 */
    private List<T> list;
    /** 总记录数 */
    private long total;
    /** 当前页码 */
    private int pageNum;
    /** 每页条数 */
    private int pageSize;

    public PageResult(List<T> list, long total, int pageNum, int pageSize) {
        this.list = list;
        this.total = total;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
    }
}

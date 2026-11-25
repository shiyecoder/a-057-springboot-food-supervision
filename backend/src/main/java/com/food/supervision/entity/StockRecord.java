package com.food.supervision.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 库存操作记录实体类
 */
@Data
public class StockRecord {
    private Long id;
    private Long foodId;
    private Long stockId;
    /** 操作类型: 1-入库 2-出库 3-盘点 */
    private Integer recordType;
    private Integer quantity;
    private String remark;
    private Long userId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    /** 食品名称（关联查询） */
    private String foodName;
    /** 操作人名称（关联查询） */
    private String userName;
}

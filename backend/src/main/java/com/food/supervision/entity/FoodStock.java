package com.food.supervision.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 食品库存实体类
 */
@Data
public class FoodStock {
    private Long id;
    private Long foodId;
    private String batchNo;
    private Integer quantity;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "Asia/Shanghai")
    private Date productionDate;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "Asia/Shanghai")
    private Date expiryDate;

    private Integer warningDays;
    private Integer warningStatus;
    private Long userId;
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date updateTime;

    /** 食品名称（关联查询） */
    private String foodName;
    /** 用户名称（关联查询） */
    private String userName;
    /** 剩余天数（计算字段） */
    private Integer remainDays;
}

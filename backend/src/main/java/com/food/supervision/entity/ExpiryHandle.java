package com.food.supervision.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 临期处理记录实体类
 */
@Data
public class ExpiryHandle {
    private Long id;
    private Long stockId;
    private Long foodId;
    /** 处理方式: discount-打折 remove-下架 destroy-销毁 donate-捐赠 */
    private String handleType;
    private Integer handleQuantity;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "Asia/Shanghai")
    private Date handleDate;

    private String remark;
    private Long userId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date updateTime;

    /** 食品名称（关联查询） */
    private String foodName;
    /** 处理人名称（关联查询） */
    private String userName;
    /** 批次号（关联查询） */
    private String batchNo;
}

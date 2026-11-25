package com.food.supervision.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 食品信息实体类
 */
@Data
public class FoodInfo {
    private Long id;
    private String name;
    private Long categoryId;
    private String brand;
    private String specification;
    private String unit;
    private BigDecimal price;
    private Integer shelfLife;
    private String image;
    private String description;
    private Long enterpriseId;
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date updateTime;

    /** 分类名称（关联查询） */
    private String categoryName;
    /** 企业名称（关联查询） */
    private String enterpriseName;
}

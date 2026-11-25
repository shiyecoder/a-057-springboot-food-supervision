package com.food.supervision.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 公告实体类
 */
@Data
public class Notice {
    private Long id;
    private String title;
    private String content;
    private String noticeType;
    private Integer status;
    private Long publisherId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date updateTime;

    /** 发布人名称（关联查询） */
    private String publisherName;
}

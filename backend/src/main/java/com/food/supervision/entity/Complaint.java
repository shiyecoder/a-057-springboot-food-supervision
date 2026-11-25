package com.food.supervision.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 投诉反馈实体类
 */
@Data
public class Complaint {
    private Long id;
    private String title;
    private String content;
    private String image;
    private String complaintType;
    /** 状态: 0-待处理 1-处理中 2-已处理 3-已驳回 */
    private Integer status;
    private String reply;
    private Long userId;
    private Long handlerId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date updateTime;

    /** 投诉人名称（关联查询） */
    private String userName;
    /** 处理人名称（关联查询） */
    private String handlerName;
}

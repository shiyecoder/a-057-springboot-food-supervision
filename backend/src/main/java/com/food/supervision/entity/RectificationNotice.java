package com.food.supervision.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 整改通知实体类
 * 监管人员向企业/商户发送整改通知，企业/商户可提交整改结果
 */
@Data
public class RectificationNotice {
    private Long id;
    /** 关联的监管检查记录ID（可选） */
    private Long recordId;
    /** 被通知的企业/商户用户ID */
    private Long targetUserId;
    /** 发送通知的监管人员用户ID */
    private Long supervisorId;
    /** 通知标题 */
    private String title;
    /** 整改内容/问题描述 */
    private String content;
    /** 整改要求 */
    private String requirement;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "Asia/Shanghai")
    private Date deadline;

    /**
     * 状态: 0-待整改 1-已提交整改 2-整改通过 3-整改驳回
     */
    private Integer status;
    /** 企业/商户提交的整改说明 */
    private String rectifyReply;
    /** 整改凭证图片 */
    private String rectifyImage;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date rectifyTime;

    /** 监管员审核意见 */
    private String reviewComment;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date updateTime;

    /** 被通知单位名称（关联查询） */
    private String targetName;
    /** 监管人员名称（关联查询） */
    private String supervisorName;
}

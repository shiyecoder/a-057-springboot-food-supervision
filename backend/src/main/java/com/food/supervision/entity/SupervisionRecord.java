package com.food.supervision.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 监管检查记录实体类
 */
@Data
public class SupervisionRecord {
    private Long id;
    private Long targetUserId;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "Asia/Shanghai")
    private Date checkDate;

    private String checkType;
    /** 检查结果: pass-合格 fail-不合格 rectify-需整改 */
    private String checkResult;
    private String problemDesc;
    /** 整改状态: 0-无需整改 1-待整改 2-整改中 3-已整改 */
    private Integer rectifyStatus;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "Asia/Shanghai")
    private Date rectifyDeadline;

    private String rectifyResult;
    private Long supervisorId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date updateTime;

    /** 被检查单位名称（关联查询） */
    private String targetName;
    /** 检查人员名称（关联查询） */
    private String supervisorName;
}

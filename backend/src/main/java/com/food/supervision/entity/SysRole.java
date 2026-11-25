package com.food.supervision.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * 系统角色实体类
 */
@Data
public class SysRole {
    private Long id;
    private String roleName;
    private String roleKey;
    private String description;
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date updateTime;

    /** 角色拥有的菜单ID列表（非数据库字段） */
    private List<Long> menuIds;
}

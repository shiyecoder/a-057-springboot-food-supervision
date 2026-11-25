package com.food.supervision.entity;

import lombok.Data;

/**
 * 角色菜单关联实体类
 */
@Data
public class SysRoleMenu {
    private Long id;
    private Long roleId;
    private Long menuId;
}

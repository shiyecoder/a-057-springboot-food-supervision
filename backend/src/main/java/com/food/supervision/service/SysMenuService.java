package com.food.supervision.service;

import com.food.supervision.entity.SysMenu;

import java.util.List;

/**
 * 系统菜单Service接口
 */
public interface SysMenuService {

    /**
     * 根据ID查询菜单信息
     */
    SysMenu getById(Long id);

    /**
     * 查询所有菜单并构建树形结构
     */
    List<SysMenu> getAll();

    /**
     * 根据角色ID查询菜单并构建树形结构
     */
    List<SysMenu> getMenusByRoleId(Long roleId);

    /**
     * 保存菜单信息（新增或更新）
     */
    boolean save(SysMenu sysMenu);

    /**
     * 根据ID删除菜单
     */
    boolean deleteById(Long id);

    /**
     * 根据角色ID查询关联的菜单ID列表
     */
    List<Long> getMenuIdsByRoleId(Long roleId);
}

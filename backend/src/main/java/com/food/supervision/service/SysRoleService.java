package com.food.supervision.service;

import com.food.supervision.common.PageResult;
import com.food.supervision.entity.SysRole;

import java.util.List;

/**
 * 系统角色Service接口
 */
public interface SysRoleService {

    /**
     * 根据ID查询角色信息（包含菜单ID列表）
     */
    SysRole getById(Long id);

    /**
     * 分页条件查询角色列表
     */
    PageResult<SysRole> getList(int pageNum, int pageSize, String roleName, Integer status);

    /**
     * 查询所有角色
     */
    List<SysRole> getAll();

    /**
     * 保存角色信息（新增或更新）
     */
    boolean save(SysRole sysRole);

    /**
     * 根据ID删除角色
     */
    boolean deleteById(Long id);

    /**
     * 分配角色菜单权限，先删除旧的关联再插入新的
     */
    boolean assignMenus(Long roleId, List<Long> menuIds);
}

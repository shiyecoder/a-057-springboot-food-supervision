package com.food.supervision.mapper;

import com.food.supervision.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统菜单Mapper接口
 */
@Mapper
public interface SysMenuMapper {

    /**
     * 根据ID查询菜单
     */
    SysMenu selectById(@Param("id") Long id);

    /**
     * 查询所有菜单
     */
    List<SysMenu> selectAll();

    /**
     * 根据角色ID查询该角色拥有的菜单列表
     */
    List<SysMenu> selectByRoleId(@Param("roleId") Long roleId);

    /**
     * 根据父级菜单ID查询子菜单列表
     */
    List<SysMenu> selectByParentId(@Param("parentId") Long parentId);

    /**
     * 新增菜单
     */
    int insert(SysMenu sysMenu);

    /**
     * 更新菜单信息
     */
    int update(SysMenu sysMenu);

    /**
     * 根据ID删除菜单
     */
    int deleteById(@Param("id") Long id);
}

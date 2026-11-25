package com.food.supervision.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色菜单关联Mapper接口
 */
@Mapper
public interface SysRoleMenuMapper {

    /**
     * 根据角色ID查询关联的菜单ID列表
     */
    List<Long> selectByRoleId(@Param("roleId") Long roleId);

    /**
     * 批量插入角色与菜单的关联关系
     */
    int insertBatch(@Param("roleId") Long roleId, @Param("menuIds") List<Long> menuIds);

    /**
     * 根据角色ID删除所有关联的菜单
     */
    int deleteByRoleId(@Param("roleId") Long roleId);
}

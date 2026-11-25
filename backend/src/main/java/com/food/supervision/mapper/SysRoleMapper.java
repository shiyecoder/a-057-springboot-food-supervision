package com.food.supervision.mapper;

import com.food.supervision.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统角色Mapper接口
 */
@Mapper
public interface SysRoleMapper {

    /**
     * 根据ID查询角色
     */
    SysRole selectById(@Param("id") Long id);

    /**
     * 条件查询角色列表
     */
    List<SysRole> selectList(@Param("roleName") String roleName,
                             @Param("status") Integer status);

    /**
     * 查询所有角色
     */
    List<SysRole> selectAll();

    /**
     * 新增角色
     */
    int insert(SysRole sysRole);

    /**
     * 更新角色信息
     */
    int update(SysRole sysRole);

    /**
     * 根据ID删除角色
     */
    int deleteById(@Param("id") Long id);
}

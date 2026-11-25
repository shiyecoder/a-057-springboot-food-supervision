package com.food.supervision.mapper;

import com.food.supervision.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统用户Mapper接口
 */
@Mapper
public interface SysUserMapper {

    /**
     * 根据用户名查询用户
     */
    SysUser selectByUsername(@Param("username") String username);

    /**
     * 根据ID查询用户
     */
    SysUser selectById(@Param("id") Long id);

    /**
     * 条件查询用户列表
     */
    List<SysUser> selectList(@Param("username") String username,
                             @Param("realName") String realName,
                             @Param("roleId") Long roleId,
                             @Param("status") Integer status);

    /**
     * 查询所有用户
     */
    List<SysUser> selectAll();

    /**
     * 新增用户
     */
    int insert(SysUser sysUser);

    /**
     * 更新用户信息
     */
    int update(SysUser sysUser);

    /**
     * 根据ID删除用户
     */
    int deleteById(@Param("id") Long id);

    /**
     * 根据角色ID统计用户数量
     */
    int countByRoleId(@Param("roleId") Long roleId);
}

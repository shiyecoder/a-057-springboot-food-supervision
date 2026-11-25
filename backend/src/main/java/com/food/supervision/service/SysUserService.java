package com.food.supervision.service;

import com.food.supervision.common.PageResult;
import com.food.supervision.entity.SysUser;

import java.util.List;
import java.util.Map;

/**
 * 系统用户Service接口
 */
public interface SysUserService {

    /**
     * 用户登录，验证用户名和密码
     */
    SysUser login(String username, String password);

    /**
     * 用户注册，检查用户名是否存在并保存用户信息
     */
    boolean register(SysUser sysUser);

    /**
     * 根据ID查询用户信息
     */
    SysUser getById(Long id);

    /**
     * 分页条件查询用户列表
     */
    PageResult<SysUser> getList(int pageNum, int pageSize, String username, String realName, Long roleId, Integer status);

    /**
     * 保存用户信息（新增或更新）
     */
    boolean save(SysUser sysUser);

    /**
     * 根据ID删除用户
     */
    boolean deleteById(Long id);

    /**
     * 修改用户密码，需验证旧密码
     */
    boolean updatePassword(Long id, String oldPassword, String newPassword);

    /**
     * 更新用户个人信息（不修改密码）
     */
    boolean updateProfile(SysUser sysUser);

    /**
     * 按角色统计用户数量
     */
    List<Map<String, Object>> countByRoleId();
}

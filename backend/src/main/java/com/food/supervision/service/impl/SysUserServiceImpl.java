package com.food.supervision.service.impl;

import com.food.supervision.common.PageResult;
import com.food.supervision.entity.SysRole;
import com.food.supervision.entity.SysUser;
import com.food.supervision.mapper.SysRoleMapper;
import com.food.supervision.mapper.SysUserMapper;
import com.food.supervision.service.SysUserService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统用户Service实现类
 */
@Service
public class SysUserServiceImpl implements SysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysRoleMapper sysRoleMapper;

    /**
     * 用户登录，验证用户名和密码
     */
    @Override
    public SysUser login(String username, String password) {
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null) {
            return null;
        }
        String md5Password = DigestUtils.md5DigestAsHex(password.getBytes());
        if (!md5Password.equals(user.getPassword())) {
            return null;
        }
        return user;
    }

    /**
     * 用户注册，检查用户名是否存在并保存用户信息
     */
    @Override
    public boolean register(SysUser sysUser) {
        SysUser existUser = sysUserMapper.selectByUsername(sysUser.getUsername());
        if (existUser != null) {
            return false;
        }
        sysUser.setPassword(DigestUtils.md5DigestAsHex(sysUser.getPassword().getBytes()));
        if (sysUser.getStatus() == null) {
            sysUser.setStatus(1);
        }
        return sysUserMapper.insert(sysUser) > 0;
    }

    /**
     * 根据ID查询用户信息
     */
    @Override
    public SysUser getById(Long id) {
        return sysUserMapper.selectById(id);
    }

    /**
     * 分页条件查询用户列表
     */
    @Override
    public PageResult<SysUser> getList(int pageNum, int pageSize, String username, String realName, Long roleId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysUser> list = sysUserMapper.selectList(username, realName, roleId, status);
        PageInfo<SysUser> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageNum, pageSize);
    }

    /**
     * 保存用户信息（新增或更新）
     */
    @Override
    public boolean save(SysUser sysUser) {
        if (sysUser.getId() != null) {
            return sysUserMapper.update(sysUser) > 0;
        } else {
            sysUser.setPassword(DigestUtils.md5DigestAsHex(sysUser.getPassword().getBytes()));
            if (sysUser.getStatus() == null) {
                sysUser.setStatus(1);
            }
            return sysUserMapper.insert(sysUser) > 0;
        }
    }

    /**
     * 根据ID删除用户
     */
    @Override
    public boolean deleteById(Long id) {
        return sysUserMapper.deleteById(id) > 0;
    }

    /**
     * 修改用户密码，需验证旧密码
     */
    @Override
    public boolean updatePassword(Long id, String oldPassword, String newPassword) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            return false;
        }
        String md5OldPassword = DigestUtils.md5DigestAsHex(oldPassword.getBytes());
        if (!md5OldPassword.equals(user.getPassword())) {
            return false;
        }
        user.setPassword(DigestUtils.md5DigestAsHex(newPassword.getBytes()));
        return sysUserMapper.update(user) > 0;
    }

    /**
     * 更新用户个人信息（不修改密码）
     */
    @Override
    public boolean updateProfile(SysUser sysUser) {
        sysUser.setPassword(null);
        return sysUserMapper.update(sysUser) > 0;
    }

    /**
     * 按角色统计用户数量
     */
    @Override
    public List<Map<String, Object>> countByRoleId() {
        List<SysRole> roles = sysRoleMapper.selectAll();
        List<Map<String, Object>> result = new ArrayList<>();
        for (SysRole role : roles) {
            Map<String, Object> map = new HashMap<>();
            map.put("name", role.getRoleName());
            map.put("value", sysUserMapper.countByRoleId(role.getId()));
            result.add(map);
        }
        return result;
    }
}

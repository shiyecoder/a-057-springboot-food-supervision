package com.food.supervision.service.impl;

import com.food.supervision.common.PageResult;
import com.food.supervision.entity.SysRole;
import com.food.supervision.mapper.SysRoleMapper;
import com.food.supervision.mapper.SysRoleMenuMapper;
import com.food.supervision.service.SysRoleService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统角色Service实现类
 */
@Service
public class SysRoleServiceImpl implements SysRoleService {

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysRoleMenuMapper sysRoleMenuMapper;

    /**
     * 根据ID查询角色信息（包含菜单ID列表）
     */
    @Override
    public SysRole getById(Long id) {
        SysRole role = sysRoleMapper.selectById(id);
        if (role != null) {
            List<Long> menuIds = sysRoleMenuMapper.selectByRoleId(id);
            role.setMenuIds(menuIds);
        }
        return role;
    }

    /**
     * 分页条件查询角色列表
     */
    @Override
    public PageResult<SysRole> getList(int pageNum, int pageSize, String roleName, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysRole> list = sysRoleMapper.selectList(roleName, status);
        PageInfo<SysRole> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal(), pageNum, pageSize);
    }

    /**
     * 查询所有角色
     */
    @Override
    public List<SysRole> getAll() {
        return sysRoleMapper.selectAll();
    }

    /**
     * 保存角色信息（新增或更新）
     */
    @Override
    public boolean save(SysRole sysRole) {
        if (sysRole.getId() != null) {
            return sysRoleMapper.update(sysRole) > 0;
        } else {
            return sysRoleMapper.insert(sysRole) > 0;
        }
    }

    /**
     * 根据ID删除角色
     */
    @Override
    public boolean deleteById(Long id) {
        return sysRoleMapper.deleteById(id) > 0;
    }

    /**
     * 分配角色菜单权限，先删除旧的关联再插入新的
     */
    @Override
    public boolean assignMenus(Long roleId, List<Long> menuIds) {
        sysRoleMenuMapper.deleteByRoleId(roleId);
        if (menuIds != null && !menuIds.isEmpty()) {
            sysRoleMenuMapper.insertBatch(roleId, menuIds);
        }
        return true;
    }
}

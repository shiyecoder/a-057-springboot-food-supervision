package com.food.supervision.service.impl;

import com.food.supervision.entity.SysMenu;
import com.food.supervision.mapper.SysMenuMapper;
import com.food.supervision.mapper.SysRoleMenuMapper;
import com.food.supervision.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统菜单Service实现类
 */
@Service
public class SysMenuServiceImpl implements SysMenuService {

    @Autowired
    private SysMenuMapper sysMenuMapper;

    @Autowired
    private SysRoleMenuMapper sysRoleMenuMapper;

    /**
     * 根据ID查询菜单信息
     */
    @Override
    public SysMenu getById(Long id) {
        return sysMenuMapper.selectById(id);
    }

    /**
     * 查询所有菜单并构建树形结构
     */
    @Override
    public List<SysMenu> getAll() {
        List<SysMenu> allMenus = sysMenuMapper.selectAll();
        return buildTree(allMenus);
    }

    /**
     * 根据角色ID查询菜单并构建树形结构
     */
    @Override
    public List<SysMenu> getMenusByRoleId(Long roleId) {
        List<SysMenu> menus = sysMenuMapper.selectByRoleId(roleId);
        return buildTree(menus);
    }

    /**
     * 保存菜单信息（新增或更新）
     */
    @Override
    public boolean save(SysMenu sysMenu) {
        if (sysMenu.getId() != null) {
            return sysMenuMapper.update(sysMenu) > 0;
        } else {
            return sysMenuMapper.insert(sysMenu) > 0;
        }
    }

    /**
     * 根据ID删除菜单
     */
    @Override
    public boolean deleteById(Long id) {
        return sysMenuMapper.deleteById(id) > 0;
    }

    /**
     * 根据角色ID查询关联的菜单ID列表
     */
    @Override
    public List<Long> getMenuIdsByRoleId(Long roleId) {
        return sysRoleMenuMapper.selectByRoleId(roleId);
    }

    /**
     * 将平铺的菜单列表构建为树形结构
     */
    private List<SysMenu> buildTree(List<SysMenu> allMenus) {
        List<SysMenu> roots = allMenus.stream()
                .filter(menu -> menu.getParentId() == null || menu.getParentId() == 0)
                .collect(Collectors.toList());
        for (SysMenu root : roots) {
            root.setChildren(getChildren(root.getId(), allMenus));
        }
        return roots;
    }

    /**
     * 递归获取子菜单列表
     */
    private List<SysMenu> getChildren(Long parentId, List<SysMenu> allMenus) {
        List<SysMenu> children = allMenus.stream()
                .filter(menu -> parentId.equals(menu.getParentId()))
                .collect(Collectors.toList());
        for (SysMenu child : children) {
            child.setChildren(getChildren(child.getId(), allMenus));
        }
        return children;
    }
}

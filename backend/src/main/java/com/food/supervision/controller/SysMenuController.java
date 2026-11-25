package com.food.supervision.controller;

import com.food.supervision.common.Result;
import com.food.supervision.entity.SysMenu;
import com.food.supervision.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统菜单控制器
 * 处理菜单管理、菜单树形结构查询等相关请求
 */
@RestController
@RequestMapping("/api/menu")
@CrossOrigin
public class SysMenuController {

    @Autowired
    private SysMenuService sysMenuService;

    /**
     * 查询所有菜单（树形结构）
     */
    @GetMapping("/all")
    public Result<List<SysMenu>> all() {
        List<SysMenu> menus = sysMenuService.getAll();
        return Result.success(menus);
    }

    /**
     * 根据ID查询菜单信息
     */
    @GetMapping("/info/{id}")
    public Result<SysMenu> info(@PathVariable Long id) {
        SysMenu menu = sysMenuService.getById(id);
        return Result.success(menu);
    }

    /**
     * 根据角色ID查询菜单列表（树形结构）
     */
    @GetMapping("/listByRole/{roleId}")
    public Result<List<SysMenu>> listByRole(@PathVariable Long roleId) {
        List<SysMenu> menus = sysMenuService.getMenusByRoleId(roleId);
        return Result.success(menus);
    }

    /**
     * 根据角色ID查询关联的菜单ID列表
     */
    @GetMapping("/idsByRole/{roleId}")
    public Result<List<Long>> idsByRole(@PathVariable Long roleId) {
        List<Long> menuIds = sysMenuService.getMenuIdsByRoleId(roleId);
        return Result.success(menuIds);
    }

    /**
     * 保存菜单信息（新增或更新）
     */
    @PostMapping("/save")
    public Result<?> save(@RequestBody SysMenu sysMenu) {
        boolean success = sysMenuService.save(sysMenu);
        if (success) {
            return Result.success();
        }
        return Result.error("保存失败");
    }

    /**
     * 根据ID删除菜单
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        boolean success = sysMenuService.deleteById(id);
        if (success) {
            return Result.success();
        }
        return Result.error("删除失败");
    }
}

package com.food.supervision.controller;

import com.food.supervision.common.PageResult;
import com.food.supervision.common.Result;
import com.food.supervision.entity.SysRole;
import com.food.supervision.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 系统角色控制器
 * 处理角色管理、角色菜单分配等相关请求
 */
@RestController
@RequestMapping("/api/role")
@CrossOrigin
public class SysRoleController {

    @Autowired
    private SysRoleService sysRoleService;

    /**
     * 分页查询角色列表
     */
    @GetMapping("/list")
    public Result<PageResult<SysRole>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) Integer status) {
        PageResult<SysRole> pageResult = sysRoleService.getList(pageNum, pageSize, roleName, status);
        return Result.success(pageResult);
    }

    /**
     * 查询所有角色
     */
    @GetMapping("/all")
    public Result<List<SysRole>> all() {
        List<SysRole> roles = sysRoleService.getAll();
        return Result.success(roles);
    }

    /**
     * 根据ID查询角色信息
     */
    @GetMapping("/info/{id}")
    public Result<SysRole> info(@PathVariable Long id) {
        SysRole role = sysRoleService.getById(id);
        return Result.success(role);
    }

    /**
     * 保存角色信息（新增或更新）
     */
    @PostMapping("/save")
    public Result<?> save(@RequestBody SysRole sysRole) {
        boolean success = sysRoleService.save(sysRole);
        if (success) {
            return Result.success();
        }
        return Result.error("保存失败");
    }

    /**
     * 根据ID删除角色
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        boolean success = sysRoleService.deleteById(id);
        if (success) {
            return Result.success();
        }
        return Result.error("删除失败");
    }

    /**
     * 分配角色菜单权限
     */
    @SuppressWarnings("unchecked")
    @PostMapping("/assignMenus")
    public Result<?> assignMenus(@RequestBody Map<String, Object> params) {
        Long roleId = Long.parseLong(params.get("roleId").toString());
        List<?> rawIds = (List<?>) params.get("menuIds");
        List<Long> menuIds = rawIds != null
                ? rawIds.stream().map(id -> Long.parseLong(id.toString())).collect(java.util.stream.Collectors.toList())
                : new java.util.ArrayList<>();
        boolean success = sysRoleService.assignMenus(roleId, menuIds);
        if (success) {
            return Result.success();
        }
        return Result.error("分配菜单失败");
    }
}

package com.food.supervision.controller;

import com.food.supervision.common.PageResult;
import com.food.supervision.common.Result;
import com.food.supervision.entity.SysUser;
import com.food.supervision.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统用户控制器
 * 处理用户登录、注册、用户管理等相关请求
 */
@RestController
@RequestMapping("/api/user")
@CrossOrigin
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> loginForm) {
        String username = loginForm.get("username");
        String password = loginForm.get("password");
        SysUser user = sysUserService.login(username, password);
        if (user != null) {
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("username", user.getUsername());
            userInfo.put("realName", user.getRealName());
            userInfo.put("roleId", user.getRoleId());
            userInfo.put("roleName", user.getRoleName());
            userInfo.put("roleKey", user.getRoleKey());
            userInfo.put("avatar", user.getAvatar());
            return Result.success(userInfo);
        }
        return Result.error("用户名或密码错误");
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<?> register(@RequestBody SysUser sysUser) {
        boolean success = sysUserService.register(sysUser);
        if (success) {
            return Result.success();
        }
        return Result.error("注册失败，用户名已存在");
    }

    /**
     * 分页查询用户列表
     */
    @GetMapping("/list")
    public Result<PageResult<SysUser>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) Long roleId,
            @RequestParam(required = false) Integer status) {
        PageResult<SysUser> pageResult = sysUserService.getList(pageNum, pageSize, username, realName, roleId, status);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询用户信息
     */
    @GetMapping("/info/{id}")
    public Result<SysUser> info(@PathVariable Long id) {
        SysUser user = sysUserService.getById(id);
        return Result.success(user);
    }

    /**
     * 保存用户信息（新增或更新）
     */
    @PostMapping("/save")
    public Result<?> save(@RequestBody SysUser sysUser) {
        boolean success = sysUserService.save(sysUser);
        if (success) {
            return Result.success();
        }
        return Result.error("保存失败");
    }

    /**
     * 根据ID删除用户
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        boolean success = sysUserService.deleteById(id);
        if (success) {
            return Result.success();
        }
        return Result.error("删除失败");
    }

    /**
     * 修改用户密码
     */
    @PutMapping("/updatePassword")
    public Result<?> updatePassword(@RequestBody Map<String, String> params) {
        Long id = Long.parseLong(params.get("id"));
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        boolean success = sysUserService.updatePassword(id, oldPassword, newPassword);
        if (success) {
            return Result.success();
        }
        return Result.error("原密码错误");
    }

    /**
     * 更新用户个人信息
     */
    @PutMapping("/updateProfile")
    public Result<?> updateProfile(@RequestBody SysUser sysUser) {
        boolean success = sysUserService.updateProfile(sysUser);
        if (success) {
            return Result.success();
        }
        return Result.error("更新失败");
    }

    /**
     * 按角色统计用户数量
     */
    @GetMapping("/countByRole")
    public Result<List<Map<String, Object>>> countByRole() {
        List<Map<String, Object>> result = sysUserService.countByRoleId();
        return Result.success(result);
    }
}

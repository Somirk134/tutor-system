package com.tutorlink.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.secure.SaSecureUtil;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tutorlink.common.BizException;
import com.tutorlink.common.PageResult;
import com.tutorlink.common.Result;
import com.tutorlink.entity.SysAdmin;
import com.tutorlink.entity.SysMenu;
import com.tutorlink.entity.SysOperationLog;
import com.tutorlink.entity.SysRole;
import com.tutorlink.entity.SysSetting;
import com.tutorlink.mapper.SysAdminMapper;
import com.tutorlink.mapper.SysMenuMapper;
import com.tutorlink.mapper.SysOperationLogMapper;
import com.tutorlink.mapper.SysRoleMapper;
import com.tutorlink.mapper.SysSettingMapper;
import com.tutorlink.service.OpLogService;
import jakarta.annotation.Resource;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 系统管理：管理员 / 角色权限 / 菜单 / 操作日志 / 系统设置（仅超级管理员）
 */
@RestController
@RequestMapping("/admin/system")
@SaCheckPermission("system")
public class SystemController {

    /** 新增/重置的默认密码 admin123 */
    private static final String DEFAULT_PASSWORD_MD5 = SaSecureUtil.md5("admin123");

    @Resource
    private SysAdminMapper adminMapper;
    @Resource
    private SysRoleMapper roleMapper;
    @Resource
    private SysMenuMapper menuMapper;
    @Resource
    private SysOperationLogMapper logMapper;
    @Resource
    private SysSettingMapper settingMapper;
    @Resource
    private OpLogService opLogService;

    // ==================== 管理员账号 ====================

    /** 管理员分页，输出补充角色名 role 字段 */
    @GetMapping("/admins")
    public Result<PageResult<Map<String, Object>>> admins(@RequestParam(defaultValue = "1") long page,
                                                          @RequestParam(defaultValue = "10") long pageSize,
                                                          @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<SysAdmin> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(SysAdmin::getUsername, keyword).or().like(SysAdmin::getName, keyword));
        }
        qw.orderByAsc(SysAdmin::getId);
        Page<SysAdmin> result = adminMapper.selectPage(new Page<>(page, pageSize), qw);
        Map<Long, String> roleNames = roleMapper.selectList(null).stream()
                .collect(Collectors.toMap(SysRole::getId, SysRole::getName));
        List<Map<String, Object>> list = new ArrayList<>();
        for (SysAdmin admin : result.getRecords()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", admin.getId());
            item.put("username", admin.getUsername());
            item.put("name", admin.getName());
            item.put("roleId", admin.getRoleId());
            item.put("role", roleNames.getOrDefault(admin.getRoleId(), ""));
            item.put("phone", admin.getPhone());
            item.put("lastLogin", admin.getLastLogin());
            item.put("status", admin.getStatus());
            list.add(item);
        }
        return Result.ok(PageResult.of(list, result.getTotal()));
    }

    /** 新增管理员，未传密码时使用默认密码 admin123 */
    @PostMapping("/admins")
    public Result<SysAdmin> createAdmin(@RequestBody SysAdmin admin) {
        Long exist = adminMapper.selectCount(new LambdaQueryWrapper<SysAdmin>()
                .eq(SysAdmin::getUsername, admin.getUsername()));
        if (exist > 0) {
            throw new BizException("用户名已存在");
        }
        admin.setPassword(StringUtils.hasText(admin.getPassword())
                ? SaSecureUtil.md5(admin.getPassword()) : DEFAULT_PASSWORD_MD5);
        if (!StringUtils.hasText(admin.getStatus())) {
            admin.setStatus("启用");
        }
        adminMapper.insert(admin);
        opLogService.record("系统管理", "新增管理员（" + admin.getUsername() + "）");
        return Result.ok(admin);
    }

    /** 编辑管理员（不在此处修改密码） */
    @PutMapping("/admins/{id}")
    public Result<Void> updateAdmin(@PathVariable Long id, @RequestBody SysAdmin admin) {
        requireExist(adminMapper.selectById(id), "管理员不存在");
        admin.setId(id);
        admin.setPassword(null);
        adminMapper.updateById(admin);
        opLogService.record("系统管理", "编辑管理员（" + admin.getUsername() + "）");
        return Result.ok();
    }

    /** 启用/禁用，body: {status: 启用|禁用}；禁用后强制下线 */
    @PutMapping("/admins/{id}/status")
    public Result<Void> adminStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        SysAdmin admin = requireExist(adminMapper.selectById(id), "管理员不存在");
        if (StpUtil.getLoginIdAsLong() == id) {
            throw new BizException("不能操作当前登录账号");
        }
        admin.setStatus(body.get("status"));
        adminMapper.updateById(admin);
        if ("禁用".equals(body.get("status"))) {
            StpUtil.logout(id);
        }
        opLogService.record("系统管理", body.get("status") + "管理员（" + admin.getUsername() + "）");
        return Result.ok();
    }

    /** 重置密码为 admin123 */
    @PostMapping("/admins/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id) {
        SysAdmin admin = requireExist(adminMapper.selectById(id), "管理员不存在");
        admin.setPassword(DEFAULT_PASSWORD_MD5);
        adminMapper.updateById(admin);
        opLogService.record("系统管理", "重置管理员密码（" + admin.getUsername() + "）");
        return Result.ok();
    }

    @DeleteMapping("/admins/{id}")
    public Result<Void> deleteAdmin(@PathVariable Long id) {
        SysAdmin admin = requireExist(adminMapper.selectById(id), "管理员不存在");
        if (StpUtil.getLoginIdAsLong() == id) {
            throw new BizException("不能删除当前登录账号");
        }
        adminMapper.deleteById(id);
        StpUtil.logout(id);
        opLogService.record("系统管理", "删除管理员（" + admin.getUsername() + "）");
        return Result.ok();
    }

    // ==================== 角色权限 ====================

    @GetMapping("/roles")
    public Result<List<SysRole>> roles() {
        return Result.ok(roleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                .orderByAsc(SysRole::getId)));
    }

    @PostMapping("/roles")
    public Result<SysRole> createRole(@RequestBody SysRole role) {
        Long exist = roleMapper.selectCount(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getCode, role.getCode()));
        if (exist > 0) {
            throw new BizException("角色编码已存在");
        }
        if (role.getMemberCount() == null) {
            role.setMemberCount(0);
        }
        roleMapper.insert(role);
        opLogService.record("角色权限", "新增角色（" + role.getName() + "）");
        return Result.ok(role);
    }

    @PutMapping("/roles/{id}")
    public Result<Void> updateRole(@PathVariable Long id, @RequestBody SysRole role) {
        requireExist(roleMapper.selectById(id), "角色不存在");
        role.setId(id);
        roleMapper.updateById(role);
        opLogService.record("角色权限", "编辑角色权限（" + role.getName() + "）");
        return Result.ok();
    }

    @DeleteMapping("/roles/{id}")
    public Result<Void> deleteRole(@PathVariable Long id) {
        SysRole role = requireExist(roleMapper.selectById(id), "角色不存在");
        Long used = adminMapper.selectCount(new LambdaQueryWrapper<SysAdmin>()
                .eq(SysAdmin::getRoleId, id));
        if (used > 0) {
            throw new BizException("该角色下存在管理员账号，无法删除");
        }
        roleMapper.deleteById(id);
        opLogService.record("角色权限", "删除角色（" + role.getName() + "）");
        return Result.ok();
    }

    // ==================== 菜单管理 ====================

    /** 菜单树（parentId=0 为根节点，按 sort 排序） */
    @GetMapping("/menus")
    public Result<List<SysMenu>> menus() {
        List<SysMenu> all = menuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                .orderByAsc(SysMenu::getSort));
        Map<Long, SysMenu> byId = all.stream()
                .collect(Collectors.toMap(SysMenu::getId, Function.identity(), (a, b) -> a, HashMap::new));
        List<SysMenu> roots = new ArrayList<>();
        for (SysMenu node : all) {
            if (node.getParentId() == null || node.getParentId() == 0) {
                node.setParentId(null);
                roots.add(node);
                continue;
            }
            SysMenu parent = byId.get(node.getParentId());
            if (parent != null) {
                if (parent.getChildren() == null) {
                    parent.setChildren(new ArrayList<>());
                }
                parent.getChildren().add(node);
            }
        }
        return Result.ok(roots);
    }

    /** 启用/停用菜单，body: {status: 启用|停用} */
    @PutMapping("/menus/{id}/status")
    public Result<Void> menuStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        SysMenu menu = requireExist(menuMapper.selectById(id), "菜单不存在");
        menu.setStatus(body.get("status"));
        menuMapper.updateById(menu);
        opLogService.record("系统管理", body.get("status") + "菜单（" + menu.getName() + "）");
        return Result.ok();
    }

    // ==================== 操作日志 ====================

    @GetMapping("/logs")
    public Result<PageResult<SysOperationLog>> logs(@RequestParam(defaultValue = "1") long page,
                                                    @RequestParam(defaultValue = "10") long pageSize,
                                                    @RequestParam(required = false) String keyword,
                                                    @RequestParam(required = false) String module) {
        LambdaQueryWrapper<SysOperationLog> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(SysOperationLog::getOperator, keyword)
                    .or().like(SysOperationLog::getAction, keyword));
        }
        qw.eq(StringUtils.hasText(module), SysOperationLog::getModule, module)
                .orderByDesc(SysOperationLog::getTime)
                .orderByDesc(SysOperationLog::getId);
        return Result.ok(PageResult.of(logMapper.selectPage(new Page<>(page, pageSize), qw)));
    }

    // ==================== 系统设置 ====================

    @GetMapping("/settings")
    public Result<SysSetting> settings() {
        return Result.ok(settingMapper.selectById(1L));
    }

    @PutMapping("/settings")
    public Result<Void> updateSettings(@RequestBody SysSetting setting) {
        setting.setId(1L);
        settingMapper.updateById(setting);
        opLogService.record("系统设置", "修改系统设置");
        return Result.ok();
    }

    private <T> T requireExist(T entity, String message) {
        if (entity == null) {
            throw new BizException(message);
        }
        return entity;
    }
}

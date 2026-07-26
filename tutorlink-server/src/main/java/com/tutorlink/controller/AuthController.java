package com.tutorlink.controller;

import cn.dev33.satoken.secure.SaSecureUtil;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tutorlink.common.BizException;
import com.tutorlink.common.Result;
import com.tutorlink.entity.SysAdmin;
import com.tutorlink.entity.SysRole;
import com.tutorlink.mapper.SysAdminMapper;
import com.tutorlink.mapper.SysRoleMapper;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 登录认证
 */
@RestController
@RequestMapping("/admin/auth")
public class AuthController {

    @Resource
    private SysAdminMapper adminMapper;
    @Resource
    private SysRoleMapper roleMapper;

    /** 管理员登录 */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        if (username == null || password == null) {
            throw new BizException("请输入账号和密码");
        }
        SysAdmin admin = adminMapper.selectOne(new LambdaQueryWrapper<SysAdmin>()
                .eq(SysAdmin::getUsername, username));
        if (admin == null || !SaSecureUtil.md5(password).equals(admin.getPassword())) {
            throw new BizException("账号或密码错误");
        }
        if (!"启用".equals(admin.getStatus())) {
            throw new BizException("账号已被禁用，请联系管理员");
        }
        StpUtil.login(admin.getId());
        // 更新最后登录时间
        admin.setLastLogin(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        adminMapper.updateById(admin);

        Map<String, Object> data = buildAdminInfo(admin);
        data.put("token", StpUtil.getTokenValue());
        return Result.ok(data);
    }

    /** 退出登录 */
    @PostMapping("/logout")
    public Result<Void> logout() {
        StpUtil.logout();
        return Result.ok();
    }

    /** 当前登录管理员信息 */
    @GetMapping("/info")
    public Result<Map<String, Object>> info() {
        SysAdmin admin = adminMapper.selectById(StpUtil.getLoginIdAsLong());
        if (admin == null) {
            throw new BizException(401, "登录信息已失效");
        }
        return Result.ok(buildAdminInfo(admin));
    }

    /** 修改当前管理员基本资料（姓名/手机号） */
    @PutMapping("/profile")
    public Result<Map<String, Object>> updateProfile(@RequestBody Map<String, String> body) {
        SysAdmin admin = adminMapper.selectById(StpUtil.getLoginIdAsLong());
        if (admin == null) {
            throw new BizException(401, "登录信息已失效");
        }
        String name = body.get("name");
        if (name == null || name.trim().isEmpty()) {
            throw new BizException("姓名不能为空");
        }
        admin.setName(name.trim());
        admin.setPhone(body.getOrDefault("phone", admin.getPhone()));
        adminMapper.updateById(admin);
        return Result.ok(buildAdminInfo(admin));
    }

    /** 修改当前管理员密码，成功后强制重新登录 */
    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestBody Map<String, String> body) {
        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");
        if (oldPassword == null || newPassword == null) {
            throw new BizException("请输入原密码和新密码");
        }
        if (newPassword.length() < 6 || newPassword.length() > 20) {
            throw new BizException("新密码长度需为 6-20 位");
        }
        SysAdmin admin = adminMapper.selectById(StpUtil.getLoginIdAsLong());
        if (admin == null) {
            throw new BizException(401, "登录信息已失效");
        }
        if (!SaSecureUtil.md5(oldPassword).equals(admin.getPassword())) {
            throw new BizException("原密码不正确");
        }
        admin.setPassword(SaSecureUtil.md5(newPassword));
        adminMapper.updateById(admin);
        StpUtil.logout();
        return Result.ok();
    }

    private Map<String, Object> buildAdminInfo(SysAdmin admin) {
        SysRole role = roleMapper.selectById(admin.getRoleId());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", admin.getId());
        data.put("username", admin.getUsername());
        data.put("name", admin.getName());
        data.put("role", role == null ? "" : role.getName());
        data.put("roleCode", role == null ? "" : role.getCode());
        data.put("perms", role == null ? null : role.getPerms());
        data.put("phone", admin.getPhone());
        data.put("lastLogin", admin.getLastLogin());
        return data;
    }
}

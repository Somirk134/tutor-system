package com.tutorlink.config;

import cn.dev33.satoken.stp.StpInterface;
import com.tutorlink.entity.SysAdmin;
import com.tutorlink.entity.SysRole;
import com.tutorlink.mapper.SysAdminMapper;
import com.tutorlink.mapper.SysRoleMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * Sa-Token 权限数据源：管理员 -> 角色 -> 权限编码列表（"*" 表示全部权限）
 * 小程序用户 loginId 带 "mini:" 前缀，不参与管理端角色权限体系
 */
@Component
public class StpInterfaceImpl implements StpInterface {

    @Resource
    private SysAdminMapper sysAdminMapper;
    @Resource
    private SysRoleMapper sysRoleMapper;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        SysRole role = findRole(loginId);
        return role == null || role.getPerms() == null ? Collections.emptyList() : role.getPerms();
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        SysRole role = findRole(loginId);
        return role == null ? Collections.emptyList() : List.of(role.getCode());
    }

    private SysRole findRole(Object loginId) {
        String id = String.valueOf(loginId);
        // 小程序用户不对应管理员角色
        if (id.startsWith("mini:")) {
            return null;
        }
        SysAdmin admin = sysAdminMapper.selectById(id);
        return admin == null ? null : sysRoleMapper.selectById(admin.getRoleId());
    }
}

package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.util.List;

/**
 * 角色（RBAC）
 */
@Data
@TableName(value = "sys_role", autoResultMap = true)
public class SysRole {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String code;
    @TableField("`desc`")
    private String desc;
    private Integer memberCount;
    /** 权限名称列表（页面展示用） */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> permissions;
    /** 权限编码列表（鉴权用，"*" 为全部） */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> perms;
}

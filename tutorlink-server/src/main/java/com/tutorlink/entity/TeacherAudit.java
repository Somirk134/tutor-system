package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.util.List;

/**
 * 教师认证审核
 */
@Data
@TableName(value = "teacher_audit", autoResultMap = true)
public class TeacherAudit {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String phone;
    private String idCard;
    private String school;
    private String education;
    private String major;
    /** 资质证书 */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> certificates;
    private String experience;
    /** 荣誉证明 */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> honors;
    private String submitTime;
    /** 待审核/已通过/已拒绝/待补充 */
    private String status;
    private String remark;
    /** 提交申请的小程序用户 wx_user.id，管理后台录入的为空 */
    private Long wxUserId;
}

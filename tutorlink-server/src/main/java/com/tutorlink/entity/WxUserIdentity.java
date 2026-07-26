package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 小程序用户-身份绑定（一人可多身份）
 */
@Data
@TableName(value = "wx_user_identity", autoResultMap = true)
public class WxUserIdentity {

    @TableId(type = IdType.AUTO)
    private Long id;
    /** wx_user.id */
    private Long userId;
    /** 身份:parent/teacher/student */
    private String role;
    /** 关联业务表主键：parent.id / teacher.id / student.id */
    private Long refId;
    /** 家长身份的孩子列表 [{studentId, name, grade}] */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> children;
    /** 家长当前选中的孩子 student.id */
    private Long currentStudentId;
    private String createTime;
}

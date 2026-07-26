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
 * 家长
 */
@Data
@TableName(value = "parent", autoResultMap = true)
public class Parent {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String avatar;
    private String nickname;
    private String phone;
    private Integer childrenCount;
    private String totalSpent;
    private String registerTime;
    private String status;
    /** 孩子信息 [{name, age, grade, study}] */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> children;
    private Integer orderCount;
    private Integer boughtCourses;
    /** 小程序预留 */
    private String openid;
}

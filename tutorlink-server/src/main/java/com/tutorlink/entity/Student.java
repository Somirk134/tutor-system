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
 * 学生
 */
@Data
@TableName(value = "student", autoResultMap = true)
public class Student {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String avatar;
    private String nickname;
    private String name;
    private String phone;
    private Integer age;
    private String school;
    private String grade;
    private String registerTime;
    private String status;
    private Integer boughtCourses;
    private Integer studyHours;
    private Integer finishedCourses;
    private Integer orderCount;
    private String totalSpent;
    /** 成绩记录 [{subject, score}] */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> scores;
    /** 最近订单 [{orderNo, course, amount, time}] */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> recentOrders;
    /** 小程序预留 */
    private String openid;
}

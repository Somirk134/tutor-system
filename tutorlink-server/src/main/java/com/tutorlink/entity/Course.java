package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 课程
 */
@Data
@TableName(value = "course", autoResultMap = true)
public class Course {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String teacher;
    private String subject;
    private String grade;
    /** 价格展示字符串，如 ¥150/小时 */
    private String price;
    /** 小程序预留 */
    private BigDecimal priceNum;
    private Integer hours;
    private String mode;
    /** 待审核/已上线/已拒绝/已下架 */
    private String status;
    private String publishTime;
    private String intro;
    private Integer students;
    /** 课程标签（小程序展示） */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> tags;
    /** 课程大纲（小程序展示） */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> outline;
    /** 小程序预留 */
    private String cover;
}

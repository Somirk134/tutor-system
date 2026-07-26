package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 教师
 */
@Data
@TableName(value = "teacher", autoResultMap = true)
public class Teacher {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String avatar;
    private String name;
    private String education;
    private String school;
    private String major;
    /** 教授科目 */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> subjects;
    private String certStatus;
    private BigDecimal rating;
    private Integer orderCount;
    private String income;
    private String idCard;
    private String phone;
    private Integer teachYears;
    private String serviceArea;
    private String intro;
    private Integer students;
    private Integer finishedOrders;
    private BigDecimal avgRating;
    /** 认证材料 */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> certFiles;
    /** 学生评价 [{user, rating, content, reply}] */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> reviews;
    /** 近期评分（小程序展示） */
    private BigDecimal rate2;
    /** 课时价 元/小时（小程序展示） */
    private Integer price;
    /** 特色标签（小程序展示） */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> tags;
    /** 小程序预留 */
    private String openid;
}

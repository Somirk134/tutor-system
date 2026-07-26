package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 评价
 */
@Data
@TableName("review")
public class Review {

    @TableId(type = IdType.AUTO)
    private Long id;
    /** 前端字段名为 user，列名 user_name 避免保留字 */
    @TableField("user_name")
    private String user;
    private String role;
    private String teacher;
    private String course;
    private Integer rating;
    private String content;
    private String time;
    /** 正常/已标记 */
    private String status;
    private String reply;
}

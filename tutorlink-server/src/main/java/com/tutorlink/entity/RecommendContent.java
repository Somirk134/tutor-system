package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 精选内容推荐
 */
@Data
@TableName("recommend_content")
public class RecommendContent {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    /** 学习攻略/家庭教育 */
    private String type;
    /** 前端字段名为 views，列名 view_count 避免保留字 */
    @TableField("view_count")
    private Integer views;
    private Integer sort;
    /** 推荐中/已暂停 */
    private String status;
}

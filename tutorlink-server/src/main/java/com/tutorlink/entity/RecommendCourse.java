package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 热门课程推荐
 */
@Data
@TableName("recommend_course")
public class RecommendCourse {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String teacher;
    private String price;
    private Integer students;
    private Integer sort;
    /** 推荐中/已暂停 */
    private String status;
}

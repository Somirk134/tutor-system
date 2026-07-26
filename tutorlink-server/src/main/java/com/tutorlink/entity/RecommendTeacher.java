package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 推荐教师
 */
@Data
@TableName("recommend_teacher")
public class RecommendTeacher {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String subjects;
    private BigDecimal rating;
    private Integer orderCount;
    private Integer sort;
    /** 推荐中/已暂停 */
    private String status;
}

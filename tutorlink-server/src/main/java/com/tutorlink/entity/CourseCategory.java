package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

/**
 * 课程分类（学段-科目两级）
 */
@Data
@TableName("course_category")
public class CourseCategory {

    @TableId(type = IdType.INPUT)
    private Long id;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Long parentId;
    private String name;
    private Integer sort;
    private String status;
    private Integer courseCount;

    /** 子分类（树形组装用） */
    @TableField(exist = false)
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<CourseCategory> children;
}

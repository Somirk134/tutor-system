package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.util.LinkedHashMap;
import java.util.List;

/**
 * 学习报告
 */
@Data
@TableName(value = "report", autoResultMap = true)
public class Report {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String student;
    private String grade;
    private String course;
    private String teacher;
    private String period;
    private Integer progress;
    private Integer finishedLessons;
    private Integer totalLessons;
    /** 成绩变化 [78,82,85,92] */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Integer> scoreTrend;
    /** 成绩标签 ["第1次月考",...] */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> scoreLabels;
    /** 能力分析 {基础知识:88,...}，保持插入顺序 */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private LinkedHashMap<String, Integer> ability;
    private String comment;
}

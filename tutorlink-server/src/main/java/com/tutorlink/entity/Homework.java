package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.util.List;

/**
 * 课后作业
 */
@Data
@TableName(value = "homework", autoResultMap = true)
public class Homework {

    @TableId(type = IdType.AUTO)
    private Long id;
    /** 关联课堂编号 */
    private String lessonNo;
    private String course;
    private String student;
    private String teacher;
    /** 作业要求 */
    private String requirement;
    private String submitTime;
    /** 已提交/未提交 */
    private String submitStatus;
    /** 已批改/待批改 */
    private String reviewStatus;
    /** 提交附件文件名列表 */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> attachments;
    /** 批改批语 */
    private String remark;
}

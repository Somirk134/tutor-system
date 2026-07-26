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
 * 课堂记录
 */
@Data
@TableName(value = "lesson", autoResultMap = true)
public class Lesson {

    @TableId(type = IdType.AUTO)
    private Long id;
    /** 课堂编号 */
    private String lessonNo;
    private String teacher;
    private String student;
    private String course;
    private String classTime;
    /** 授课方式（腾讯会议） */
    private String method;
    /** 腾讯会议号 */
    private String meetingId;
    /** 已签到/未签到/待上课 */
    private String signStatus;
    /** 已完成/进行中/未开始/已取消 */
    private String finishStatus;
    private String feedback;
    /** 课堂记录 {content,rating,comment,homework}，未填写为 null */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private LinkedHashMap<String, Object> record;
    /** 课堂资料文件名列表 */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> materials;
    /** 学习报告状态:已生成/未生成 */
    private String reportStatus;
}

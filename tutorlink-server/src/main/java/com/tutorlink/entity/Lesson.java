package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 上课记录
 */
@Data
@TableName("lesson")
public class Lesson {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String teacher;
    private String student;
    private String course;
    private String classTime;
    /** 已签到/未签到/待上课 */
    private String signStatus;
    /** 已完成/进行中/未开始/已取消 */
    private String finishStatus;
    private String feedback;
}

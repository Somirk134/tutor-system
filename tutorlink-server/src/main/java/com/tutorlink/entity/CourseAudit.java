package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 课程审核
 */
@Data
@TableName("course_audit")
public class CourseAudit {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String teacher;
    private String subject;
    private String grade;
    private String price;
    private Integer hours;
    private String intro;
    private String cover;
    private String submitTime;
    /** 待审核/已上线/已拒绝 */
    private String status;
    private String remark;
}

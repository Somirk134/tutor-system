package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 学生练习记录
 */
@Data
@TableName("practice_record")
public class PracticeRecord {

    @TableId(type = IdType.AUTO)
    private Long id;
    /** student.id */
    private Long studentId;
    /** 练习名称，如 每日一练 */
    private String name;
    private String subject;
    /** 题目数量 */
    private Integer questionCount;
    /** 正确数量 */
    private Integer correctCount;
    /** 用时，如 12分钟 */
    private String duration;
    private String practiceTime;
}

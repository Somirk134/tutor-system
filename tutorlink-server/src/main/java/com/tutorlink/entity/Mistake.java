package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 学生错题本
 */
@Data
@TableName(value = "mistake", autoResultMap = true)
public class Mistake {

    @TableId(type = IdType.AUTO)
    private Long id;
    /** student.id */
    private Long studentId;
    private String subject;
    private String question;
    /** 选项 [{key, text, right, wrong}] */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> options;
    /** 收录日期，如 2024.05.20 */
    private String date;
    private String analysis;
}

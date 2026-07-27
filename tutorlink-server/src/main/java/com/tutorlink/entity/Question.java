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
 * 练习题库
 */
@Data
@TableName(value = "question", autoResultMap = true)
public class Question {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String subject;
    /** 知识点 */
    private String topic;
    /** 题干 */
    private String stem;
    /** 选项 [{key, text}] */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> options;
    /** 正确选项 key */
    private String answer;
    private String analysis;
}

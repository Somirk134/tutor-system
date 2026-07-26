package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

/**
 * 统计快照（数据概览/财务统计的聚合数据）
 */
@Data
@TableName(value = "stat_snapshot", autoResultMap = true)
public class StatSnapshot {

    @TableId(type = IdType.INPUT)
    private String dataKey;
    /** 快照 JSON 内容（数组或对象） */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Object dataJson;
}

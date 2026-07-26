package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

/**
 * 排课
 */
@Data
@TableName("schedule")
public class Schedule {

    @TableId(type = IdType.AUTO)
    @JsonIgnore
    private Long id;
    /** 上课日期 yyyy-MM-dd（作为课表 map 的 key，不在数组项中输出） */
    @JsonIgnore
    private String lessonDate;
    private String teacher;
    private String student;
    private String course;
    private String time;
    /** 已完成/进行中/待上课 */
    private String status;
}

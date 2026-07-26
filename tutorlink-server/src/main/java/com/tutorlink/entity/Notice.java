package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 公告
 */
@Data
@TableName("notice")
public class Notice {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    /** 平台公告/活动通知/系统消息 */
    private String type;
    /** 前端字段名为 top，列名 is_top 避免保留字 */
    @TableField("is_top")
    private Boolean top;
    private String content;
    private String publisher;
    private String publishTime;
    /** 已发布/草稿 */
    private String status;
}

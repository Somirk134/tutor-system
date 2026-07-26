package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 站内消息（三端通用）
 */
@Data
@TableName("message")
public class Message {

    @TableId(type = IdType.AUTO)
    private Long id;
    /** 接收身份:parent/teacher/student */
    private String role;
    /** 接收方业务主键：parent.id / teacher.id / student.id */
    private Long refId;
    /** 消息分类:系统/订单/课程/互动 */
    private String type;
    /** 展示图标（tl-icon 名称） */
    private String icon;
    private String title;
    private String content;
    /** 展示时间，如 18:30 / 昨天 / 05-20 */
    private String time;
    /** 是否已读 0/1 */
    private Integer isRead;
}

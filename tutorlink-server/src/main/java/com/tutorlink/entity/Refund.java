package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 退款申请
 */
@Data
@TableName("refund")
public class Refund {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String refundNo;
    private String orderNo;
    /** 前端字段名为 user，列名 user_name 避免保留字 */
    @TableField("user_name")
    private String user;
    private String teacher;
    private String course;
    private String amount;
    private String reason;
    private String applyTime;
    /** 待审核/已同意/已退款/已拒绝 */
    private String status;
    private String remark;
}

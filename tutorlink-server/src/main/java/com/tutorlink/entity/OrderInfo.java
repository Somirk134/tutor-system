package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单（表名 t_order 避免 MySQL 保留字）
 */
@Data
@TableName("t_order")
public class OrderInfo {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private String student;
    private String parent;
    private String teacher;
    private String course;
    /** 金额展示字符串，如 ¥150.00 */
    private String amount;
    /** 小程序预留 */
    private BigDecimal amountNum;
    /** 待支付/待确认/进行中/已完成/退款中/已取消 */
    private String status;
    private String createTime;
    private Integer hours;
    private String classTime;
    private String payWay;
    private String payTime;
}

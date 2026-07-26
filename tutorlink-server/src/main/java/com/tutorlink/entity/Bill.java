package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 交易流水
 */
@Data
@TableName("bill")
public class Bill {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String billNo;
    private String orderNo;
    /** 金额带正负号，如 +¥180.00 */
    private String amount;
    /** 课程收入/平台服务费/教师提现/订单退款 */
    private String type;
    private String time;
}

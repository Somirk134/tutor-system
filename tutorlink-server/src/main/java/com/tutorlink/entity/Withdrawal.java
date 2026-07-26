package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 教师提现
 */
@Data
@TableName("withdrawal")
public class Withdrawal {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String withdrawNo;
    private String teacher;
    /** 金额展示字符串，如 ¥12,500.00 */
    private String amount;
    /** 小程序预留 */
    private BigDecimal amountNum;
    private String bankCard;
    private String applyTime;
    /** 待审核/待打款/已打款/已拒绝 */
    private String status;
    private String remark;
}

package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 系统设置（单行记录，id 固定为 1）
 */
@Data
@TableName("sys_setting")
public class SysSetting {

    @TableId(type = IdType.INPUT)
    @JsonIgnore
    private Long id;
    private String platformName;
    private String platformLogo;
    private String servicePhone;
    private String serviceTime;
    private Integer serviceFeeRate;
    private Integer withdrawMin;
    private BigDecimal withdrawFeeRate;
    private Integer autoConfirmDays;
    private Integer refundAuditDays;
    private Boolean teacherAuditNotice;
    private Boolean courseAuditNotice;
    private Boolean orderNotice;
    private Boolean maintenanceMode;
}

package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 家长收藏的老师（冗余展示字段，保证列表视觉与收藏时一致）
 */
@Data
@TableName("favorite")
public class Favorite {

    @TableId(type = IdType.AUTO)
    private Long id;
    /** 所属家长 parent.id（演示用户统一绑定种子家长账号） */
    private Long parentId;
    /** teacher.id */
    private Long teacherId;
    private String name;
    private String school;
    private String subject;
    /** 综合评分 */
    private BigDecimal rate;
    /** 近期评分 */
    private BigDecimal rate2;
    /** 教龄(年) */
    private Integer exp;
    /** 学生数 */
    private Integer students;
    /** 课时价(元/小时) */
    private Integer price;
    private String createTime;
}

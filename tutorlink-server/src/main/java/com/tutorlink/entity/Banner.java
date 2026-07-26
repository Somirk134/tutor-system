package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 轮播图
 */
@Data
@TableName("banner")
public class Banner {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String image;
    /** 活动页面/教师列表/课程详情 */
    private String linkType;
    private String link;
    private Integer sort;
    /** 已上线/已下线 */
    private String status;
    private String startTime;
    private String endTime;
}

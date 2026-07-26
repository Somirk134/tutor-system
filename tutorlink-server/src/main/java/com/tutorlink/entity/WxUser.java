package com.tutorlink.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 小程序用户（微信登录）
 */
@Data
@TableName("wx_user")
public class WxUser {

    @TableId(type = IdType.AUTO)
    private Long id;
    /** 微信 openid（mock 模式由登录 code 生成） */
    private String openid;
    private String nickname;
    private String avatar;
    private String phone;
    /** 当前使用身份:parent/teacher/student，未选择为空 */
    private String role;
    private String createTime;
}

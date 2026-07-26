package com.tutorlink.controller.mini;

import cn.dev33.satoken.stp.StpUtil;
import com.tutorlink.common.BizException;

/**
 * 小程序端登录态辅助：loginId 统一带 "mini:" 前缀，与管理端账号隔离
 */
public final class MiniAuthHelper {

    private static final String LOGIN_PREFIX = "mini:";

    private MiniAuthHelper() {
    }

    /** 小程序用户登录，返回 token */
    public static String login(Long wxUserId) {
        StpUtil.login(LOGIN_PREFIX + wxUserId);
        return StpUtil.getTokenValue();
    }

    /** 当前登录的小程序用户 id */
    public static Long currentUserId() {
        String loginId = StpUtil.getLoginIdAsString();
        if (!loginId.startsWith(LOGIN_PREFIX)) {
            throw new BizException(401, "请使用小程序账号登录");
        }
        return Long.parseLong(loginId.substring(LOGIN_PREFIX.length()));
    }
}

package com.tutorlink.common;

import lombok.Data;

/**
 * 统一响应体 {code, message, data}
 */
@Data
public class Result<T> {

    /** 200 成功；401 未登录；403 无权限；500 业务/系统异常 */
    private int code;
    private String message;
    private T data;

    public static <T> Result<T> ok() {
        return ok(null);
    }

    public static <T> Result<T> ok(T data) {
        Result<T> r = new Result<>();
        r.code = 200;
        r.message = "success";
        r.data = data;
        return r;
    }

    public static <T> Result<T> error(int code, String message) {
        Result<T> r = new Result<>();
        r.code = code;
        r.message = message;
        return r;
    }
}

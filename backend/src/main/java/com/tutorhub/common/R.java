package com.tutorhub.common;

import lombok.Data;

/**
 * 统一响应体，code=0 表示成功
 */
@Data
public class R<T> {

    private int code;
    private String msg;
    private T data;

    private R() {
    }

    public static <T> R<T> ok() {
        return ok(null);
    }

    public static <T> R<T> ok(T data) {
        R<T> r = new R<>();
        r.code = ResultCode.SUCCESS.getCode();
        r.msg = ResultCode.SUCCESS.getMsg();
        r.data = data;
        return r;
    }

    public static <T> R<T> fail(String msg) {
        return fail(ResultCode.SERVER_ERROR.getCode(), msg);
    }

    public static <T> R<T> fail(int code, String msg) {
        R<T> r = new R<>();
        r.code = code;
        r.msg = msg;
        return r;
    }
}

package com.example.demo.common;

public enum ResultCode {
    SUCCESS(200, "操作成功"),
    // 新增以下状态码
    USER_HAS_EXISTED(4001, "该用户名已被注册"),
    USER_NOT_EXIST(4002, "该用户不存在"),
    USER_NOT_LOGIN(401, "未登录，请先登录"),
    PASSWORD_ERROR(4003, "账号或密码错误");

    private final Integer code;
    private final String msg;

    ResultCode(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Integer getCode() { return code; }
    public String getMsg() { return msg; }
}

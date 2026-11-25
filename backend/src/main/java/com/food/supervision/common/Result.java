package com.food.supervision.common;

import lombok.Data;

/**
 * 统一响应结果封装类
 * 所有接口统一使用此类返回数据，保证前后端交互格式一致
 */
@Data
public class Result<T> {
    /** 状态码：200成功，其他失败 */
    private int code;
    /** 提示信息 */
    private String message;
    /** 返回数据 */
    private T data;

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("操作成功");
        result.setData(data);
        return result;
    }

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> error(String message) {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMessage(message);
        return result;
    }

    public static <T> Result<T> error(int code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }
}

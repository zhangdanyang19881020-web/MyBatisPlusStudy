package com.study.mybatisplus.common;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {

    // 业务状态码
    private Integer code;

    // 响应消息
    private String message;

    // 响应数据
    private T data;

    // 成功：携带数据
    public static <T> Result<T> success(T data) {

        return new Result<>(
                200,
                "操作成功",
                data
        );
    }

    // 成功：不携带数据
    public static <T> Result<T> success() {

        return new Result<>(
                200,
                "操作成功",
                null
        );
    }

    // 失败：自定义提示信息
    public static <T> Result<T> error(String message) {

        return new Result<>(
                500,
                message,
                null
        );
    }

    // 失败：自定义状态码和提示信息
    public static <T> Result<T> error(
            Integer code,
            String message) {

        return new Result<>(
                code,
                message,
                null
        );
    }
}
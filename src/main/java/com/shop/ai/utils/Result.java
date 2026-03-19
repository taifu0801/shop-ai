package com.shop.ai.utils;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一返回结果类
 *
 * 用于统一封装API接口的返回格式
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
@Data
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 是否成功
     */
    private boolean success;

    /**
     * 返回消息
     */
    private String message;

    /**
     * 返回数据
     */
    private T data;

    /**
     * 错误码
     */
    private String errorCode;

    /**
     * 成功返回（无数据）
     */
    public static Result<Void> success() {
        return new Result<>(true, "操作成功", null, null);
    }

    /**
     * 成功返回（有数据）
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(true, "操作成功", data, null);
    }

    /**
     * 成功返回（自定义消息和数据）
     */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(true, message, data, null);
    }

    /**
     * 失败返回（无数据）
     */
    public static Result<Void> failure(String message) {
        return new Result<>(false, message, null, null);
    }

    /**
     * 失败返回（带错误码）
     */
    public static Result<Void> failure(String message, String errorCode) {
        return new Result<>(false, message, null, errorCode);
    }

    /**
     * 失败返回（带数据）
     */
    public static <T> Result<T> failure(String message, T data) {
        return new Result<>(false, message, data, null);
    }

    /**
     * 失败返回（完整参数）
     */
    public static <T> Result<T> failure(String message, T data, String errorCode) {
        return new Result<>(false, message, data, errorCode);
    }

    /**
     * 判断是否成功
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * 获取数据（如果失败返回null）
     */
    public T getDataOrNull() {
        return success ? data : null;
    }

    /**
     * 获取数据（如果失败抛出异常）
     */
    public T getDataOrThrow() {
        if (!success) {
            throw new RuntimeException(message);
        }
        return data;
    }

    /**
     * 构造函数
     */
    public Result(boolean success, String message, T data, String errorCode) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.errorCode = errorCode;
    }

    /**
     * 空构造函数
     */
    public Result() {
    }
}
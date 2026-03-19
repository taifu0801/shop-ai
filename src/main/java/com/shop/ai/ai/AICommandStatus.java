package com.shop.ai.ai;

/**
 * AI指令状态枚举
 *
 * 定义AI指令的执行状态
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
public enum AICommandStatus {

    /**
     * 待执行
     */
    PENDING("待执行", "PENDING"),

    /**
     * 执行中
     */
    RUNNING("执行中", "RUNNING"),

    /**
     * 成功
     */
    SUCCESS("成功", "SUCCESS"),

    /**
     * 失败
     */
    FAILED("失败", "FAILED"),

    /**
     * 超时
     */
    TIMEOUT("超时", "TIMEOUT"),

    /**
     * 已取消
     */
    CANCELLED("已取消", "CANCELLED"),

    /**
     * 已重试
     */
    RETRIED("已重试", "RETRIED");

    /**
     * 状态描述
     */
    private final String description;

    /**
     * 状态代码
     */
    private final String code;

    AICommandStatus(String description, String code) {
        this.description = description;
        this.code = code;
    }

    /**
     * 获取状态描述
     */
    public String getDescription() {
        return description;
    }

    /**
     * 获取状态代码
     */
    public String getCode() {
        return code;
    }

    /**
     * 判断是否终态
     */
    public boolean isFinal() {
        return this == SUCCESS || this == FAILED || this == TIMEOUT || this == CANCELLED;
    }

    /**
     * 判断是否成功
     */
    public boolean isSuccess() {
        return this == SUCCESS;
    }

    /**
     * 判断是否失败
     */
    public boolean isFailure() {
        return this == FAILED || this == TIMEOUT || this == CANCELLED;
    }

    /**
     * 判断是否可重试
     */
    public boolean isRetryable() {
        return this == FAILED || this == TIMEOUT;
    }

    /**
     * 根据代码获取枚举
     */
    public static AICommandStatus fromCode(String code) {
        for (AICommandStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return PENDING; // 默认返回待执行
    }

    @Override
    public String toString() {
        return description;
    }
}
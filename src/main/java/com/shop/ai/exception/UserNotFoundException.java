package com.shop.ai.exception;

/**
 * 用户未找到异常
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
public class UserNotFoundException extends BusinessException {

    public UserNotFoundException(String username) {
        super("用户不存在: " + username, "USER_NOT_FOUND");
    }

    public UserNotFoundException(Long userId) {
        super("用户不存在: " + userId, "USER_NOT_FOUND");
    }

    public UserNotFoundException(String message, String errorCode) {
        super(message, errorCode);
    }
}
package com.shop.ai.utils;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * 验证工具类
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
@Component
public class ValidationUtils {

    /**
     * 验证邮箱格式
     */
    public static boolean isValidEmail(String email) {
        if (StringUtils.isBlank(email)) {
            return false;
        }
        String regex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(regex);
    }

    /**
     * 验证手机号格式
     */
    public static boolean isValidPhone(String phone) {
        if (StringUtils.isBlank(phone)) {
            return false;
        }
        String regex = "^1[3-9]\\d{9}$";
        return phone.matches(regex);
    }

    /**
     * 验证密码强度
     */
    public static boolean isStrongPassword(String password) {
        if (StringUtils.isBlank(password)) {
            return false;
        }
        if (password.length() < 8) {
            return false;
        }
        // 必须包含字母、数字和特殊字符
        boolean hasLetter = password.matches(".*[a-zA-Z]+.*");
        boolean hasDigit = password.matches(".*\\d+.*");
        boolean hasSpecialChar = password.matches(".*[^a-zA-Z0-9]+.*");
        return hasLetter && hasDigit && hasSpecialChar;
    }
}
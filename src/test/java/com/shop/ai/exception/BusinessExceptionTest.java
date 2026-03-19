package com.shop.ai.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * BusinessException单元测试
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
class BusinessExceptionTest {

    @Test
    void testConstructorWithMessage() {
        String message = "测试错误消息";
        BusinessException exception = new BusinessException(message);

        assertEquals(message, exception.getMessage());
        assertEquals("BUSINESS_ERROR", exception.getErrorCode());
        assertNull(exception.getCause());
    }

    @Test
    void testConstructorWithMessageAndErrorCode() {
        String message = "用户不存在";
        String errorCode = "USER_NOT_FOUND";
        BusinessException exception = new BusinessException(message, errorCode);

        assertEquals(message, exception.getMessage());
        assertEquals(errorCode, exception.getErrorCode());
        assertNull(exception.getCause());
    }

    @Test
    void testConstructorWithMessageAndErrorCodeAndCause() {
        String message = "AI服务错误";
        String errorCode = "AI_SERVICE_ERROR";
        Throwable cause = new RuntimeException("原始错误");
        BusinessException exception = new BusinessException(message, errorCode, cause);

        assertEquals(message, exception.getMessage());
        assertEquals(errorCode, exception.getErrorCode());
        assertEquals(cause, exception.getCause());
    }

    @Test
    void testConstructorWithErrorCodeAndArgs() {
        String errorCode = "USER_NOT_FOUND";
        String username = "testuser";
        BusinessException exception = new BusinessException(errorCode, username);

        assertTrue(exception.getMessage().contains(username));
        assertEquals(errorCode, exception.getErrorCode());
    }

    @Test
    void testIsUserError() {
        BusinessException userError = new BusinessException("用户不存在", "USER_NOT_FOUND");
        BusinessException aiError = new BusinessException("AI服务错误", "AI_SERVICE_ERROR");
        BusinessException authError = new BusinessException("未授权", "UNAUTHORIZED");
        BusinessException validationError = new BusinessException("参数错误", "VALIDATION_ERROR");

        assertTrue(userError.isUserError());
        assertFalse(aiError.isUserError());
        assertFalse(authError.isUserError());
        assertFalse(validationError.isUserError());
    }

    @Test
    void testIsAIError() {
        BusinessException aiError = new BusinessException("AI服务错误", "AI_SERVICE_ERROR");
        BusinessException aiTimeout = new BusinessException("AI超时", "AI_TIMEOUT");
        BusinessException userError = new BusinessException("用户不存在", "USER_NOT_FOUND");

        assertTrue(aiError.isAIError());
        assertTrue(aiTimeout.isAIError());
        assertFalse(userError.isAIError());
    }

    @Test
    void testIsAuthError() {
        BusinessException unauthorized = new BusinessException("未授权", "UNAUTHORIZED");
        BusinessException forbidden = new BusinessException("禁止访问", "FORBIDDEN");
        BusinessException invalidApiKey = new BusinessException("无效API密钥", "INVALID_API_KEY");
        BusinessException userError = new BusinessException("用户不存在", "USER_NOT_FOUND");

        assertTrue(unauthorized.isAuthError());
        assertTrue(forbidden.isAuthError());
        assertTrue(invalidApiKey.isAuthError());
        assertFalse(userError.isAuthError());
    }

    @Test
    void testIsValidationError() {
        BusinessException validationError = new BusinessException("参数错误", "VALIDATION_ERROR");
        BusinessException invalidParameters = new BusinessException("参数不合法", "INVALID_PARAMETERS");
        BusinessException userError = new BusinessException("用户不存在", "USER_NOT_FOUND");

        assertTrue(validationError.isValidationError());
        assertTrue(invalidParameters.isValidationError());
       .assertFalse(userError.isValidationError());
    }

    @Test
    void testCommonUserErrorCodes() {
        // 测试常见的用户错误码
        String[] userErrorCodes = {
            "USER_NOT_FOUND",
            "USERNAME_EXISTS",
            "EMAIL_EXISTS",
            "PHONE_EXISTS",
            "INVALID_CREDENTIALS",
            "ACCOUNT_DISABLED",
            "INVALID_EMAIL",
            "INVALID_PHONE",
            "WEAK_PASSWORD",
            "PASSWORD_MISMATCH"
        };

        for (String errorCode : userErrorCodes) {
            BusinessException exception = new BusinessException(errorCode, "test");
            assertTrue(exception.isUserError(), "错误码 " + errorCode + " 应该被识别为用户错误");
        }
    }

    @Test
    void testCommonAIErrorCodes() {
        // 测试常见的AI错误码
        String[] aiErrorCodes = {
            "AI_SERVICE_ERROR",
            "AI_TIMEOUT",
            "AI_COMMAND_INVALID",
            "AI_COMMAND_EXECUTION_FAILED",
            "AI_RESPONSE_PARSE_ERROR"
        };

        for (String errorCode : aiErrorCodes) {
            BusinessException exception = new BusinessException(errorCode, "test");
            assertTrue(exception.isAIError(), "错误码 " + errorCode + " 应该被识别为AI错误");
        }
    }

    @Test
    void testToString() {
        BusinessException exception = new BusinessException("用户不存在", "USER_NOT_FOUND");
        String toString = exception.toString();

        assertTrue(toString.contains("BusinessException"));
        assertTrue(toString.contains("USER_NOT_FOUND"));
        assertTrue(toString.contains("用户不存在"));
    }

    @Test
    void testInheritance() {
        BusinessException exception = new BusinessException("测试");

        // 应该是RuntimeException的子类
        assertTrue(exception instanceof RuntimeException);

        // 应该有serialVersionUID
        assertEquals(1L, BusinessException.serialVersionUID);
    }

    @Test
    void testDefaultErrorMessageForUnknownCode() {
        BusinessException exception = new BusinessException("UNKNOWN_ERROR_CODE", "test");

        // 应该返回默认的错误消息格式
        String message = exception.getMessage();
        assertTrue(message.contains("UNKNOWN_ERROR_CODE") || message.contains("业务处理失败"));
    }

    @Test
    void testParameterFormatting() {
        // 测试参数格式化
        BusinessException exception1 = new BusinessException("USER_NOT_FOUND", "user123");
        String message1 = exception1.getMessage();
        assertTrue(message1.contains("user123"));

        BusinessException exception2 = new BusinessException("INVALID_EMAIL", "invalid@email");
        String message2 = exception2.getMessage();
        assertTrue(message2.contains("invalid@email"));

        BusinessException exception3 = new BusinessException("VALIDATION_ERROR", "必填字段");
        String message3 = exception3.getMessage();
        assertTrue(message3.contains("必填字段"));
    }

    @Test
    void testExceptionChaining() {
        Throwable rootCause = new NullPointerException("空指针");
        BusinessException exception = new BusinessException("业务错误", "BUSINESS_ERROR", rootCause);

        assertEquals(rootCause, exception.getCause());

        // 测试异常链的getRootCause方法
        Throwable root = getRootCause(exception);
        assertEquals(rootCause, root);
    }

    // 辅助方法：获取根异常
    private Throwable getRootCause(Throwable throwable) {
        if (throwable.getCause() == null) {
            return throwable;
        }
        return getRootCause(throwable.getCause());
    }
}
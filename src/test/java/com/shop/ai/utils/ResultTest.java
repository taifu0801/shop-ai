package com.shop.ai.utils;

import com.shop.ai.exception.BusinessException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Result类单元测试
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
class ResultTest {

    @Test
    void testSuccessWithoutData() {
        Result<Void> result = Result.success();
        assertTrue(result.isSuccess());
        assertNull(result.getData());
        assertEquals("操作成功", result.getMessage());
        assertNull(result.getErrorCode());
    }

    @Test
    void testSuccessWithData() {
        String testData = "test data";
        Result<String> result = Result.success(testData);
        assertTrue(result.isSuccess());
        assertEquals(testData, result.getData());
        assertEquals("操作成功", result.getMessage());
        assertNull(result.getErrorCode());
    }

    @Test
    void testSuccessWithCustomMessage() {
        String testData = "test data";
        String customMessage = "自定义成功消息";
        Result<String> result = Result.success(customMessage, testData);
        assertTrue(result.isSuccess());
        assertEquals(testData, result.getData());
        assertEquals(customMessage, result.getMessage());
        assertNull(result.getErrorCode());
    }

    @Test
    void testFailureWithoutData() {
        String errorMessage = "操作失败";
        Result<Void> result = Result.failure(errorMessage);
        assertFalse(result.isSuccess());
        assertNull(result.getData());
        assertEquals(errorMessage, result.getMessage());
        assertNull(result.getErrorCode());
    }

    @Test
    void testFailureWithErrorCode() {
        String errorMessage = "用户不存在";
        String errorCode = "USER_NOT_FOUND";
        Result<Void> result = Result.failure(errorMessage, errorCode);
        assertFalse(result.isSuccess());
        assertNull(result.getData());
        assertEquals(errorMessage, result.getMessage());
        assertEquals(errorCode, result.getErrorCode());
    }

    @Test
    void testFailureWithData() {
        String errorMessage = "操作失败";
        String errorData = "error data";
        Result<String> result = Result.failure(errorMessage, errorData);
        assertFalse(result.isSuccess());
        assertEquals(errorData, result.getData());
        assertEquals(errorMessage, result.getMessage());
        assertNull(result.getErrorCode());
    }

    @Test
    void testIsSuccess() {
        Result<String> successResult = Result.success("data");
        Result<String> failureResult = Result.failure("error");

        assertTrue(successResult.isSuccess());
        assertFalse(failureResult.isSuccess());
    }

    @Test
    void testIsFailure() {
        Result<String> successResult = Result.success("data");
        Result<String> failureResult = Result.failure("error");

        assertFalse(successResult.isFailure());
        assertTrue(failureResult.isFailure());
    }

    @Test
    void testHasResult() {
        Result<String> successResult = Result.success("data");
        Result<String> successWithoutData = Result.success();
        Result<String> failureResult = Result.failure("error");

        assertTrue(successResult.hasResult());
        assertFalse(successWithoutData.hasResult());
        assertFalse(failureResult.hasResult());
    }

    @Test
    void testGetDataOrDefault() {
        String defaultValue = "default";
        Result<String> successResult = Result.success("data");
        Result<String> failureResult = Result.failure("error");

        assertEquals("data", successResult.getDataOrDefault(defaultValue));
        assertEquals(defaultValue, failureResult.getDataOrDefault(defaultValue));
    }

    @Test
    void testGetDataOrThrow() {
        Result<String> successResult = Result.success("data");
        Result<String> failureResult = Result.failure("error");

        assertEquals("data", successResult.getDataOrThrow());
        assertThrows(RuntimeException.class, () -> failureResult.getDataOrThrow());
    }

    @Test
    void testChainMethods() {
        Result<String> result = new Result<>();
        result.setSuccess(true);
        result.setMessage("测试消息");
        result.setData("测试数据");
        result.setErrorCode("TEST_ERROR");

        assertTrue(result.isSuccess());
        assertEquals("测试消息", result.getMessage());
        assertEquals("测试数据", result.getData());
        assertEquals("TEST_ERROR", result.getErrorCode());
    }

    @Test
    void testSerialization() {
        Result<String> result = Result.success("test data");
        // 测试序列化ID
        assertEquals(1L, result.serialVersionUID);
    }
}
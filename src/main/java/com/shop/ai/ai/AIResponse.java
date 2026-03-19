package com.shop.ai.ai;

import com.shop.ai.utils.Result;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AI响应类
 *
 * 封装AI服务返回的响应结果，包含处理结果、置信度、处理时间等
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
@Data
@Slf4j
public class AIResponse<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 是否成功
     */
    private boolean success;

    /**
     * 处理结果
     */
    private T result;

    /**
     * 置信度（0.0 - 1.0）
     */
    private double confidence;

    /**
     * 处理时间（毫秒）
     */
    private long processingTime;

    /**
     * 错误码
     */
    private String errorCode;

    /**
     * 错误消息
     */
    private String message;

    /**
     * 额外数据
     */
    private Map<String, Object> extraData;

    /**
     * AI模型信息
     */
    private String model;

    /**
     * 使用的token数量
     */
    private Integer tokenUsage;

    /**
     * 是否来自缓存
     */
    private boolean fromCache;

    /**
     * 构造函数
     */
    public AIResponse() {
        this.extraData = new ConcurrentHashMap<>();
        this.fromCache = false;
    }

    /**
     * 构造函数（成功）
     */
    public AIResponse(T result) {
        this();
        this.success = true;
        this.result = result;
        this.confidence = 0.95; // 默认高置信度
        this.processingTime = 0;
    }

    /**
     * 构造函数（带置信度）
     */
    public AIResponse(T result, double confidence) {
        this();
        this.success = true;
        this.result = result;
        this.confidence = confidence;
        this.processingTime = 0;
    }

    /**
     * 构造函数（完整参数）
     */
    public AIResponse(boolean success, T result, double confidence, long processingTime,
                      String errorCode, String message) {
        this();
        this.success = success;
        this.result = result;
        this.confidence = confidence;
        this.processingTime = processingTime;
        this.errorCode = errorCode;
        this.message = message;
    }

    /**
     * 构造函数（从Result转换）
     */
    public AIResponse(Result<T> result) {
        this();
        this.success = result.isSuccess();
        this.result = result.getData();
        this.message = result.getMessage();
        this.errorCode = result.getErrorCode();
        this.confidence = 1.0;
        this.processingTime = 0;
    }

    /**
     * 转换为Result对象
     */
    public Result<T> toResult() {
        if (success) {
            return Result.success(result);
        } else {
            return Result.failure(message, errorCode);
        }
    }

    /**
     * 转换为Result对象（自定义消息）
     */
    public Result<T> toResult(String successMessage, String errorMessage) {
        if (success) {
            return Result.success(successMessage, result);
        } else {
            return Result.failure(errorMessage, errorCode);
        }
    }

    /**
     * 添加额外数据
     */
    public AIResponse<T> addExtraData(String key, Object value) {
        if (extraData == null) {
            extraData = new ConcurrentHashMap<>();
        }
        extraData.put(key, value);
        return this;
    }

    /**
     * 获取额外数据
     */
    public Object getExtraData(String key) {
        return extraData != null ? extraData.get(key) : null;
    }

    /**
     * 获取字符串类型的额外数据
     */
    public String getStringExtraData(String key) {
        Object value = getExtraData(key);
        return value != null ? value.toString() : null;
    }

    /**
     * 获取整数类型的额外数据
     */
    public Integer getIntegerExtraData(String key) {
        Object value = getExtraData(key);
        if (value == null) return null;
        if (value instanceof Integer) return (Integer) value;
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            log.error("Failed to parse integer extra data: {} = {}", key, value);
            return null;
        }
    }

    /**
     * 成功响应
     */
    public static <T> AIResponse<T> success(T result) {
        return new AIResponse<>(result);
    }

    /**
     * 成功响应（带置信度）
     */
    public static <T> AIResponse<T> success(T result, double confidence) {
        return new AIResponse<>(result, confidence);
    }

    /**
     * 成功响应（带处理时间）
     */
    public static <T> AIResponse<T> success(T result, double confidence, long processingTime) {
        AIResponse<T> response = new AIResponse<>(result, confidence);
        response.setProcessingTime(processingTime);
        return response;
    }

    /**
     * 失败响应
     */
    public static <T> AIResponse<T> failure(String message, String errorCode) {
        return new AIResponse<>(false, null, 0.0, 0, errorCode, message);
    }

    /**
     * 失败响应（带异常）
     */
    public static <T> AIResponse<T> failure(String message, String errorCode, Exception exception) {
        log.error("AI response failure: {} - {}", errorCode, message, exception);
        return new AIResponse<>(false, null, 0.0, 0, errorCode, message);
    }

    /**
     * 判断是否成功
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * 判断是否失败
     */
    public boolean isFailure() {
        return !success;
    }

    /**
     * 判断是否有结果
     */
    public boolean hasResult() {
        return success && result != null;
    }

    /**
     * 获取结果或默认值
     */
    public T getResultOrDefault(T defaultValue) {
        return result != null ? result : defaultValue;
    }

    /**
     * 获取结果或抛出异常
     */
    public T getResultOrThrow() {
        if (!success) {
            throw new RuntimeException(message);
        }
        return result;
    }

    /**
     * 获取结果（如果失败返回null）
     */
    public T getResultOrNull() {
        return success ? result : null;
    }

    /**
     * 判断是否来自缓存
     */
    public boolean isFromCache() {
        return fromCache;
    }

    /**
     * 设置是否来自缓存
     */
    public void setFromCache(boolean fromCache) {
        this.fromCache = fromCache;
    }

    /**
     * 判断置信度是否达到要求
     */
    public boolean isConfidenceAbove(double threshold) {
        return confidence >= threshold;
    }

    /**
     * 判断置信度是否达到最低要求（默认0.7）
     */
    public boolean isConfidenceAcceptable() {
        return confidence >= 0.7;
    }

    /**
     * 获取置信度等级
     */
    public ConfidenceLevel getConfidenceLevel() {
        if (confidence >= 0.9) {
            return ConfidenceLevel.HIGH;
        } else if (confidence >= 0.7) {
            return ConfidenceLevel.MEDIUM;
        } else if (confidence >= 0.5) {
            return ConfidenceLevel.LOW;
        } else {
            return ConfidenceLevel.UNRELIABLE;
        }
    }

    /**
     * 置信度等级枚举
     */
    public enum ConfidenceLevel {
        HIGH("高", "success"),
        MEDIUM("中", "warning"),
        LOW("低", "danger"),
        UNRELIABLE("不可靠", "info");

        private final String label;
        private final String tagType;

        ConfidenceLevel(String label, String tagType) {
            this.label = label;
            this.tagType = tagType;
        }

        public String getLabel() {
            return label;
        }

        public String getTagType() {
            return tagType;
        }
    }

    @Override
    public String toString() {
        return "AIResponse{" +
                "success=" + success +
                ", result=" + result +
                ", confidence=" + confidence +
                ", processingTime=" + processingTime +
                ", errorCode='" + errorCode + '\'' +
                ", message='" + message + '\'' +
                ", model='" + model + '\'' +
                ", fromCache=" + fromCache +
                '}';
    }
}
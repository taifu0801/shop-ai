package com.shop.ai.exception;

/**
 * 业务异常类
 *
 * 用于处理业务逻辑中的异常情况，包含错误码和错误消息
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * 错误码
     */
    private final String errorCode;

    /**
     * 构造函数（仅消息）
     */
    public BusinessException(String message) {
        super(message);
        this.errorCode = "BUSINESS_ERROR";
    }

    /**
     * 构造函数（消息+错误码）
     */
    public BusinessException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    /**
     * 构造函数（消息+错误码+原因）
     */
    public BusinessException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    /**
     * 构造函数（错误码+参数）
     */
    public BusinessException(String errorCode, Object... args) {
        super(String.format(getErrorMessage(errorCode), args));
        this.errorCode = errorCode;
    }

    /**
     * 获取错误码
     */
    public String getErrorCode() {
        return errorCode;
    }

    /**
     * 根据错误码获取错误消息
     */
    private static String getErrorMessage(String errorCode) {
        switch (errorCode) {
            // 用户相关错误
            case "USER_NOT_FOUND":
                return "用户不存在: %s";
            case "USERNAME_EXISTS":
                return "用户名已存在: %s";
            case "EMAIL_EXISTS":
                return "邮箱已存在: %s";
            case "PHONE_EXISTS":
                return "手机号已存在: %s";
            case "INVALID_CREDENTIALS":
                return "用户名或密码错误";
            case "ACCOUNT_DISABLED":
                return "用户账户已被禁用";
            case "USER_EXISTS":
                return "用户已存在";
            case "INVALID_EMAIL":
                return "邮箱格式不正确: %s";
            case "INVALID_PHONE":
                return "手机号格式不正确: %s";
            case "WEAK_PASSWORD":
                return "密码强度不够，必须包含字母、数字和特殊字符";
            case "PASSWORD_MISMATCH":
                return "两次输入的密码不一致";
            case "INVALID_OLD_PASSWORD":
                return "原密码不正确";

            // AI相关错误
            case "AI_SERVICE_ERROR":
                return "AI服务暂时不可用";
            case "AI_TIMEOUT":
                return "AI请求超时，请稍后重试";
            case "AI_COMMAND_INVALID":
                return "AI指令格式不正确";
            case "AI_COMMAND_EXECUTION_FAILED":
                return "AI指令执行失败: %s";
            case "AI_RESPONSE_PARSE_ERROR":
                return "AI响应解析失败";

            // 权限相关错误
            case "UNAUTHORIZED":
                return "未提供有效的认证信息";
            case "FORBIDDEN":
                return "没有权限访问";
            case "INVALID_API_KEY":
                return "无效的API密钥";
            case "API_KEY_EXPIRED":
                return "API密钥已过期";

            // 参数验证错误
            case "VALIDATION_ERROR":
                return "参数验证失败: %s";
            case "INVALID_PARAMETERS":
                return "参数不合法: %s";
            case "MISSING_REQUIRED_PARAM":
                return "缺少必要参数: %s";

            // 系统错误
            case "SYSTEM_ERROR":
                return "系统繁忙，请稍后重试";
            case "DATABASE_ERROR":
                return "数据库操作失败";
            case "CACHE_ERROR":
                return "缓存操作失败";

            // 商品相关错误
            case "PRODUCT_NOT_FOUND":
                return "商品不存在: %s";
            case "PRODUCT_OUT_OF_STOCK":
                return "商品库存不足: %s";
            case "PRODUCT_INVALID":
                return "商品信息不合法";

            // 订单相关错误
            case "ORDER_NOT_FOUND":
                return "订单不存在: %s";
            case "ORDER_INVALID":
                return "订单信息不合法";
            case "ORDER_STATUS_INVALID":
                return "订单状态不合法: %s";

            // 营销相关错误
            case "CAMPAIGN_NOT_FOUND":
                return "营销活动不存在: %s";
            case "CAMPAIGN_INVALID":
                return "营销活动信息不合法";

            // 文件相关错误
            case "FILE_UPLOAD_FAILED":
                return "文件上传失败: %s";
            case "FILE_INVALID":
                return "文件格式不合法";
            case "FILE_SIZE_EXCEEDS_LIMIT":
                return "文件大小超出限制";

            // 支付相关错误
            case "PAYMENT_FAILED":
                return "支付失败: %s";
            case "PAYMENT_INVALID":
                return "支付信息不合法";
            case "INSUFFICIENT_FUNDS":
                return "余额不足";

            default:
                return "业务处理失败: " + errorCode;
        }
    }

    /**
     * 是否是用户相关错误
     */
    public boolean isUserError() {
        return errorCode.startsWith("USER_") || errorCode.equals("INVALID_CREDENTIALS");
    }

    /**
     * 是否是AI相关错误
     */
    public boolean isAIError() {
        return errorCode.startsWith("AI_");
    }

    /**
     * 是否是权限相关错误
     */
    public boolean isAuthError() {
        return errorCode.equals("UNAUTHORIZED") || errorCode.equals("FORBIDDEN") ||
               errorCode.equals("INVALID_API_KEY") || errorCode.equals("TOKEN_INVALID");
    }

    /**
     * 是否是参数验证错误
     */
    public boolean isValidationError() {
        return errorCode.equals("VALIDATION_ERROR") || errorCode.equals("INVALID_PARAMETERS");
    }

    @Override
    public String toString() {
        return "BusinessException{" +
                "errorCode='" + errorCode + '\'' +
                ", message='" + getMessage() + '\'' +
                '}';
    }
}
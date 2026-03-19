package com.shop.ai.ai;

import com.shop.ai.exception.BusinessException;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AI指令类
 *
 * 封装向AI服务发送的指令，包含指令类型、参数、超时设置等
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
@Data
@Slf4j
public class AICommand {

    /**
     * 指令类型
     */
    private AICommandType type;

    /**
     * 指令参数
     */
    private Map<String, Object> parameters;

    /**
     * 超时时间（毫秒）
     */
    private int timeout;

    /**
     * 优先级
     */
    private AIPriority priority;

    /**
     * 缓存键（用于缓存相同请求）
     */
    private String cacheKey;

    /**
     * 是否需要缓存
     */
    private boolean cacheEnabled;

    /**
     * 构造函数
     */
    public AICommand() {
        this.parameters = new ConcurrentHashMap<>();
        this.timeout = 5000; // 默认5秒
        this.priority = AIPriority.MEDIUM;
        this.cacheEnabled = true;
    }

    /**
     * 构造函数（带类型）
     */
    public AICommand(AICommandType type) {
        this();
        this.type = type;
    }

    /**
     * 构造函数（完整参数）
     */
    public AICommand(AICommandType type, Map<String, Object> parameters, int timeout, AIPriority priority) {
        this();
        this.type = type;
        this.parameters = parameters != null ? new ConcurrentHashMap<>(parameters) : new ConcurrentHashMap<>();
        this.timeout = timeout;
        this.priority = priority;
        generateCacheKey();
    }

    /**
     * 添加参数
     */
    public AICommand addParameter(String key, Object value) {
        if (parameters == null) {
            parameters = new ConcurrentHashMap<>();
        }
        parameters.put(key, value);
        generateCacheKey();
        return this;
    }

    /**
     * 获取参数
     */
    public Object getParameter(String key) {
        return parameters != null ? parameters.get(key) : null;
    }

    /**
     * 获取字符串参数
     */
    public String getStringParameter(String key) {
        Object value = getParameter(key);
        return value != null ? value.toString() : null;
    }

    /**
     * 获取整数参数
     */
    public Integer getIntegerParameter(String key) {
        Object value = getParameter(key);
        if (value == null) return null;
        if (value instanceof Integer) return (Integer) value;
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            log.error("Failed to parse integer parameter: {} = {}", key, value);
            return null;
        }
    }

    /**
     * 获取布尔参数
     */
    public Boolean getBooleanParameter(String key) {
        Object value = getParameter(key);
        if (value == null) return null;
        if (value instanceof Boolean) return (Boolean) value;
        return Boolean.parseBoolean(value.toString());
    }

    /**
     * 获取参数Map（不可修改）
     */
    public Map<String, Object> getParameters() {
        return new ConcurrentHashMap<>(parameters);
    }

    /**
     * 设置参数Map
     */
    public void setParameters(Map<String, Object> parameters) {
        this.parameters = parameters != null ? new ConcurrentHashMap<>(parameters) : new ConcurrentHashMap<>();
        generateCacheKey();
    }

    /**
     * 生成缓存键
     */
    private void generateCacheKey() {
        if (type == null) {
            cacheKey = null;
            return;
        }

        StringBuilder keyBuilder = new StringBuilder();
        keyBuilder.append(type.name());

        if (parameters != null && !parameters.isEmpty()) {
            parameters.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(entry -> {
                        keyBuilder.append(":");
                        keyBuilder.append(entry.getKey());
                        keyBuilder.append("=");
                        keyBuilder.append(String.valueOf(entry.getValue()));
                    });
        }

        cacheKey = keyBuilder.toString().hashCode() + "";
    }

    /**
     * 验证指令是否有效
     */
    public void validate() {
        if (type == null) {
            throw new BusinessException("指令类型不能为空", "AI_COMMAND_INVALID");
        }

        if (timeout <= 0) {
            throw new BusinessException("超时时间必须大于0", "AI_COMMAND_INVALID");
        }

        if (timeout > 300000) { // 最大5分钟
            throw new BusinessException("超时时间不能超过300秒", "AI_COMMAND_INVALID");
        }

        // 根据指令类型验证参数
        validateParametersByType();
    }

    /**
     * 根据指令类型验证参数
     */
    private void validateParametersByType() {
        switch (type) {
            case GENERATE_PRODUCT_DESCRIPTION:
                validateRequiredParameter("productName", "商品名称");
                break;
            case PROCESS_CUSTOMER_SERVICE:
                validateRequiredParameter("message", "客户消息");
                break;
            case CREATE_MARKETING_CONTENT:
                validateRequiredParameter("productName", "产品名称");
                validateRequiredParameter("targetAudience", "目标受众");
                break;
            case ANALYZE_CUSTOMER_SENTIMENT:
                validateRequiredParameter("message", "分析文本");
                break;
            case OPTIMIZE_PRICING:
                validateRequiredParameter("productId", "产品ID");
                break;
            case PREDICT_INVENTORY:
                validateRequiredParameter("productId", "产品ID");
                break;
            case DETECT_FRAUD:
                validateRequiredParameter("orderData", "订单数据");
                break;
            case GENERATE_RECOMMENDATIONS:
                validateRequiredParameter("userId", "用户ID");
                break;
            default:
                // 其他指令类型不强制验证
                break;
        }
    }

    /**
     * 验证必需参数
     */
    private void validateRequiredParameter(String paramName, String paramLabel) {
        if (parameters == null || !parameters.containsKey(paramName) || parameters.get(paramName) == null) {
            throw new BusinessException(paramLabel + "不能为空", "MISSING_REQUIRED_PARAM");
        }
    }

    /**
     * 创建AI指令构建器
     */
    public static AICommandBuilder builder() {
        return new AICommandBuilder();
    }

    /**
     * AI指令构建器
     */
    public static class AICommandBuilder {
        private final AICommand command;

        public AICommandBuilder() {
            this.command = new AICommand();
        }

        public AICommandBuilder type(AICommandType type) {
            command.type = type;
            return this;
        }

        public AICommandBuilder parameter(String key, Object value) {
            command.addParameter(key, value);
            return this;
        }

        public AICommandBuilder parameters(Map<String, Object> parameters) {
            command.setParameters(parameters);
            return this;
        }

        public AICommandBuilder timeout(int timeout) {
            command.timeout = timeout;
            return this;
        }

        public AICommandBuilder priority(AIPriority priority) {
            command.priority = priority;
            return this;
        }

        public AICommandBuilder cacheEnabled(boolean cacheEnabled) {
            command.cacheEnabled = cacheEnabled;
            return this;
        }

        public AICommand build() {
            command.validate();
            return command;
        }
    }

    @Override
    public String toString() {
        return "AICommand{" +
                "type=" + type +
                ", parameters=" + parameters +
                ", timeout=" + timeout +
                ", priority=" + priority +
                ", cacheKey='" + cacheKey + '\'' +
                ", cacheEnabled=" + cacheEnabled +
                '}';
    }
}
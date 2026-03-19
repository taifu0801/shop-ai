package com.shop.ai.ai;

/**
 * AI指令优先级枚举
 *
 * 定义AI指令的优先级，用于调度和执行控制
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
public enum AIPriority {

    /**
     * 最高优先级
     * 实时性要求极高的任务，如欺诈检测、安全验证
     */
    IMMEDIATE(0, "立即", "IMMEDIATE"),

    /**
     * 高优先级
     * 用户体验相关的任务，如客户服务回复、商品推荐
     */
    HIGH(1, "高", "HIGH"),

    /**
     * 中等优先级
     * 常规业务任务，如营销内容生成、数据分析
     */
    MEDIUM(2, "中", "MEDIUM"),

    /**
     * 低优先级
     * 后台分析任务，如历史数据分析、趋势预测
     */
    LOW(3, "低", "LOW"),

    /**
     * 批量处理
     * 批量操作任务，如批量商品描述生成
     */
    BATCH(4, "批量", "BATCH");

    /**
     * 优先级数值（越小越优先）
     */
    private final int priority;

    /**
     * 优先级标签
     */
    private final String label;

    /**
     * 优先级代码
     */
    private final String code;

    AIPriority(int priority, String label, String code) {
        this.priority = priority;
        this.label = label;
        this.code = code;
    }

    /**
     * 获取优先级数值
     */
    public int getPriority() {
        return priority;
    }

    /**
     * 获取优先级标签
     */
    public String getLabel() {
        return label;
    }

    /**
     * 获取优先级代码
     */
    public String getCode() {
        return code;
    }

    /**
     * 根据优先级数值获取枚举
     */
    public static AIPriority fromPriority(int priority) {
        for (AIPriority p : values()) {
            if (p.getPriority() == priority) {
                return p;
            }
        }
        return MEDIUM; // 默认返回中等优先级
    }

    /**
     * 根据代码获取枚举
     */
    public static AIPriority fromCode(String code) {
        for (AIPriority p : values()) {
            if (p.getCode().equals(code)) {
                return p;
            }
        }
        return MEDIUM; // 默认返回中等优先级
    }

    /**
     * 判断当前优先级是否比另一个优先级高
     */
    public boolean isHigherThan(AIPriority other) {
        return this.priority < other.priority;
    }

    /**
     * 判断当前优先级是否比另一个优先级低
     */
    public boolean isLowerThan(AIPriority other) {
        return this.priority > other.priority;
    }

    /**
     * 获取推荐的超时时间（根据优先级）
     */
    public int getRecommendedTimeout() {
        switch (this) {
            case IMMEDIATE:
                return 3000; // 3秒
            case HIGH:
                return 5000; // 5秒
            case MEDIUM:
                return 10000; // 10秒
            case LOW:
                return 30000; // 30秒
            case BATCH:
                return 60000; // 60秒
            default:
                return 10000; // 默认10秒
        }
    }

    /**
     * 获取推荐的并发限制（根据优先级）
     */
    public int getRecommendedConcurrencyLimit() {
        switch (this) {
            case IMMEDIATE:
                return 10; // 最高并发
            case HIGH:
                return 8;
            case MEDIUM:
                return 5;
            case LOW:
                return 2;
            case BATCH:
                return 1; // 批量处理限制为1，避免过载
            default:
                return 5;
        }
    }

    @Override
    public String toString() {
        return label;
    }
}
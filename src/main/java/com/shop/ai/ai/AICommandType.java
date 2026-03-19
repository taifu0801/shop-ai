package com.shop.ai.ai;

/**
 * AI指令类型枚举
 *
 * 定义所有支持的AI指令类型
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
public enum AICommandType {

    /**
     * 生成商品描述
     */
    GENERATE_PRODUCT_DESCRIPTION("生成商品描述", "商品管理"),

    /**
     * 处理客户服务
     */
    PROCESS_CUSTOMER_SERVICE("处理客户服务", "客户服务"),

    /**
     * 创建营销内容
     */
    CREATE_MARKETING_CONTENT("创建营销内容", "营销优化"),

    /**
     * 分析客户情感
     */
    ANALYZE_CUSTOMER_SENTIMENT("分析客户情感", "数据分析"),

    /**
     * 优化价格
     */
    OPTIMIZE_PRICING("优化价格", "商品管理"),

    /**
     * 预测库存
     */
    PREDICT_INVENTORY("预测库存", "库存管理"),

    /**
     * 欺诈检测
     */
    DETECT_FRAUD("欺诈检测", "安全管理"),

    /**
     * 生成推荐
     */
    GENERATE_RECOMMENDATIONS("生成推荐", "营销优化"),

    /**
     * 数据分析
     */
    ANALYZE_DATA("数据分析", "数据分析"),

    /**
     * 生成报告
     */
    GENERATE_REPORT("生成报告", "数据分析"),

    /**
     * 内容审核
     */
    CONTENT_MODERATION("内容审核", "内容管理"),

    /**
     * 图片识别
     */
    IMAGE_RECOGNITION("图片识别", "视觉识别"),

    /**
     * 文本翻译
     */
    TEXT_TRANSLATION("文本翻译", "语言处理"),

    /**
     * 语音识别
     */
    SPEECH_RECOGNITION("语音识别", "语音处理"),

    /**
     * 自然语言理解
     */
    NATURAL_LANGUAGE_UNDERSTANDING("自然语言理解", "自然语言处理");

    /**
     * 指令描述
     */
    private final String description;

    /**
     * 功能分类
     */
    private final String category;

    AICommandType(String description, String category) {
        this.description = description;
        this.category = category;
    }

    /**
     * 获取指令描述
     */
    public String getDescription() {
        return description;
    }

    /**
     * 获取功能分类
     */
    public String getCategory() {
        return category;
    }

    /**
     * 根据分类获取指令类型
     */
    public static AICommandType[] getByCategory(String category) {
        return java.util.Arrays.stream(values())
                .filter(type -> type.getCategory().equals(category))
                .toArray(AICommandType[]::new);
    }

    /**
     * 获取所有分类
     */
    public static String[] getAllCategories() {
        return java.util.Arrays.stream(values())
                .map(AICommandType::getCategory)
                .distinct()
                .toArray(String[]::new);
    }

    /**
     * 判断是否是商品管理相关指令
     */
    public boolean isProductRelated() {
        return "商品管理".equals(category);
    }

    /**
     * 判断是否是客户服务相关指令
     */
    public boolean isCustomerServiceRelated() {
        return "客户服务".equals(category);
    }

    /**
     * 判断是否是营销相关指令
     */
    public boolean isMarketingRelated() {
        return "营销优化".equals(category);
    }

    /**
     * 判断是否是数据分析相关指令
     */
    public boolean isAnalysisRelated() {
        return "数据分析".equals(category);
    }

    @Override
    public String toString() {
        return description;
    }
}
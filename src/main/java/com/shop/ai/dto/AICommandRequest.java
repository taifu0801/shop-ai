package com.shop.ai.dto;

import lombok.Data;

import java.util.Map;

/**
 * AI指令请求数据传输对象
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
@Data
public class AICommandRequest {

    private String command;
    private Map<String, Object> parameters;
    private Integer timeout;
    private String priority;
    private Boolean cacheEnabled;
}
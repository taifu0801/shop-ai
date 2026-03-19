package com.shop.ai.dto;

import lombok.Data;

import java.util.List;

/**
 * AI批量指令请求数据传输对象
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
@Data
public class AICommandBatchRequest {

    private List<AICommandRequest> commands;
}
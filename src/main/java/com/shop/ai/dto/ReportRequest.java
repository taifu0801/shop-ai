package com.shop.ai.dto;

import lombok.Data;

import java.util.Map;

/**
 * 报告请求数据传输对象
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
@Data
public class ReportRequest {

    private String title;
    private Map<String, Object> data;
    private String reportType;
    private String format;
}
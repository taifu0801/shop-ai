package com.shop.ai.ai;

import com.shop.ai.config.AIConfig;
import com.shop.ai.exception.BusinessException;
import com.shop.ai.utils.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AI服务客户端
 *
 * 负责与OpenClaw/OpenAI API进行通信，处理请求和响应
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
@Component
@Slf4j
public class AIClient {

    @Autowired
    private AIConfig aiConfig;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired(required = false)
    private RetryTemplate retryTemplate;

    /**
     * 执行AI指令
     */
    public AIResponse<String> execute(AICommand command) {
        try {
            // 1. 验证配置
            validateConfig();

            // 2. 验证指令
            command.validate();

            // 3. 记录开始时间
            long startTime = System.currentTimeMillis();

            // 4. 构建请求
            HttpEntity<String> request = buildRequest(command);

            // 5. 执行请求（支持重试）
            ResponseEntity<String> response = executeWithRetry(command, request);

            // 6. 计算处理时间
            long processingTime = System.currentTimeMillis() - startTime;

            // 7. 解析响应
            return parseResponse(response, processingTime);

        } catch (BusinessException e) {
            log.error("AI command execution failed: {}", e.getMessage(), e);
            return AIResponse.failure(e.getMessage(), e.getErrorCode());
        } catch (Exception e) {
            log.error("AI service error: {}", e.getMessage(), e);
            return AIResponse.failure("AI服务暂时不可用", "AI_SERVICE_ERROR");
        }
    }

    /**
     * 批量执行AI指令
     */
    public List<AIResponse<String>> executeBatch(List<AICommand> commands) {
        List<AIResponse<String>> responses = new ArrayList<>();

        // 按优先级分组
        Map<AIPriority, List<AICommand>> priorityGroups = groupByPriority(commands);

        // 按优先级顺序执行
        for (AIPriority priority : AIPriority.values()) {
            List<AICommand> priorityCommands = priorityGroups.get(priority);
            if (priorityCommands != null && !priorityCommands.isEmpty()) {
                log.info("Executing {} commands with priority: {}", priorityCommands.size(), priority);

                // 限制并发
                int concurrencyLimit = priority.getRecommendedConcurrencyLimit();
                executeWithConcurrencyLimit(priorityCommands, concurrencyLimit, responses);
            }
        }

        return responses;
    }

    /**
     * 按优先级分组
     */
    private Map<AIPriority, List<AICommand>> groupByPriority(List<AICommand> commands) {
        Map<AIPriority, List<AICommand>> groups = new ConcurrentHashMap<>();
        for (AICommand command : commands) {
            AIPriority priority = command.getPriority() != null ? command.getPriority() : AIPriority.MEDIUM;
            groups.computeIfAbsent(priority, k -> new ArrayList<>()).add(command);
        }
        return groups;
    }

    /**
     * 并发限制执行
     */
    private void executeWithConcurrencyLimit(List<AICommand> commands, int concurrencyLimit,
                                           List<AIResponse<String>> responses) {
        // 简化实现，实际应该使用线程池或CompletableFuture
        for (AICommand command : commands) {
            try {
                AIResponse<String> response = execute(command);
                responses.add(response);

                // 模拟并发控制
                if (responses.size() % concurrencyLimit == 0) {
                    Thread.sleep(100); // 短暂休眠
                }
            } catch (Exception e) {
                responses.add(AIResponse.failure("执行失败: " + e.getMessage(), "EXECUTION_FAILED"));
            }
        }
    }

    /**
     * 验证配置
     */
    private void validateConfig() {
        if (!aiConfig.isEnabled()) {
            throw new BusinessException("AI服务未启用", "AI_SERVICE_DISABLED");
        }

        if (StringUtils.isBlank(aiConfig.getOpenclaw().getApiKey())) {
            throw new BusinessException("AI API密钥未配置", "AI_API_KEY_NOT_CONFIGURED");
        }

        if (StringUtils.isBlank(aiConfig.getOpenclaw().getBaseUrl())) {
            throw new BusinessException("AI API地址未配置", "AI_API_URL_NOT_CONFIGURED");
        }
    }

    /**
     * 构建HTTP请求
     */
    private HttpEntity<String> buildRequest(AICommand command) {
        // 构建请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + aiConfig.getOpenclaw().getApiKey());
        headers.set("X-Model", aiConfig.getOpenclaw().getModel());
        headers.set("X-Timeout", String.valueOf(command.getTimeout()));
        headers.set("X-Priority", command.getPriority().getCode());
        headers.set("X-Request-ID", UUID.randomUUID().toString());

        // 构建请求体
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("command", command.getType().name());
        requestBody.put("parameters", command.getParameters());
        requestBody.put("timeout", command.getTimeout());
        requestBody.put("priority", command.getPriority().getCode());

        // 添加缓存控制
        if (!command.isCacheEnabled()) {
            requestBody.put("no_cache", true);
        }

        // 构建HTTP实体
        return new HttpEntity<>(com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(requestBody), headers);
    }

    /**
     * 执行请求（支持重试）
     */
    private ResponseEntity<String> executeWithRetry(AICommand command, HttpEntity<String> request) {
        if (retryTemplate != null && aiConfig.isRetryEnabled()) {
            return retryTemplate.execute(context -> {
                try {
                    return doExecute(command, request);
                } catch (Exception e) {
                    log.warn("AI request failed (attempt {}): {}", context.getRetryCount() + 1, e.getMessage());
                    throw e;
                }
            });
        } else {
            return doExecute(command, request);
        }
    }

    /**
     * 实际执行请求
     */
    private ResponseEntity<String> doExecute(AICommand command, HttpEntity<String> request) {
        String url = aiConfig.getOpenClawApiUrl() + "/execute";

        try {
            log.debug("Sending AI request to {}: {}", url, command);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, request, String.class);
            log.debug("AI response received: status={}", response.getStatusCode());
            return response;

        } catch (HttpClientErrorException e) {
            // 客户端错误（4xx）
            log.error("AI request client error: status={}, body={}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new BusinessException("请求参数错误: " + e.getMessage(), "AI_REQUEST_INVALID");

        } catch (HttpServerErrorException e) {
            // 服务器错误（5xx）
            log.error("AI request server error: status={}, body={}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new BusinessException("AI服务暂时不可用", "AI_SERVICE_ERROR");

        } catch (org.springframework.web.client.ResourceAccessException e) {
            // 网络连接错误
            log.error("AI request connection error: {}", e.getMessage());
            throw new BusinessException("无法连接到AI服务", "AI_CONNECTION_ERROR");

        } catch (Exception e) {
            // 其他错误
            log.error("AI request unexpected error: {}", e.getMessage(), e);
            throw new BusinessException("AI请求失败", "AI_REQUEST_FAILED");
        }
    }

    /**
     * 解析响应
     */
    private AIResponse<String> parseResponse(ResponseEntity<String> response, long processingTime) {
        try {
            if (response.getStatusCode() == HttpStatus.OK) {
                // 解析成功响应
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                Map<String, Object> responseMap = mapper.readValue(response.getBody(), Map.class);

                boolean success = (boolean) responseMap.getOrDefault("success", true);
                String result = responseMap.get("result") != null ? responseMap.get("result").toString() : null;
                double confidence = (double) responseMap.getOrDefault("confidence", 1.0);
                String errorCode = (String) responseMap.get("errorCode");
                String message = (String) responseMap.get("message");

                AIResponse<String> aiResponse = new AIResponse<>();
                aiResponse.setSuccess(success);
                aiResponse.setResult(result);
                aiResponse.setConfidence(confidence);
                aiResponse.setProcessingTime(processingTime);
                aiResponse.setErrorCode(errorCode);
                aiResponse.setMessage(message);

                // 添加额外信息
                aiResponse.addExtraData("statusCode", response.getStatusCode().value());
                aiResponse.addExtraData("responseTime", processingTime);

                return aiResponse;

            } else {
                // 处理错误响应
                return AIResponse.failure("AI服务返回错误: " + response.getStatusCode(), "AI_SERVICE_ERROR");
            }

        } catch (Exception e) {
            log.error("Failed to parse AI response: {}", e.getMessage(), e);
            return AIResponse.failure("AI响应解析失败", "AI_RESPONSE_PARSE_ERROR");
        }
    }

    /**
     * 获取AI服务健康状态
     */
    public Result<Boolean> healthCheck() {
        try {
            if (!aiConfig.isEnabled()) {
                return Result.failure("AI服务未启用", "AI_SERVICE_DISABLED");
            }

            String url = aiConfig.getOpenClawApiUrl() + "/health";
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                return Result.success(true);
            } else {
                return Result.failure("AI服务健康检查失败: " + response.getStatusCode(), "AI_HEALTH_CHECK_FAILED");
            }

        } catch (Exception e) {
            log.error("AI health check error: {}", e.getMessage(), e);
            return Result.failure("AI服务健康检查失败: " + e.getMessage(), "AI_HEALTH_CHECK_FAILED");
        }
    }

    /**
     * 获取AI服务配置信息
     */
    public Result<AIConfig> getConfigInfo() {
        try {
            return Result.success(aiConfig);
        } catch (Exception e) {
            log.error("Failed to get AI config: {}", e.getMessage(), e);
            return Result.failure("获取AI配置失败", "AI_CONFIG_ERROR");
        }
    }

    /**
     * 更新AI配置
     */
    public Result<Void> updateConfig(AIConfig newConfig) {
        try {
            this.aiConfig = newConfig;
            return Result.success("AI配置更新成功");
        } catch (Exception e) {
            log.error("Failed to update AI config: {}", e.getMessage(), e);
            return Result.failure("AI配置更新失败", "AI_CONFIG_UPDATE_FAILED");
        }
    }

    /**
     * 获取支持的AI模型列表
     */
    public Result<List<String>> getAvailableModels() {
        try {
            // 这里应该调用实际的API获取模型列表
            List<String> models = new ArrayList<>();
            models.add("claude-3-opus");
            models.add("claude-3-sonnet");
            models.add("claude-3-haiku");
            models.add("gpt-4");
            models.add("gpt-3.5-turbo");
            return Result.success(models);
        } catch (Exception e) {
            log.error("Failed to get available models: {}", e.getMessage(), e);
            return Result.failure("获取AI模型列表失败", "AI_MODELS_ERROR");
        }
    }
}
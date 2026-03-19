package com.shop.ai.ai;

import com.shop.ai.config.AIConfig;
import com.shop.ai.exception.BusinessException;
import com.shop.ai.utils.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AI服务实现类
 *
 * 提供AI指令的执行、缓存、监控等完整服务
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
@Service
@Slf4j
public class AIService {

    @Autowired
    private AIClient aiClient;

    @Autowired
    private AIConfig aiConfig;

    @Autowired
    private AICommandRepository commandRepository;

    @Autowired
    private AIRateLimiter rateLimiter;

    /**
     * 执行AI指令
     */
    public AIResponse<String> executeCommand(AICommand command) {
        log.info("Executing AI command: type={}, priority={}", command.getType(), command.getPriority());

        try {
            // 1. 检查服务是否启用
            if (!aiConfig.isEnabled()) {
                throw new BusinessException("AI服务未启用", "AI_SERVICE_DISABLED");
            }

            // 2. 检查限流
            if (aiConfig.isRateLimitEnabled() && !rateLimiter.allowRequest(command.getPriority())) {
                throw new BusinessException("请求过于频繁，请稍后重试", "RATE_LIMIT_EXCEEDED");
            }

            // 3. 记录命令执行
            AICommandRecord record = createCommandRecord(command);

            try {
                // 4. 执行AI指令（带缓存）
                AIResponse<String> response = executeWithCache(command);

                // 5. 更新执行记录
                updateCommandRecord(record, response);

                // 6. 记录监控指标
                recordMetrics(command, response);

                log.info("AI command executed successfully: commandId={}, processingTime={}ms, confidence={}",
                        record.getId(), response.getProcessingTime(), response.getConfidence());

                return response;

            } catch (Exception e) {
                // 执行失败，更新记录
                updateCommandRecordOnFailure(record, e);
                throw e;
            }

        } catch (BusinessException e) {
            log.warn("AI command execution failed: {}", e.getMessage());
            return AIResponse.failure(e.getMessage(), e.getErrorCode());
        } catch (Exception e) {
            log.error("AI command execution error: {}", e.getMessage(), e);
            return AIResponse.failure("AI服务执行失败", "AI_COMMAND_EXECUTION_FAILED");
        }
    }

    /**
     * 批量执行AI指令
     */
    public List<AIResponse<String>> executeBatch(List<AICommand> commands) {
        log.info("Executing batch AI commands: count={}", commands.size());

        try {
            // 1. 检查服务是否启用
            if (!aiConfig.isEnabled()) {
                throw new BusinessException("AI服务未启用", "AI_SERVICE_DISABLED");
            }

            // 2. 批量执行
            List<AIResponse<String>> responses = aiClient.executeBatch(commands);

            // 3. 记录执行结果
            for (int i = 0; i < commands.size(); i++) {
                AICommand command = commands.get(i);
                AIResponse<String> response = responses.get(i);

                AICommandRecord record = createCommandRecord(command);
                updateCommandRecord(record, response);
            }

            log.info("Batch AI commands executed: success={}/{}",
                    responses.stream().filter(AIResponse::isSuccess).count(),
                    responses.size());

            return responses;

        } catch (BusinessException e) {
            log.warn("Batch AI commands execution failed: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Batch AI commands execution error: {}", e.getMessage(), e);
            throw new BusinessException("批量AI指令执行失败", "AI_BATCH_EXECUTION_FAILED");
        }
    }

    /**
     * 带缓存的AI指令执行
     */
    @Cacheable(
        value = "ai:command",
        key = "#command.cacheKey",
        unless = "#result == null || !#result.success || !#result.cacheEnabled",
        condition = "#command.cacheEnabled"
    )
    public AIResponse<String> executeWithCache(AICommand command) {
        // 如果没有缓存或缓存未命中，直接执行
        return aiClient.execute(command);
    }

    /**
     * 清除AI指令缓存
     */
    @CacheEvict(value = "ai:command", allEntries = true)
    public void clearCache() {
        log.info("AI command cache cleared");
    }

    /**
     * 清除指定指令缓存
     */
    @CacheEvict(value = "ai:command", key = "#command.cacheKey")
    public void clearCache(AICommand command) {
        log.info("AI command cache cleared for: type={}", command.getType());
    }

    /**
     * 分析数据
     */
    public AIResponse<Map<String, Object>> analyzeData(Map<String, Object> data, String analysisType) {
        try {
            AICommand command = AICommand.builder()
                    .type(AICommandType.ANALYZE_DATA)
                    .parameter("data", data)
                    .parameter("analysisType", analysisType)
                    .timeout(10000)
                    .priority(AIPriority.MEDIUM)
                    .build();

            AIResponse<String> response = executeCommand(command);

            if (response.isSuccess()) {
                // 将字符串响应转换为Map
                try {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> result = new com.fasterxml.jackson.databind.ObjectMapper()
                            .readValue(response.getResult(), Map.class);

                    AIResponse<Map<String, Object>> typedResponse = new AIResponse<>();
                    typedResponse.setSuccess(response.isSuccess());
                    typedResponse.setResult(result);
                    typedResponse.setConfidence(response.getConfidence());
                    typedResponse.setProcessingTime(response.getProcessingTime());
                    typedResponse.setMessage(response.getMessage());
                    typedResponse.setErrorCode(response.getErrorCode());
                    typedResponse.setExtraData(response.getExtraData());

                    return typedResponse;

                } catch (Exception e) {
                    log.error("Failed to parse analysis result: {}", e.getMessage(), e);
                    return AIResponse.failure("数据分析结果解析失败", "AI_ANALYSIS_PARSE_ERROR");
                }
            } else {
                return AIResponse.failure(response.getMessage(), response.getErrorCode());
            }

        } catch (Exception e) {
            log.error("Data analysis error: {}", e.getMessage(), e);
            return AIResponse.failure("数据分析失败", "AI_ANALYSIS_FAILED");
        }
    }

    /**
     * 生成报告
     */
    public AIResponse<String> generateReport(Map<String, Object> parameters) {
        try {
            AICommand command = AICommand.builder()
                    .type(AICommandType.GENERATE_REPORT)
                    .parameters(parameters)
                    .timeout(15000)
                    .priority(AIPriority.LOW)
                    .cacheEnabled(false) // 报告通常不需要缓存
                    .build();

            return executeCommand(command);

        } catch (Exception e) {
            log.error("Report generation error: {}", e.getMessage(), e);
            return AIResponse.failure("报告生成失败", "AI_REPORT_GENERATION_FAILED");
        }
    }

    /**
     * 获取AI服务状态
     */
    public Result<Map<String, Object>> getServiceStatus() {
        try {
            Map<String, Object> status = new ConcurrentHashMap<>();
            status.put("enabled", aiConfig.isEnabled());
            status.put("model", aiConfig.getOpenclaw().getModel());
            status.put("cacheEnabled", aiConfig.isCacheEnabled());
            status.put("rateLimitEnabled", aiConfig.isRateLimitEnabled());
            status.put("retryEnabled", aiConfig.isRetryEnabled());
            status.put("monitorEnabled", aiConfig.isMonitorEnabled());

            // 添加健康检查
            Result<Boolean> health = aiClient.healthCheck();
            status.put("healthy", health.isSuccess() ? health.getData() : false);

            // 添加统计信息
            status.put("totalCommands", commandRepository.count());
            status.put("recentSuccessRate", calculateRecentSuccessRate());

            return Result.success(status);

        } catch (Exception e) {
            log.error("Failed to get AI service status: {}", e.getMessage(), e);
            return Result.failure("获取AI服务状态失败", "AI_STATUS_ERROR");
        }
    }

    /**
     * 获取AI服务配置
     */
    public Result<AIConfig> getServiceConfig() {
        try {
            return Result.success(aiConfig);
        } catch (Exception e) {
            log.error("Failed to get AI service config: {}", e.getMessage(), e);
            return Result.failure("获取AI服务配置失败", "AI_CONFIG_ERROR");
        }
    }

    /**
     * 更新AI服务配置
     */
    public Result<Void> updateServiceConfig(AIConfig config) {
        try {
            Result<Void> result = aiClient.updateConfig(config);
            if (result.isSuccess()) {
                this.aiConfig = config;
                return Result.success("AI服务配置更新成功");
            } else {
                return result;
            }
        } catch (Exception e) {
            log.error("Failed to update AI service config: {}", e.getMessage(), e);
            return Result.failure("AI服务配置更新失败", "AI_CONFIG_UPDATE_FAILED");
        }
    }

    /**
     * 创建命令执行记录
     */
    private AICommandRecord createCommandRecord(AICommand command) {
        AICommandRecord record = new AICommandRecord();
        record.setCommandType(command.getType());
        record.setPriority(command.getPriority());
        record.setParameters(command.getParameters());
        record.setTimeout(command.getTimeout());
        record.setCacheEnabled(command.isCacheEnabled());
        record.setCreateTime(new java.util.Date());
        record.setStatus(AICommandStatus.PENDING);
        return commandRepository.save(record);
    }

    /**
     * 更新命令执行记录
     */
    private void updateCommandRecord(AICommandRecord record, AIResponse<String> response) {
        record.setStatus(response.isSuccess() ? AICommandStatus.SUCCESS : AICommandStatus.FAILED);
        record.setResult(response.getResult());
        record.setConfidence(response.getConfidence());
        record.setProcessingTime(response.getProcessingTime());
        record.setErrorMessage(response.getMessage());
        record.setUpdateTime(new java.util.Date());
        record.setFromCache(response.isFromCache());
        commandRepository.save(record);
    }

    /**
     * 更新命令执行记录（失败）
     */
    private void updateCommandRecordOnFailure(AICommandRecord record, Exception exception) {
        record.setStatus(AICommandStatus.FAILED);
        record.setErrorMessage(exception.getMessage());
        record.setUpdateTime(new java.util.Date());
        commandRepository.save(record);
    }

    /**
     * 记录监控指标
     */
    private void recordMetrics(AICommand command, AIResponse<String> response) {
        if (aiConfig.isMonitorEnabled()) {
            // 记录到监控系统
            log.debug("AI metrics: command={}, processingTime={}, confidence={}, success={}",
                    command.getType(), response.getProcessingTime(), response.getConfidence(), response.isSuccess());
        }
    }

    /**
     * 计算最近成功率
     */
    private double calculateRecentSuccessRate() {
        try {
            // 获取最近100条记录
            List<AICommandRecord> recentRecords = commandRepository.findTop100ByOrderByCreateTimeDesc();
            if (recentRecords.isEmpty()) {
                return 1.0;
            }

            long successCount = recentRecords.stream()
                    .filter(r -> r.getStatus() == AICommandStatus.SUCCESS)
                    .count();

            return (double) successCount / recentRecords.size();

        } catch (Exception e) {
            log.error("Failed to calculate success rate: {}", e.getMessage(), e);
            return 1.0;
        }
    }
}
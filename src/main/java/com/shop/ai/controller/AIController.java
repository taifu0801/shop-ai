package com.shop.ai.controller;

import com.shop.ai.ai.*;
import com.shop.ai.config.AIConfig;
import com.shop.ai.utils.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * AI控制器
 *
 * 提供AI相关的RESTful API接口
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/api/ai")
@Tag(name = "AI管理", description = "AI相关的API接口")
@Slf4j
public class AIController {

    @Autowired
    private AIService aiService;

    @PostMapping("/execute")
    @Operation(summary = "执行AI指令", description = "执行单个AI指令")
    @PreAuthorize("hasAuthority('USER')")
    public Result<AIResponse<String>> executeCommand(@Valid @RequestBody AICommandRequest request) {
        log.info("AI command execution request: command={}", request.getCommand());

        try {
            // 转换请求为AICommand
            AICommand command = convertToCommand(request);

            // 执行AI指令
            AIResponse<String> response = aiService.executeCommand(command);

            // 返回结果
            return Result.success(response);

        } catch (Exception e) {
            log.error("AI command execution failed: {}", e.getMessage(), e);
            return Result.failure("AI指令执行失败", "AI_COMMAND_EXECUTION_FAILED");
        }
    }

    @PostMapping("/batch")
    @Operation(summary = "批量执行AI指令", description = "批量执行多个AI指令")
    @PreAuthorize("hasAuthority('USER')")
    public Result<List<AIResponse<String>>> executeBatch(@Valid @RequestBody AICommandBatchRequest request) {
        log.info("AI batch execution request: count={}", request.getCommands().size());

        try {
            // 转换请求为AICommand列表
            List<AICommand> commands = request.getCommands().stream()
                    .map(this::convertToCommand)
                    .toList();

            // 批量执行AI指令
            List<AIResponse<String>> responses = aiService.executeBatch(commands);

            // 返回结果
            return Result.success(responses);

        } catch (Exception e) {
            log.error("AI batch execution failed: {}", e.getMessage(), e);
            return Result.failure("批量AI指令执行失败", "AI_BATCH_EXECUTION_FAILED");
        }
    }

    @PostMapping("/analyze")
    @Operation(summary = "数据分析", description = "执行数据分析任务")
    @PreAuthorize("hasAuthority('USER')")
    public Result<AIResponse<Map<String, Object>>> analyzeData(@Valid @RequestBody AnalysisRequest request) {
        log.info("AI analysis request: type={}", request.getAnalysisType());

        try {
            // 执行数据分析
            AIResponse<Map<String, Object>> response = aiService.analyzeData(
                    request.getData(),
                    request.getAnalysisType()
            );

            return Result.success(response);

        } catch (Exception e) {
            log.error("AI analysis failed: {}", e.getMessage(), e);
            return Result.failure("数据分析失败", "AI_ANALYSIS_FAILED");
        }
    }

    @PostMapping("/report")
    @Operation(summary = "生成报告", description = "生成AI报告")
    @PreAuthorize("hasAuthority('USER')")
    public Result<AIResponse<String>> generateReport(@Valid @RequestBody ReportRequest request) {
        log.info("AI report generation request: title={}", request.getTitle());

        try {
            // 构建报告参数
            Map<String, Object> parameters = Map.of(
                    "title", request.getTitle(),
                    "data", request.getData(),
                    "type", request.getReportType(),
                    "format", request.getFormat()
            );

            // 生成报告
            AIResponse<String> response = aiService.generateReport(parameters);

            return Result.success(response);

        } catch (Exception e) {
            log.error("AI report generation failed: {}", e.getMessage(), e);
            return Result.failure("报告生成失败", "AI_REPORT_GENERATION_FAILED");
        }
    }

    @GetMapping("/status")
    @Operation(summary = "获取AI服务状态", description = "获取AI服务的运行状态")
    @PreAuthorize("hasAuthority('USER')")
    public Result<Map<String, Object>> getServiceStatus() {
        log.info("AI service status request");

        try {
            return aiService.getServiceStatus();

        } catch (Exception e) {
            log.error("Failed to get AI service status: {}", e.getMessage(), e);
            return Result.failure("获取AI服务状态失败", "AI_STATUS_ERROR");
        }
    }

    @GetMapping("/config")
    @Operation(summary = "获取AI配置", description = "获取AI服务配置信息")
    @PreAuthorize("hasAuthority('ADMIN')")
    public Result<AIConfig> getServiceConfig() {
        log.info("AI service config request");

        try {
            return aiService.getServiceConfig();

        } catch (Exception e) {
            log.error("Failed to get AI service config: {}", e.getMessage(), e);
            return Result.failure("获取AI服务配置失败", "AI_CONFIG_ERROR");
        }
    }

    @PutMapping("/config")
    @Operation(summary = "更新AI配置", description = "更新AI服务配置")
    @PreAuthorize("hasAuthority('ADMIN')")
    public Result<Void> updateServiceConfig(@Valid @RequestBody AIConfig config) {
        log.info("AI service config update request");

        try {
            return aiService.updateServiceConfig(config);

        } catch (Exception e) {
            log.error("Failed to update AI service config: {}", e.getMessage(), e);
            return Result.failure("更新AI服务配置失败", "AI_CONFIG_UPDATE_FAILED");
        }
    }

    @PostMapping("/cache/clear")
    @Operation(summary = "清除AI缓存", description = "清除AI指令缓存")
    @PreAuthorize("hasAuthority('ADMIN')")
    public Result<Void> clearCache(@RequestBody(required = false) CacheClearRequest request) {
        log.info("AI cache clear request");

        try {
            if (request != null && request.getCommandType() != null) {
                // 清除指定指令类型的缓存
                AICommandType commandType = AICommandType.valueOf(request.getCommandType());
                AICommand dummyCommand = AICommand.builder()
                        .type(commandType)
                        .build();
                aiService.clearCache(dummyCommand);
            } else {
                // 清除所有缓存
                aiService.clearCache();
            }

            return Result.success("AI缓存清除成功");

        } catch (Exception e) {
            log.error("Failed to clear AI cache: {}", e.getMessage(), e);
            return Result.failure("清除AI缓存失败", "AI_CACHE_CLEAR_FAILED");
        }
    }

    @GetMapping("/commands")
    @Operation(summary = "获取AI指令列表", description = "分页获取AI指令执行记录")
    @PreAuthorize("hasAuthority('ADMIN')")
    public Result<Page<AICommandRecord>> getCommandList(
            @PageableDefault Pageable pageable,
            @RequestParam(required = false) String commandType,
            @RequestParam(required = false) String status) {
        log.info("AI command list request: type={}, status={}", commandType, status);

        try {
            AICommandType type = commandType != null ? AICommandType.valueOf(commandType) : null;
            AICommandStatus commandStatus = status != null ? AICommandStatus.valueOf(status) : null;

            Page<AICommandRecord> records = commandRepository.findByCriteria(type, commandStatus, pageable);

            return Result.success(records);

        } catch (Exception e) {
            log.error("Failed to get AI command list: {}", e.getMessage(), e);
            return Result.failure("获取AI指令列表失败", "AI_COMMAND_LIST_ERROR");
        }
    }

    @GetMapping("/commands/{id}")
    @Operation(summary = "获取AI指令详情", description = "获取单个AI指令的详细信息")
    @PreAuthorize("hasAuthority('ADMIN')")
    public Result<AICommandRecord> getCommandDetail(@PathVariable Long id) {
        log.info("AI command detail request: id={}", id);

        try {
            AICommandRecord record = commandRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("AI指令记录不存在"));

            return Result.success(record);

        } catch (Exception e) {
            log.error("Failed to get AI command detail: {}", e.getMessage(), e);
            return Result.failure("获取AI指令详情失败", "AI_COMMAND_DETAIL_ERROR");
        }
    }

    @GetMapping("/metrics")
    @Operation(summary = "获取AI指标", description = "获取AI服务的监控指标")
    @PreAuthorize("hasAuthority('ADMIN')")
    public Result<Map<String, Object>> getMetrics() {
        log.info("AI metrics request");

        try {
            Map<String, Object> metrics = new java.util.concurrent.ConcurrentHashMap<>();

            // 基本指标
            metrics.put("totalCommands", commandRepository.count());
            metrics.put("successRate", aiService.calculateRecentSuccessRate());

            // 性能指标
            metrics.put("avgProcessingTime", calculateAvgProcessingTime());
            metrics.put("cacheHitRate", calculateCacheHitRate());

            // 分类统计
            metrics.put("commandTypeStats", getCommandTypeStats());
            metrics.put("priorityStats", getPriorityStats());

            return Result.success(metrics);

        } catch (Exception e) {
            log.error("Failed to get AI metrics: {}", e.getMessage(), e);
            return Result.failure("获取AI指标失败", "AI_METRICS_ERROR");
        }
    }

    // ==================== 私有方法 ====================

    /**
     * 转换请求为AICommand
     */
    private AICommand convertToCommand(AICommandRequest request) {
        return AICommand.builder()
                .type(AICommandType.valueOf(request.getCommand()))
                .parameters(request.getParameters())
                .timeout(request.getTimeout() != null ? request.getTimeout() : 5000)
                .priority(request.getPriority() != null ? AIPriority.valueOf(request.getPriority()) : AIPriority.MEDIUM)
                .cacheEnabled(request.getCacheEnabled() != null ? request.getCacheEnabled() : true)
                .build();
    }

    /**
     * 计算平均处理时间
     */
    private long calculateAvgProcessingTime() {
        try {
            List<AICommandRecord> recentRecords = commandRepository.findTop100ByOrderByCreateTimeDesc();
            if (recentRecords.isEmpty()) {
                return 0;
            }

            long totalTime = recentRecords.stream()
                    .filter(r -> r.getProcessingTime() != null)
                    .mapToLong(AICommandRecord::getProcessingTime)
                    .sum();

            long count = recentRecords.stream()
                    .filter(r -> r.getProcessingTime() != null)
                    .count();

            return count > 0 ? totalTime / count : 0;

        } catch (Exception e) {
            log.error("Failed to calculate avg processing time: {}", e.getMessage(), e);
            return 0;
        }
    }

    /**
     * 计算缓存命中率
     */
    private double calculateCacheHitRate() {
        try {
            List<AICommandRecord> recentRecords = commandRepository.findTop100ByOrderByCreateTimeDesc();
            if (recentRecords.isEmpty()) {
                return 0;
            }

            long cacheHits = recentRecords.stream()
                    .filter(r -> r.isFromCache())
                    .count();

            return (double) cacheHits / recentRecords.size();

        } catch (Exception e) {
            log.error("Failed to calculate cache hit rate: {}", e.getMessage(), e);
            return 0;
        }
    }

    /**
     * 获取指令类型统计
     */
    private Map<String, Long> getCommandTypeStats() {
        try {
            // 这里应该使用JPA的group by查询，简化实现
            return Map.of(
                    "GENERATE_PRODUCT_DESCRIPTION", commandRepository.countByCommandType(AICommandType.GENERATE_PRODUCT_DESCRIPTION),
                    "PROCESS_CUSTOMER_SERVICE", commandRepository.countByCommandType(AICommandType.PROCESS_CUSTOMER_SERVICE),
                    "CREATE_MARKETING_CONTENT", commandRepository.countByCommandType(AICommandType.CREATE_MARKETING_CONTENT)
            );
        } catch (Exception e) {
            log.error("Failed to get command type stats: {}", e.getMessage(), e);
            return Map.of();
        }
    }

    /**
     * 获取优先级统计
     */
    private Map<String, Long> getPriorityStats() {
        try {
            // 简化实现
            return Map.of(
                    "HIGH", commandRepository.countByPriority(AIPriority.HIGH),
                    "MEDIUM", commandRepository.countByPriority(AIPriority.MEDIUM),
                    "LOW", commandRepository.countByPriority(AIPriority.LOW)
            );
        } catch (Exception e) {
            log.error("Failed to get priority stats: {}", e.getMessage(), e);
            return Map.of();
        }
    }
}
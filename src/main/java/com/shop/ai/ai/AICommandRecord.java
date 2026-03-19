package com.shop.ai.ai;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * AI指令记录实体
 *
 * 记录每个AI指令的执行情况
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
@Entity
@Table(name = "ai_command_records")
@EntityListeners(AuditingEntityListener.class)
@Data
public class AICommandRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "command_type", nullable = false, length = 50)
    private AICommandType commandType;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 20)
    private AIPriority priority;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AICommandStatus status;

    @Column(name = "parameters", columnDefinition = "TEXT")
    private String parameters;

    @Column(name = "result", columnDefinition = "TEXT")
    private String result;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "confidence")
    private Double confidence;

    @Column(name = "processing_time")
    private Long processingTime;

    @Column(name = "cache_enabled", nullable = false)
    private Boolean cacheEnabled = false;

    @Column(name = "from_cache", nullable = false)
    private Boolean fromCache = false;

    @Column(name = "timeout", nullable = false)
    private Integer timeout;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "api_key", length = 100)
    private String apiKey;

    @Column(name = "retry_count")
    private Integer retryCount = 0;

    @CreatedDate
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;

    @LastModifiedDate
    @Column(name = "update_time", nullable = false)
    private LocalDateTime updateTime;

    /**
     * 从AICommand构建记录
     */
    public static AICommandRecord fromCommand(AICommand command) {
        AICommandRecord record = new AICommandRecord();
        record.setCommandType(command.getType());
        record.setPriority(command.getPriority());
        record.setStatus(AICommandStatus.PENDING);
        record.setParameters(command.getParameters() != null ? command.getParameters().toString() : null);
        record.setCacheEnabled(command.isCacheEnabled());
        record.setTimeout(command.getTimeout());
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        return record;
    }

    /**
     * 设置执行成功
     */
    public void setSuccess(String result, double confidence, long processingTime) {
        this.status = AICommandStatus.SUCCESS;
        this.result = result;
        this.confidence = confidence;
        this.processingTime = processingTime;
        this.updateTime = LocalDateTime.now();
    }

    /**
     * 设置执行失败
     */
    public void setFailure(String errorMessage, long processingTime) {
        this.status = AICommandStatus.FAILED;
        this.errorMessage = errorMessage;
        this.processingTime = processingTime;
        this.updateTime = LocalDateTime.now();
    }

    /**
     * 设置超时
     */
    public void setTimeout(String errorMessage) {
        this.status = AICommandStatus.TIMEOUT;
        this.errorMessage = errorMessage;
        this.updateTime = LocalDateTime.now();
    }

    /**
     * 设置取消
     */
    public void setCancelled(String errorMessage) {
        this.status = AICommandStatus.CANCELLED;
        this.errorMessage = errorMessage;
        this.updateTime = LocalDateTime.now();
    }

    /**
     * 增加重试次数
     */
    public void incrementRetryCount() {
        this.retryCount = (this.retryCount == null ? 0 : this.retryCount) + 1;
        this.status = AICommandStatus.RETRIED;
        this.updateTime = LocalDateTime.now();
    }

    /**
     * 判断是否成功
     */
    public boolean isSuccess() {
        return status == AICommandStatus.SUCCESS;
    }

    /**
     * 判断是否失败
     */
    public boolean isFailure() {
        return status == AICommandStatus.FAILED || status == AICommandStatus.TIMEOUT || status == AICommandStatus.CANCELLED;
    }

    /**
     * 判断是否来自缓存
     */
    public boolean isFromCache() {
        return Boolean.TRUE.equals(fromCache);
    }

    /**
     * 获取执行时长（秒）
     */
    public long getExecutionTimeSeconds() {
        if (processingTime == null) {
            return 0;
        }
        return processingTime / 1000;
    }

    /**
     * 获取执行时长（格式化）
     */
    public String getFormattedExecutionTime() {
        if (processingTime == null) {
            return "N/A";
        }
        if (processingTime < 1000) {
            return processingTime + "ms";
        }
        return String.format("%.2fs", processingTime / 1000.0);
    }

    @Override
    public String toString() {
        return "AICommandRecord{" +
                "id=" + id +
                ", commandType=" + commandType +
                ", priority=" + priority +
                ", status=" + status +
                ", confidence=" + confidence +
                ", processingTime=" + processingTime +
                ", fromCache=" + fromCache +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                '}';
    }
}
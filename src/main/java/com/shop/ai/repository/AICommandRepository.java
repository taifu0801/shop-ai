package com.shop.ai.repository;

import com.shop.ai.ai.AICommandRecord;
import com.shop.ai.ai.AICommandStatus;
import com.shop.ai.ai.AICommandType;
import com.shop.ai.ai.AIPriority;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * AI指令记录数据访问层
 *
 * 提供AI指令记录的数据库操作接口
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
@Repository
public interface AICommandRepository extends JpaRepository<AICommandRecord, Long> {

    /**
     * 根据指令类型查找
     */
    Page<AICommandRecord> findByCommandType(AICommandType commandType, Pageable pageable);

    /**
     * 根据状态查找
     */
    Page<AICommandRecord> findByStatus(AICommandStatus status, Pageable pageable);

    /**
     * 根据优先级查找
     */
    Page<AICommandRecord> findByPriority(AIPriority priority, Pageable pageable);

    /**
     * 根据用户ID查找
     */
    Page<AICommandRecord> findByUserId(Long userId, Pageable pageable);

    /**
     * 根据API密钥查找
     */
    Page<AICommandRecord> findByApiKey(String apiKey, Pageable pageable);

    /**
     * 根据时间范围查找
     */
    Page<AICommandRecord> findByCreateTimeBetween(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    /**
     * 根据条件组合查询
     */
    @Query("SELECT r FROM AICommandRecord r WHERE " +
            "(:commandType IS NULL OR r.commandType = :commandType) AND " +
            "(:status IS NULL OR r.status = :status) AND " +
            "(:priority IS NULL OR r.priority = :priority) AND " +
            "(:userId IS NULL OR r.userId = :userId) AND " +
            "(:startTime IS NULL OR r.createTime >= :startTime) AND " +
            "(:endTime IS NULL OR r.createTime <= :endTime)")
    Page<AICommandRecord> findByCriteria(
            @Param("commandType") AICommandType commandType,
            @Param("status") AICommandStatus status,
            @Param("priority") AIPriority priority,
            @Param("userId") Long userId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable);

    /**
     * 获取最近执行的记录
     */
    @Query("SELECT r FROM AICommandRecord r ORDER BY r.createTime DESC")
    List<AICommandRecord> findTop100ByOrderByCreateTimeDesc();

    /**
     * 获取指定时间内的成功记录
     */
    @Query("SELECT r FROM AICommandRecord r WHERE r.status = :status AND r.createTime > :time")
    List<AICommandRecord> findByStatusAndCreateTimeAfter(
            @Param("status") AICommandStatus status,
            @Param("time") LocalDateTime time);

    /**
     * 统计指定时间内的执行次数
     */
    @Query("SELECT COUNT(r) FROM AICommandRecord r WHERE r.createTime BETWEEN :startTime AND :endTime")
    long countByCreateTimeBetween(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 统计指定时间内的成功次数
     */
    @Query("SELECT COUNT(r) FROM AICommandRecord r WHERE r.status = :status AND r.createTime BETWEEN :startTime AND :endTime")
    long countByStatusAndCreateTimeBetween(
            @Param("status") AICommandStatus status,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 统计不同指令类型的执行次数
     */
    @Query("SELECT r.commandType, COUNT(r) FROM AICommandRecord r GROUP BY r.commandType")
    List<Object[]> countByCommandTypeGroupBy();

    /**
     * 统计不同优先级的执行次数
     */
    @Query("SELECT r.priority, COUNT(r) FROM AICommandRecord r GROUP BY r.priority")
    List<Object[]> countByPriorityGroupBy();

    /**
     * 获取平均处理时间
     */
    @Query("SELECT AVG(r.processingTime) FROM AICommandRecord r WHERE r.status = :status")
    Optional<Double> findAvgProcessingTimeByStatus(@Param("status") AICommandStatus status);

    /**
     * 获取缓存命中率
     */
    @Query("SELECT COUNT(CASE WHEN r.fromCache = true THEN 1 END) * 1.0 / COUNT(r) FROM AICommandRecord r")
    Optional<Double> findCacheHitRate();

    /**
     * 统计指定指令类型的数量
     */
    long countByCommandType(AICommandType commandType);

    /**
     * 统计指定优先级的数量
     */
    long countByPriority(AIPriority priority);

    /**
     * 获取最活跃的API密钥（按调用次数）
     */
    @Query("SELECT r.apiKey, COUNT(r) as count FROM AICommandRecord r WHERE r.apiKey IS NOT NULL GROUP BY r.apiKey ORDER BY count DESC")
    List<Object[]> findMostActiveApiKeys();

    /**
     * 清理指定时间之前的记录
     */
    @Query("DELETE FROM AICommandRecord r WHERE r.createTime < :cutoffTime")
    void deleteByCreateTimeBefore(@Param("cutoffTime") LocalDateTime cutoffTime);

    /**
     * 获取最近的慢查询（处理时间超过阈值）
     */
    @Query("SELECT r FROM AICommandRecord r WHERE r.processingTime > :threshold ORDER BY r.createTime DESC")
    List<AICommandRecord> findSlowQueries(@Param("threshold") long threshold);

    /**
     * 统计每小时的执行数量
     */
    @Query("SELECT FUNCTION('HOUR', r.createTime), COUNT(r) FROM AICommandRecord r WHERE r.createTime > :startTime GROUP BY FUNCTION('HOUR', r.createTime)")
    List<Object[]> countByHour(@Param("startTime") LocalDateTime startTime);
}
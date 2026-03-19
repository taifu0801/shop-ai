package com.shop.ai.repository;

import com.shop.ai.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 用户数据访问层
 *
 * 提供用户数据的数据库操作接口
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {

    /**
     * 根据用户名查找用户
     */
    Optional<UserEntity> findByUsername(String username);

    /**
     * 根据邮箱查找用户
     */
    Optional<UserEntity> findByEmail(String email);

    /**
     * 根据手机号查找用户
     */
    Optional<UserEntity> findByPhone(String phone);

    /**
     * 根据API密钥查找用户
     */
    Optional<UserEntity> findByApiKey(String apiKey);

    /**
     * 检查用户名是否存在
     */
    boolean existsByUsername(String username);

    /**
     * 检查邮箱是否存在
     */
    boolean existsByEmail(String email);

    /**
     * 检查手机号是否存在
     */
    boolean existsByPhone(String phone);

    /**
     * 根据启用状态查找用户列表
     */
    List<UserEntity> findByEnabled(Boolean enabled);

    /**
     * 根据用户类型查找用户列表
     */
    List<UserEntity> findByUserType(String userType);

    /**
     * 根据最后登录时间范围查找用户
     */
    List<UserEntity> findByLastLoginTimeBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 更新用户最后登录信息
     */
    @Modifying
    @Query("UPDATE UserEntity u SET u.lastLoginTime = :lastLoginTime, u.lastLoginIp = :lastLoginIp, u.loginCount = u.loginCount + 1 WHERE u.id = :userId")
    void updateLoginInfo(@Param("userId") Long userId,
                        @Param("lastLoginTime") LocalDateTime lastLoginTime,
                        @Param("lastLoginIp") String lastLoginIp);

    /**
     * 更新用户API密钥
     */
    @Modifying
    @Query("UPDATE UserEntity u SET u.apiKey = :apiKey WHERE u.id = :userId")
    void updateApiKey(@Param("userId") Long userId, @Param("apiKey") String apiKey);

    /**
     * 更新用户启用状态
     */
    @Modifying
    @Query("UPDATE UserEntity u SET u.enabled = :enabled WHERE u.id = :userId")
    void updateEnabledStatus(@Param("userId") Long userId, @Param("enabled") Boolean enabled);

    /**
     * 统计指定时间后注册的用户数量
     */
    @Query("SELECT COUNT(u) FROM UserEntity u WHERE u.createTime > :createTime")
    long countUsersRegisteredAfter(@Param("createTime") LocalDateTime createTime);

    /**
     * 统计活跃用户数量（最近30天有登录）
     */
    @Query("SELECT COUNT(u) FROM UserEntity u WHERE u.lastLoginTime > :lastLoginTime")
    long countActiveUsers(@Param("lastLoginTime") LocalDateTime lastLoginTime);
}
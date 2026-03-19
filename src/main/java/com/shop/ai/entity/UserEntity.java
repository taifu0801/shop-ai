package com.shop.ai.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 用户实体类
 *
 * 存储系统用户的基本信息，包括认证信息和权限设置
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(columnNames = "username"),
        @UniqueConstraint(columnNames = "email"),
        @UniqueConstraint(columnNames = "phone")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度必须在3-50个字符之间")
    @Column(nullable = false, length = 50)
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 200, message = "密码长度必须在6-200个字符之间")
    @Column(nullable = false, length = 200)
    private String password;

    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @Column(nullable = false, length = 100)
    private String email;

    @Size(min = 11, max = 15, message = "手机号格式不正确")
    @Column(length = 15)
    private String phone;

    @NotBlank(message = "用户昵称不能为空")
    @Column(name = "nick_name", nullable = false, length = 100)
    private String nickName;

    @Column(length = 200)
    private String avatar;

    @Column(name = "user_type", nullable = false, length = 20)
    private String userType = "NORMAL";

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(name = "email_verified", nullable = false)
    private Boolean emailVerified = false;

    @Column(name = "phone_verified", nullable = false)
    private Boolean phoneVerified = false;

    @Column(name = "api_key", length = 100)
    private String apiKey;

    @Column(name = "last_login_time")
    private LocalDateTime lastLoginTime;

    @Column(name = "last_login_ip", length = 45)
    private String lastLoginIp;

    @Column(name = "login_count")
    private Integer loginCount = 0;

    @CreatedDate
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;

    @LastModifiedDate
    @Column(name = "update_time", nullable = false)
    private LocalDateTime updateTime;

    @Column(length = 200)
    private String remark;

    /**
     * 用户角色：ADMIN, MANAGER, USER
     */
    public enum UserType {
        ADMIN, MANAGER, USER
    }
}
package com.shop.ai.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户信息数据传输对象
 *
 * 用于向客户端返回用户信息，不包含敏感数据
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
@Data
public class UserDTO {

    private Long id;

    private String username;

    private String email;

    private String phone;

    private String nickName;

    private String avatar;

    private String userType;

    private Boolean enabled;

    private Boolean emailVerified;

    private Boolean phoneVerified;

    private String apiKey;

    private LocalDateTime lastLoginTime;

    private String lastLoginIp;

    private Integer loginCount;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private String remark;

    /**
     * 用户角色类型
     */
    public enum UserType {
        ADMIN("管理员"),
        MANAGER("运营经理"),
        USER("普通用户");

        private final String description;

        UserType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}
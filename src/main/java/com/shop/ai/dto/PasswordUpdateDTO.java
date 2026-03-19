package com.shop.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 密码更新数据传输对象
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
@Data
public class PasswordUpdateDTO {

    @NotBlank(message = "原密码不能为空")
    @Size(min = 6, max = 50, message = "原密码长度必须在6-50个字符之间")
    private String oldPassword;

    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 50, message = "新密码长度必须在6-50个字符之间")
    private String newPassword;

    @NotBlank(message = "确认新密码不能为空")
    @Size(min = 6, max = 50, message = "确认新密码长度必须在6-50个字符之间")
    private String confirmNewPassword;

    /**
     * 验证两次新密码是否一致
     */
    public boolean isNewPasswordMatch() {
        return newPassword != null && newPassword.equals(confirmNewPassword);
    }
}
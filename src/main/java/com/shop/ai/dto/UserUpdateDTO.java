package com.shop.ai.dto;

import lombok.Data;

/**
 * 用户信息更新数据传输对象
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
@Data
public class UserUpdateDTO {

    private String nickName;

    private String phone;

    private String avatar;

    private String remark;
}
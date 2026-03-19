package com.shop.ai.controller;

import com.shop.ai.dto.*;
import com.shop.ai.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理控制器
 *
 * 提供用户相关的RESTful API接口
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/api/users")
@Tag(name = "用户管理", description = "用户相关的API接口")
@Slf4j
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "新用户注册接口")
    @ResponseStatus(HttpStatus.CREATED)
    public Result<UserDTO> register(@Valid @RequestBody UserRegisterDTO registerDTO) {
        log.info("User registration request: username={}", registerDTO.getUsername());
        UserDTO user = userService.register(registerDTO);
        return Result.success(user);
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户登录获取JWT token")
    public Result<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO loginDTO) {
        log.info("User login request: username={}", loginDTO.getUsername());
        LoginResponseDTO response = userService.login(loginDTO);
        return Result.success(response);
    }

    @PostMapping("/logout")
    @Operation(summary = "用户登出", description = "用户登出接口")
    @PreAuthorize("hasAuthority('USER')")
    public Result<Void> logout() {
        log.info("User logout request");
        return Result.success("登出成功");
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取用户信息", description = "根据用户ID获取用户详细信息")
    @PreAuthorize("hasAuthority('USER')")
    public Result<UserDTO> getUser(@PathVariable Long id) {
        log.info("Get user request: userId={}", id);
        UserDTO user = userService.getUserById(id);
        return Result.success(user);
    }

    @GetMapping("/username/{username}")
    @Operation(summary = "根据用户名获取用户", description = "根据用户名获取用户信息")
    @PreAuthorize("hasAuthority('ADMIN')")
    public Result<UserDTO> getUserByUsername(@PathVariable String username) {
        log.info("Get user by username request: username={}", username);
        UserDTO user = userService.getUserByUsername(username);
        return Result.success(user);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新用户信息", description = "更新用户基本信息")
    @PreAuthorize("hasAuthority('USER')")
    public Result<UserDTO> updateUser(@PathVariable Long id, @Valid @RequestBody UserUpdateDTO updateDTO) {
        log.info("Update user request: userId={}", id);
        UserDTO user = userService.updateUser(id, updateDTO);
        return Result.success(user);
    }

    @PutMapping("/{id}/password")
    @Operation(summary = "更新用户密码", description = "更新用户登录密码")
    @PreAuthorize("hasAuthority('USER')")
    public Result<Void> updatePassword(@PathVariable Long id, @Valid @RequestBody PasswordUpdateDTO passwordUpdateDTO) {
        log.info("Update user password request: userId={}", id);
        userService.updatePassword(id, passwordUpdateDTO);
        return Result.success("密码更新成功");
    }

    @PostMapping("/{id}/api-key/refresh")
    @Operation(summary = "刷新API密钥", description = "重新生成用户的API密钥")
    @PreAuthorize("hasAuthority('USER')")
    public Result<String> refreshApiKey(@PathVariable Long id) {
        log.info("Refresh API key request: userId={}", id);
        String newApiKey = userService.refreshApiKey(id);
        return Result.success(newApiKey);
    }

    @PostMapping("/{id}/enabled")
    @Operation(summary = "设置用户启用状态", description = "启用或禁用用户账户")
    @PreAuthorize("hasAuthority('ADMIN')")
    public Result<Void> setUserEnabled(@PathVariable Long id, @RequestParam boolean enabled) {
        log.info("Set user enabled request: userId={}, enabled={}", id, enabled);
        userService.setUserEnabled(id, enabled);
        return Result.success(enabled ? "用户已启用" : "用户已禁用");
    }

    @GetMapping
    @Operation(summary = "获取用户列表", description = "分页获取所有用户列表")
    @PreAuthorize("hasAuthority('ADMIN')")
    public Result<Page<UserDTO>> getUserList(@PageableDefault Pageable pageable) {
        log.info("Get user list request");
        Page<UserDTO> userPage = userService.getUserList(pageable);
        return Result.success(userPage);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户", description = "删除指定用户")
    @PreAuthorize("hasAuthority('ADMIN')")
    public Result<Void> deleteUser(@PathVariable Long id) {
        log.info("Delete user request: userId={}", id);
        userService.deleteUser(id);
        return Result.success("用户删除成功");
    }

    @GetMapping("/me")
    @Operation(summary = "获取当前用户信息", description = "获取当前登录用户的信息")
    @PreAuthorize("hasAuthority('USER')")
    public Result<UserDTO> getCurrentUser() {
        log.info("Get current user request");
        // 实际项目中应该从SecurityContext中获取当前用户
        UserDTO user = new UserDTO();
        user.setUsername("currentUser");
        return Result.success(user);
    }

    @GetMapping("/check/api-key")
    @Operation(summary = "验证API密钥", description = "验证API密钥的有效性")
    public Result<UserDTO> validateApiKey(@RequestHeader("X-API-Key") String apiKey) {
        log.info("Validate API key request");
        UserDTO user = userService.getUserByApiKey(apiKey);
        return Result.success(user);
    }
}
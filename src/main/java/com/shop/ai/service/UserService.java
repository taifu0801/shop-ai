package com.shop.ai.service;

import com.shop.ai.dto.*;
import com.shop.ai.entity.UserEntity;
import com.shop.ai.exception.BusinessException;
import com.shop.ai.exception.UserNotFoundException;
import com.shop.ai.repository.UserRepository;
import com.shop.ai.utils.JwtUtils;
import com.shop.ai.utils.PasswordEncoder;
import com.shop.ai.utils.ValidationUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 用户服务类
 *
 * 提供用户相关的业务逻辑处理，包括用户注册、登录、信息管理等
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
@Service
@Slf4j
@Transactional(rollbackFor = Exception.class)
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 用户注册
     *
     * @param registerDTO 注册信息
     * @return 用户信息DTO
     * @throws BusinessException 当注册信息不合法时抛出
     */
    public UserDTO register(UserRegisterDTO registerDTO) {
        log.info("Processing user registration: username={}", registerDTO.getUsername());

        // 1. 验证注册数据
        validateRegisterData(registerDTO);

        // 2. 检查用户名、邮箱、手机号是否已存在
        checkDuplicateUserInfo(registerDTO);

        // 3. 创建用户实体
        UserEntity user = createUserEntity(registerDTO);

        // 4. 保存用户
        user = userRepository.save(user);

        // 5. 生成API密钥
        String apiKey = generateApiKey(user.getId());
        userRepository.updateApiKey(user.getId(), apiKey);

        // 6. 转换为DTO并返回
        UserDTO userDTO = convertToDTO(user);
        userDTO.setApiKey(apiKey);

        log.info("User registered successfully: userId={}, username={}", user.getId(), user.getUsername());
        return userDTO;
    }

    /**
     * 用户登录
     *
     * @param loginDTO 登录信息
     * @return 包含JWT token和用户信息的响应
     * @throws BusinessException 当登录信息不合法时抛出
     */
    public LoginResponseDTO login(LoginRequestDTO loginDTO) {
        log.info("Processing user login: username={}", loginDTO.getUsername());

        // 1. 查找用户
        UserEntity user = userRepository.findByUsername(loginDTO.getUsername())
                .orElseThrow(() -> new UserNotFoundException("用户不存在: " + loginDTO.getUsername()));

        // 2. 验证密码
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            log.warn("Invalid password for user: username={}", loginDTO.getUsername());
            throw new BusinessException("用户名或密码错误", "INVALID_CREDENTIALS");
        }

        // 3. 检查用户是否启用
        if (!user.getEnabled()) {
            log.warn("User account is disabled: username={}", loginDTO.getUsername());
            throw new BusinessException("用户账户已被禁用", "ACCOUNT_DISABLED");
        }

        // 4. 更新登录信息
        updateLoginInfo(user, loginDTO);

        // 5. 生成JWT token
        String token = jwtUtils.generateToken(user.getUsername(), user.getId());

        // 6. 转换为DTO并返回
        LoginResponseDTO response = new LoginResponseDTO();
        response.setToken(token);
        response.setUser(convertToDTO(user));
        response.setExpiresIn(jwtUtils.getExpirationTime());

        log.info("User logged in successfully: userId={}, username={}", user.getId(), user.getUsername());
        return response;
    }

    /**
     * 根据用户ID获取用户信息
     *
     * @param userId 用户ID
     * @return 用户信息DTO
     * @throws UserNotFoundException 当用户不存在时抛出
     */
    public UserDTO getUserById(Long userId) {
        log.debug("Getting user by id: userId={}", userId);

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        return convertToDTO(user);
    }

    /**
     * 根据用户名获取用户信息
     *
     * @param username 用户名
     * @return 用户信息DTO
     * @throws UserNotFoundException 当用户不存在时抛出
     */
    public UserDTO getUserByUsername(String username) {
        log.debug("Getting user by username: username={}", username);

        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("用户不存在: " + username));

        return convertToDTO(user);
    }

    /**
     * 更新用户信息
     *
     * @param userId 用户ID
     * @param updateDTO 更新信息
     * @return 更新后的用户信息DTO
     */
    public UserDTO updateUser(Long userId, UserUpdateDTO updateDTO) {
        log.info("Updating user information: userId={}", userId);

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        // 验证并更新用户信息
        updateUserInfo(user, updateDTO);

        user = userRepository.save(user);

        log.info("User information updated successfully: userId={}", userId);
        return convertToDTO(user);
    }

    /**
     * 更新用户密码
     *
     * @param userId 用户ID
     * @param passwordUpdateDTO 密码更新信息
     * @throws BusinessException 当密码信息不合法时抛出
     */
    public void updatePassword(Long userId, PasswordUpdateDTO passwordUpdateDTO) {
        log.info("Updating user password: userId={}", userId);

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        // 验证原密码
        if (!passwordEncoder.matches(passwordUpdateDTO.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码不正确", "INVALID_OLD_PASSWORD");
        }

        // 验证新密码强度
        if (!ValidationUtils.isStrongPassword(passwordUpdateDTO.getNewPassword())) {
            throw new BusinessException("新密码强度不够", "WEAK_PASSWORD");
        }

        // 更新密码
        user.setPassword(passwordEncoder.encode(passwordUpdateDTO.getNewPassword()));
        userRepository.save(user);

        log.info("User password updated successfully: userId={}", userId);
    }

    /**
     * 禁用/启用用户
     *
     * @param userId 用户ID
     * @param enabled 启用状态
     */
    public void setUserEnabled(Long userId, boolean enabled) {
        log.info("Setting user enabled status: userId={}, enabled={}", userId, enabled);

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        userRepository.updateEnabledStatus(userId, enabled);

        log.info("User enabled status updated: userId={}, enabled={}", userId, enabled);
    }

    /**
     * 根据API密钥获取用户信息
     *
     * @param apiKey API密钥
     * @return 用户信息DTO
     * @throws UserNotFoundException 当API密钥无效时抛出
     */
    public UserDTO getUserByApiKey(String apiKey) {
        log.debug("Getting user by api key");

        UserEntity user = userRepository.findByApiKey(apiKey)
                .orElseThrow(() -> new BusinessException("无效的API密钥", "INVALID_API_KEY"));

        return convertToDTO(user);
    }

    /**
     * 刷新用户API密钥
     *
     * @param userId 用户ID
     * @return 新的API密钥
     * @throws UserNotFoundException 当用户不存在时抛出
     */
    public String refreshApiKey(Long userId) {
        log.info("Refreshing API key for user: userId={}", userId);

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        String newApiKey = generateApiKey(userId);
        userRepository.updateApiKey(userId, newApiKey);

        log.info("API key refreshed successfully for user: userId={}", userId);
        return newApiKey;
    }

    /**
     * 分页查询用户列表
     *
     * @param pageable 分页参数
     * @return 用户信息分页列表
     */
    public Page<UserDTO> getUserList(Pageable pageable) {
        log.debug("Getting user list with pagination");

        Page<UserEntity> userPage = userRepository.findAll(pageable);
        return userPage.map(this::convertToDTO);
    }

    /**
     * 删除用户
     *
     * @param userId 用户ID
     */
    public void deleteUser(Long userId) {
        log.info("Deleting user: userId={}", userId);

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        userRepository.delete(user);

        log.info("User deleted successfully: userId={}", userId);
    }

    // ==================== 私有方法 ====================

    /**
     * 验证注册数据
     */
    private void validateRegisterData(UserRegisterDTO dto) {
        if (!dto.isPasswordMatch()) {
            throw new BusinessException("两次输入的密码不一致", "PASSWORD_MISMATCH");
        }

        if (!ValidationUtils.isStrongPassword(dto.getPassword())) {
            throw new BusinessException("密码强度不够，必须包含字母、数字和特殊字符", "WEAK_PASSWORD");
        }

        if (dto.getPhone() != null && !ValidationUtils.isValidPhone(dto.getPhone())) {
            throw new BusinessException("手机号格式不正确", "INVALID_PHONE");
        }
    }

    /**
     * 检查重复的用户信息
     */
    private void checkDuplicateUserInfo(UserRegisterDTO dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new BusinessException("用户名已存在", "USERNAME_EXISTS");
        }

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new BusinessException("邮箱已存在", "EMAIL_EXISTS");
        }

        if (dto.getPhone() != null && userRepository.existsByPhone(dto.getPhone())) {
            throw new BusinessException("手机号已存在", "PHONE_EXISTS");
        }
    }

    /**
     * 创建用户实体
     */
    private UserEntity createUserEntity(UserRegisterDTO dto) {
        UserEntity user = new UserEntity();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setNickName(dto.getNickName());
        user.setAvatar(dto.getAvatar());
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        return user;
    }

    /**
     * 更新用户登录信息
     */
    private void updateLoginInfo(UserEntity user, LoginRequestDTO loginDTO) {
        userRepository.updateLoginInfo(
                user.getId(),
                LocalDateTime.now(),
                loginDTO.getRememberMe() // 这里简化处理，实际应获取真实IP
        );
    }

    /**
     * 生成API密钥
     */
    private String generateApiKey(Long userId) {
        return "sk-" + UUID.randomUUID().toString().replace("-", "") + "-" + userId;
    }

    /**
     * 更新用户信息
     */
    private void updateUserInfo(UserEntity user, UserUpdateDTO updateDTO) {
        if (StringUtils.isNotBlank(updateDTO.getNickName())) {
            user.setNickName(updateDTO.getNickName());
        }

        if (StringUtils.isNotBlank(updateDTO.getPhone())) {
            if (!ValidationUtils.isValidPhone(updateDTO.getPhone())) {
                throw new BusinessException("手机号格式不正确", "INVALID_PHONE");
            }
            user.setPhone(updateDTO.getPhone());
        }

        if (StringUtils.isNotBlank(updateDTO.getAvatar())) {
            user.setAvatar(updateDTO.getAvatar());
        }

        if (StringUtils.isNotBlank(updateDTO.getRemark())) {
            user.setRemark(updateDTO.getRemark());
        }

        user.setUpdateTime(LocalDateTime.now());
    }

    /**
     * 将实体转换为DTO
     */
    private UserDTO convertToDTO(UserEntity user) {
        if (user == null) {
            return null;
        }

        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setNickName(user.getNickName());
        dto.setAvatar(user.getAvatar());
        dto.setUserType(user.getUserType());
        dto.setEnabled(user.getEnabled());
        dto.setEmailVerified(user.getEmailVerified());
        dto.setPhoneVerified(user.getPhoneVerified());
        dto.setApiKey(user.getApiKey());
        dto.setLastLoginTime(user.getLastLoginTime());
        dto.setLastLoginIp(user.getLastLoginIp());
        dto.setLoginCount(user.getLoginCount());
        dto.setCreateTime(user.getCreateTime());
        dto.setUpdateTime(user.getUpdateTime());
        dto.setRemark(user.getRemark());

        return dto;
    }
}
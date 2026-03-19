# 🚀 电商AI管理系统开发规范

## 📋 代码规范总则

### 🎯 核心原则
- **可读性优先** - 代码首先是给人看的
- **一致性** - 统一的项目风格
- **可维护性** - 易于后续维护
- **可扩展性** - 支持未来功能扩展
- **安全性** - 防范常见安全漏洞

## 📁 项目结构规范

### 🏗️ 包结构规范
```
com.shop.ai
├── config/           # 配置类
├── controller/       # 控制器层
├── service/          # 业务逻辑层
├── repository/       # 数据访问层
├── entity/           # 实体类
├── dto/             # 数据传输对象
├── vo/              # 视图对象
├── exception/        # 异常处理
├── utils/            # 工具类
├── filter/           # 过滤器
├── ai/              # AI集成模块
├── integration/      # 第三方集成
└── ShopAiApplication.java  # 启动类
```

### 📄 文件命名规范
- **类名**：大驼峰命名法 (PascalCase)
  - `UserController.java`
  - `ProductService.java`
  - `OrderEntity.java`
  - `AIService.java`

- **方法名**：小驼峰命名法 (camelCase)
  - `getUserById()`
  - `createOrder()`
  - `validateUser()`
  - `executeAICommand()`

- **变量名**：小驼峰命名法
  - `userName`
  - `orderList`
  - `totalAmount`
  - `aiResponse`

- **常量名**：全大写，下划线分隔
  - `MAX_USER_COUNT`
  - `DEFAULT_PAGE_SIZE`
  - `ORDER_STATUS_PAID`
  - `AI_COMMAND_TIMEOUT`

## 🎨 代码风格规范

### 📝 JavaDoc 规范
```java
/**
 * AI服务类
 *
 * 提供与OpenClaw/OpenAI的集成能力，包括指令执行、数据分析等功能
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
@Service
public class AIService {

    /**
     * 向OpenClaw发送指令并获取响应
     *
     * @param command AI指令对象，包含指令类型和参数
     * @return AI响应结果，包含处理结果和置信度
     * @throws AICommandException 当指令执行失败时抛出
     * @throws TimeoutException 当请求超时时抛出
     */
    public AIResponse executeCommand(AICommand command) throws AICommandException, TimeoutException {
        // 方法实现
    }
}
```

### 🔧 方法设计规范

#### 方法长度控制
- **普通方法**：不超过 50 行
- **复杂方法**：不超过 100 行
- **过长方法**：需要拆分为多个子方法

#### 参数设计
```java
// ✅ 好的做法 - 参数数量合理，类型明确
public Result<OrderDTO> createOrder(Long userId, List<CartItemDTO> items, AddressDTO address) {
    // 实现逻辑
}

public AIResponse executeAICommand(AICommand command, int timeout, String priority) {
    // 实现逻辑
}

// ❌ 避免过多参数
public Result<OrderDTO> createOrder(Long userId, List<CartItemDTO> items,
                                   AddressDTO address, PaymentMethod payment,
                                   String couponCode, String remark, ...) {
    // 实现逻辑
}
```

#### 返回值规范
```java
// ✅ 统一返回格式
public class Result<T> {
    private boolean success;
    private String message;
    private T data;
    private String errorCode;

    // 静态工厂方法
    public static <T> Result<T> success(T data) {
        return new Result<>(true, "操作成功", data, null);
    }

    public static <T> Result<T> failure(String message, String errorCode) {
        return new Result<>(false, message, null, errorCode);
    }
}

// AI专用响应类
public class AIResponse<T> {
    private boolean success;
    private T result;
    private double confidence;
    private long processingTime;
    private String errorCode;
    private String message;
}
```

## 🏗️ 架构设计规范

### 🔄 分层架构规范

#### Controller 层规范
```java
@RestController
@RequestMapping("/api/ai")
@Validated
@Api(tags = "AI管理")
public class AIController {

    @Autowired
    private AIService aiService;

    @PostMapping("/execute")
    @ApiOperation("执行AI指令")
    public Result<AIResponse> executeCommand(@Valid @RequestBody AICommandDTO commandDTO) {
        // 1. 参数校验（使用@Valid）
        // 2. 调用Service层
        // 3. 返回统一格式
        AIResponse response = aiService.executeCommand(convertToCommand(commandDTO));
        return Result.success(response);
    }

    @PostMapping("/analyze")
    @ApiOperation("AI数据分析")
    public Result<AIAnalysis> analyzeData(@Valid @RequestBody AnalysisRequestDTO requestDTO) {
        AIAnalysis analysis = aiService.analyzeData(convertToRequest(requestDTO));
        return Result.success(analysis);
    }
}
```

#### Service 层规范
```java
@Service
@Transactional(rollbackFor = Exception.class)
public class AIService {

    @Autowired
    private AIClient aiClient;

    @Autowired
    private AICommandRepository commandRepository;

    /**
     * 执行AI指令
     */
    public AIResponse executeCommand(AICommand command) {
        // 1. 业务校验
        validateCommand(command);

        // 2. 记录指令执行
        AICommandRecord record = createCommandRecord(command);

        try {
            // 3. 调用AI服务
            AIResponse response = aiClient.execute(command);

            // 4. 更新执行记录
            updateCommandRecord(record, response);

            // 5. 返回结果
            return response;
        } catch (Exception e) {
            // 异常处理和重试逻辑
            handleCommandException(record, e);
            throw e;
        }
    }

    private void validateCommand(AICommand command) {
        // 指令参数校验
        if (command.getType() == null) {
            throw new AICommandException("指令类型不能为空", "INVALID_COMMAND_TYPE");
        }

        // 超时时间校验
        if (command.getTimeout() > MAX_TIMEOUT) {
            throw new AICommandException("超时时间过长", "TIMEOUT_TOO_LONG");
        }
    }
}
```

#### Repository 层规范
```java
@Repository
public interface AICommandRepository extends JpaRepository<AICommandRecord, Long> {

    /**
     * 根据指令类型查找最近的成功记录
     */
    Optional<AICommandRecord> findFirstByTypeAndStatusOrderByCreateTimeDesc(
            AICommandType type, CommandStatus status);

    /**
     * 统计指定时间内的执行次数
     */
    int countByTypeAndCreateTimeBetween(
            AICommandType type, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 查找超时的指令记录
     */
    List<AICommandRecord> findByStatusAndCreateTimeBefore(
            CommandStatus status, LocalDateTime timeoutTime);
}
```

## 🛡️ 异常处理规范

### 异常体系设计
```java
// AI基础异常
public class AIException extends RuntimeException {
    private final String errorCode;

    public AIException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}

// AI指令异常
public class AICommandException extends AIException {
    public AICommandException(String message, String errorCode) {
        super(message, errorCode);
    }
}

// AI服务异常
public class AIServiceException extends AIException {
    public AIServiceException(String message, String errorCode) {
        super(message, errorCode);
    }
}

// 超时异常
public class AI TimeoutException extends AIException {
    public AITimeoutException(String message) {
        super(message, "AI_TIMEOUT");
    }
}
```

### 全局异常处理
```java
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 处理AI指令异常
     */
    @ExceptionHandler(AICommandException.class)
    public Result<Void> handleAICommandException(AICommandException e) {
        log.warn("AI command exception: {}", e.getMessage());
        return Result.failure(e.getMessage(), e.getErrorCode());
    }

    /**
     * 处理AI服务异常
     */
    @ExceptionHandler(AIServiceException.class)
    public Result<Void> handleAIServiceException(AIServiceException e) {
        log.error("AI service exception: {}", e.getMessage(), e);
        return Result.failure("AI服务暂时不可用", "AI_SERVICE_UNAVAILABLE");
    }

    /**
     * 处理超时异常
     */
    @ExceptionHandler(TimeoutException.class)
    public Result<Void> handleTimeoutException(TimeoutException e) {
        log.warn("AI request timeout: {}", e.getMessage());
        return Result.failure("AI请求超时，请稍后重试", "AI_TIMEOUT");
    }

    /**
     * 处理参数校验异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidationException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldError().getDefaultMessage();
        return Result.failure(message, "VALIDATION_ERROR");
    }

    /**
     * 处理未捕获异常
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("System error", e);
        return Result.failure("系统繁忙，请稍后重试", "SYSTEM_ERROR");
    }
}
```

## 🔐 安全规范

### API安全
```java
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/ai/**").authenticated()
                .anyRequest().permitAll()
            )
            .addFilterBefore(apiKeyFilter(), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public APIKeyFilter apiKeyFilter() {
        return new APIKeyFilter();
    }
}

// API密钥过滤器
public class APIKeyFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                   HttpServletResponse response,
                                   FilterChain filterChain) {
        String apiKey = request.getHeader("X-API-Key");
        if (!isValidApiKey(apiKey)) {
            throw new UnauthorizedException("无效的API密钥", "INVALID_API_KEY");
        }
        filterChain.doFilter(request, response);
    }
}
```

### AI通信安全
```java
@Service
public class AICommunicationService {

    @Value("${ai.openclaw.api-key}")
    private String apiKey;

    @Value("${ai.openclaw.api-secret}")
    private String apiSecret;

    /**
     * 生成安全的请求头
     */
    private HttpHeaders createSecureHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + generateToken());
        headers.set("X-Timestamp", String.valueOf(System.currentTimeMillis()));
        headers.set("X-Signature", generateSignature());
        headers.set("Content-Type", "application/json");
        return headers;
    }

    /**
     * 生成认证token
     */
    private String generateToken() {
        // 实现token生成逻辑
        return Jwts.builder()
                .setIssuer("shop-ai")
                .setIssuedAt(new Date())
                .signWith(SignatureAlgorithm.HS256, apiSecret)
                .compact();
    }
}
```

## 📊 性能优化规范

### AI调用优化
```java
@Service
public class AICallOptimizer {

    @Cacheable(value = "ai:command", key = "#command.cacheKey")
    public AIResponse executeWithCache(AICommand command) {
        // 带缓存的AI调用
        return aiClient.execute(command);
    }

    @Async
    public CompletableFuture<AIResponse> executeAsync(AICommand command) {
        // 异步执行AI调用
        return CompletableFuture.completedFuture(aiClient.execute(command));
    }

    /**
     * 批量执行AI指令
     */
    public List<AIResponse> executeBatch(List<AICommand> commands) {
        // 批量处理，减少API调用次数
        return aiClient.executeBatch(commands);
    }
}
```

### 数据库优化
```java
// ✅ 使用分页查询
Page<AICommandRecord> findByType(AICommandType type, Pageable pageable);

// ✅ 使用索引优化查询
@Query("SELECT r FROM AICommandRecord r WHERE r.type = :type AND r.status = :status")
List<AICommandRecord> findByTypeAndStatus(@Param("type") AICommandType type,
                                         @Param("status") CommandStatus status);

// ✅ 使用JOIN FETCH优化关联查询
@Query("SELECT r FROM AICommandRecord r JOIN FETCH r.details WHERE r.id = :id")
Optional<AICommandRecord> findByIdWithDetails(@Param("id") Long id);
```

## 🧪 测试规范

### AI服务测试
```java
@SpringBootTest
@ExtendWith(MockitoExtension.class)
class AIServiceTest {

    @Mock
    private AIClient aiClient;

    @Mock
    private AICommandRepository commandRepository;

    @InjectMocks
    private AIService aiService;

    @Test
    void shouldExecuteAICommandSuccessfully() {
        // Given
        AICommand command = new AICommand();
        command.setType(AICommandType.GENERATE_PRODUCT_DESCRIPTION);
        command.setParameters(Map.of("productId", "12345"));

        AIResponse mockResponse = new AIResponse();
        mockResponse.setSuccess(true);
        mockResponse.setResult("生成的商品描述");
        mockResponse.setConfidence(0.95);

        when(aiClient.execute(any(AICommand.class))).thenReturn(mockResponse);
        when(commandRepository.save(any(AICommandRecord.class))).thenReturn(new AICommandRecord());

        // When
        AIResponse result = aiService.executeCommand(command);

        // Then
        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertEquals(0.95, result.getConfidence());
        verify(commandRepository).save(any(AICommandRecord.class));
    }

    @Test
    void shouldHandleAICommandTimeout() {
        // Given
        AICommand command = new AICommand();
        command.setTimeout(100); // 设置很短的的超时时间

        when(aiClient.execute(any(AICommand.class)))
            .thenThrow(new TimeoutException("请求超时"));

        // When & Then
        assertThrows(AITimeoutException.class, () -> aiService.executeCommand(command));
    }
}
```

### 集成测试
```java
@SpringBootTest
@AutoConfigureMockMvc
class AIControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AIService aiService;

    @Test
    void shouldReturnSuccessResponse() throws Exception {
        // Given
        AIResponse mockResponse = new AIResponse();
        mockResponse.setSuccess(true);
        mockResponse.setResult("测试结果");

        when(aiService.executeCommand(any(AICommand.class))).thenReturn(mockResponse);

        // When & Then
        mockMvc.perform(post("/api/ai/execute")
                .header("X-API-Key", "test-api-key")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"type\":\"GENERATE_PRODUCT_DESCRIPTION\",\"parameters\":{}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.result").value("测试结果"));
    }
}
```

## 📝 日志规范

### AI调用日志
```java
@Slf4j
@Service
public class AIService {

    public AIResponse executeCommand(AICommand command) {
        log.debug("Executing AI command: type={}, parameters={}",
                command.getType(), command.getParameters());

        try {
            // 执行AI调用
            AIResponse response = aiClient.execute(command);

            log.info("AI command executed successfully: commandType={}, processingTime={}ms, confidence={}",
                    command.getType(), response.getProcessingTime(), response.getConfidence());

            return response;
        } catch (AICommandException e) {
            log.warn("AI command failed: type={}, error={}", command.getType(), e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during AI command execution: type={}",
                    command.getType(), e);
            throw new AIServiceException("AI服务调用失败", "AI_CALL_FAILED");
        }
    }
}
```

### 性能监控日志
```java
@Aspect
@Component
@Slf4j
public class AIPerformanceMonitor {

    @Around("execution(* com.shop.ai.service.AIService.executeCommand(..))")
    public Object monitorAIPerformance(ProceedingJoinPoint joinPoint) {
        long startTime = System.currentTimeMillis();

        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;

            log.info("AI command performance: method={}, executionTime={}ms",
                    joinPoint.getSignature().getName(), executionTime);

            return result;
        } catch (Throwable e) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.error("AI command performance error: method={}, executionTime={}ms, error={}",
                    joinPoint.getSignature().getName(), executionTime, e.getMessage());
            throw new AIServiceException("AI服务性能异常", "AI_PERFORMANCE_ERROR");
        }
    }
}
```

## 🔧 AI集成工具类

### 配置管理
```java
@Configuration
@ConfigurationProperties(prefix = "ai.openclaw")
public class OpenClawConfig {
    private String apiUrl;
    private String apiKey;
    private String apiSecret;
    private int timeout = 5000;
    private int maxRetries = 3;
    private String model = "claude-3-opus";

    // getters and setters
}
```

### 客户端封装
```java
@Component
public class OpenClawClient {

    @Autowired
    private OpenClawConfig config;

    @Autowired
    private RestTemplate restTemplate;

    /**
     * 执行AI指令
     */
    public AIResponse execute(AICommand command) {
        // 构建请求
        HttpEntity<AICommand> request = new HttpEntity<>(command, createHeaders());

        // 执行请求并处理响应
        ResponseEntity<AIResponse> response = restTemplate.exchange(
            config.getApiUrl() + "/execute",
            HttpMethod.POST,
            request,
            AIResponse.class
        );

        return response.getBody();
    }

    /**
     * 批量执行AI指令
     */
    public List<AIResponse> executeBatch(List<AICommand> commands) {
        // 批量请求实现
        HttpEntity<List<AICommand>> request = new HttpEntity<>(commands, createHeaders());

        ResponseEntity<List<AIResponse>> response = restTemplate.exchange(
            config.getApiUrl() + "/batch",
            HttpMethod.POST,
            request,
            new ParameterizedTypeReference<List<AIResponse>>() {}
        );

        return response.getBody();
    }

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + config.getApiKey());
        headers.set("Content-Type", "application/json");
        headers.set("X-Model", config.getModel());
        return headers;
    }
}
```

---

**此规范文档为电商AI管理系统提供了全面的开发指导，特别关注AI集成和安全性！** 🤖🛒
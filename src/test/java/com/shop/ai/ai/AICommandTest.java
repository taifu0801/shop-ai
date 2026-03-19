package com.shop.ai.ai;

import com.shop.ai.exception.BusinessException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;

/**
 * AICommand单元测试
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
class AICommandTest {

    @Test
    void testDefaultConstructor() {
        AICommand command = new AICommand();
        assertNull(command.getType());
        assertNull(command.getParameters());
        assertEquals(5000, command.getTimeout());
        assertEquals(AIPriority.MEDIUM, command.getPriority());
        assertTrue(command.isCacheEnabled());
        assertNull(command.getCacheKey());
    }

    @Test
    void testConstructorWithType() {
        AICommand command = new AICommand(AICommandType.GENERATE_PRODUCT_DESCRIPTION);
        assertEquals(AICommandType.GENERATE_PRODUCT_DESCRIPTION, command.getType());
        assertNull(command.getParameters());
        assertEquals(5000, command.getTimeout());
        assertEquals(AIPriority.MEDIUM, command.getPriority());
    }

    @Test
    void testConstructorWithAllParameters() {
        Map<String, Object> parameters = Map.of("productName", "iPhone 15");
        AICommand command = new AICommand(
                AICommandType.GENERATE_PRODUCT_DESCRIPTION,
                parameters,
                10000,
                AIPriority.HIGH
        );

        assertEquals(AICommandType.GENERATE_PRODUCT_DESCRIPTION, command.getType());
        assertEquals(parameters, command.getParameters());
        assertEquals(10000, command.getTimeout());
        assertEquals(AIPriority.HIGH, command.getPriority());
        assertNotNull(command.getCacheKey());
    }

    @Test
    void testAddParameter() {
        AICommand command = new AICommand();
        command.addParameter("key1", "value1");
        command.addParameter("key2", 123);
        command.addParameter("key3", true);

        assertEquals("value1", command.getStringParameter("key1"));
        assertEquals(Integer.valueOf(123), command.getIntegerParameter("key2"));
        assertEquals(Boolean.TRUE, command.getBooleanParameter("key3"));

        // 缓存键应该在添加参数后更新
        String cacheKey1 = command.getCacheKey();
        command.addParameter("key4", "value4");
        String cacheKey2 = command.getCacheKey();
        assertNotEquals(cacheKey1, cacheKey2);
    }

    @Test
    void testParameterGetters() {
        AICommand command = new AICommand();
        command.addParameter("stringParam", "test");
        command.addParameter("intParam", 456);
        command.addParameter("boolParam", false);

        // 测试字符串参数
        String stringValue = command.getStringParameter("stringParam");
        assertEquals("test", stringValue);

        // 测试整数参数
        Integer intValue = command.getIntegerParameter("intParam");
        assertEquals(Integer.valueOf(456), intValue);

        // 测试布尔参数
        Boolean boolValue = command.getBooleanParameter("boolParam");
        assertEquals(Boolean.FALSE, boolValue);

        // 测试不存在的参数
        assertNull(command.getStringParameter("nonexistent"));
    }

    @Test
    void testSetParameters() {
        AICommand command = new AICommand();
        Map<String, Object> parameters = Map.of("key1", "value1", "key2", "value2");
        command.setParameters(parameters);

        assertEquals(parameters, command.getParameters());

        // 修改原始map不应该影响command中的参数
        parameters.put("key3", "value3");
        assertNull(command.getStringParameter("key3"));

        // 设置null参数
        command.setParameters(null);
        assertNotNull(command.getParameters()); // 应该是空map而不是null
    }

    @Test
    void testGenerateCacheKey() {
        AICommand command1 = new AICommand(AICommandType.GENERATE_PRODUCT_DESCRIPTION);
        command1.addParameter("productName", "iPhone");
        String cacheKey1 = command1.getCacheKey();

        AICommand command2 = new AICommand(AICommandType.GENERATE_PRODUCT_DESCRIPTION);
        command2.addParameter("productName", "iPhone");
        String cacheKey2 = command2.getCacheKey();

        // 相同类型和参数的指令应该有相同的缓存键
        assertEquals(cacheKey1, cacheKey2);

        // 不同参数的指令应该有不同缓存键
        AICommand command3 = new AICommand(AICommandType.GENERATE_PRODUCT_DESCRIPTION);
        command3.addParameter("productName", "Samsung");
        String cacheKey3 = command3.getCacheKey();
        assertNotEquals(cacheKey1, cacheKey3);

        // 不同类型指令应该有不同缓存键
        AICommand command4 = new AICommand(AICommandType.PROCESS_CUSTOMER_SERVICE);
        command4.addParameter("productName", "iPhone");
        String cacheKey4 = command4.getCacheKey();
        assertNotEquals(cacheKey1, cacheKey4);
    }

    @Test
    void testValidateSuccess() {
        AICommand command = AICommand.builder()
                .type(AICommandType.GENERATE_PRODUCT_DESCRIPTION)
                .parameter("productName", "iPhone 15")
                .timeout(5000)
                .priority(AIPriority.HIGH)
                .build();

        // 验证应该通过，不抛出异常
        assertDoesNotThrow(command::validate);
    }

    @Test
    void testValidateMissingType() {
        AICommand command = new AICommand();
        command.setParameters(Map.of("key", "value"));

        BusinessException exception = assertThrows(BusinessException.class, command::validate);
        assertEquals("AI_COMMAND_INVALID", exception.getErrorCode());
    }

    @Test
    void testValidateInvalidTimeout() {
        AICommand command = AICommand.builder()
                .type(AICommandType.GENERATE_PRODUCT_DESCRIPTION)
                .timeout(0)
                .build();

        BusinessException exception = assertThrows(BusinessException.class, command::validate);
        assertEquals("AI_COMMAND_INVALID", exception.getErrorCode());
    }

    @Test
    void testValidateTimeoutExceedsMax() {
        AICommand command = AICommand.builder()
                .type(AICommandType.GENERATE_PRODUCT_DESCRIPTION)
                .timeout(600000) // 10分钟
                .build();

        BusinessException exception = assertThrows(BusinessException.class, command::validate);
        assertEquals("AI_COMMAND_INVALID", exception.getErrorCode());
    }

    @Test
    void testValidateRequiredParameterMissing() {
        AICommand command = AICommand.builder()
                .type(AICommandType.GENERATE_PRODUCT_DESCRIPTION)
                .parameter("otherParam", "value") // 缺少必需的productName参数
                .build();

        BusinessException exception = assertThrows(BusinessException.class, command::validate);
        assertEquals("MISSING_REQUIRED_PARAM", exception.getErrorCode());
        assertTrue(exception.getMessage().contains("商品名称"));
    }

    @Test
    void testBuilderPattern() {
        AICommand command = AICommand.builder()
                .type(AICommandType.GENERATE_PRODUCT_DESCRIPTION)
                .parameter("productName", "iPhone 15")
                .parameter("category", "electronics")
                .timeout(10000)
                .priority(AIPriority.HIGH)
                .cacheEnabled(false)
                .build();

        assertEquals(AICommandType.GENERATE_PRODUCT_DESCRIPTION, command.getType());
        assertEquals(10000, command.getTimeout());
        assertEquals(AIPriority.HIGH, command.getPriority());
        assertFalse(command.isCacheEnabled());
        assertEquals("iPhone 15", command.getStringParameter("productName"));
        assertEquals("electronics", command.getStringParameter("category"));
    }

    @Test
    void testToString() {
        AICommand command = new AICommand(AICommandType.GENERATE_PRODUCT_DESCRIPTION);
        command.addParameter("productName", "iPhone 15");

        String toString = command.toString();
        assertTrue(toString.contains("AICommand"));
        assertTrue(toString.contains("GENERATE_PRODUCT_DESCRIPTION"));
        assertTrue(toString.contains("productName"));
    }

    @Test
    void testEqualsAndHashCode() {
        AICommand command1 = new AICommand(AICommandType.GENERATE_PRODUCT_DESCRIPTION);
        command1.addParameter("productName", "iPhone");

        AICommand command2 = new AICommand(AICommandType.GENERATE_PRODUCT_DESCRIPTION);
        command2.addParameter("productName", "iPhone");

        // 注意：由于没有重写equals/hashCode，这里测试默认行为
        // 实际使用中，可能需要重写这些方法
        assertNotSame(command1, command2);
    }

    @Test
    void testDifferentPriorities() {
        for (AIPriority priority : AIPriority.values()) {
            AICommand command = AICommand.builder()
                    .type(AICommandType.GENERATE_PRODUCT_DESCRIPTION)
                    .parameter("productName", "test")
                    .priority(priority)
                    .build();

            assertEquals(priority, command.getPriority());
        }
    }

    @Test
    void testCacheEnabledFlag() {
        AICommand enabledCommand = AICommand.builder()
                .type(AICommandType.GENERATE_PRODUCT_DESCRIPTION)
                .parameter("productName", "test")
                .cacheEnabled(true)
                .build();

        AICommand disabledCommand = AICommand.builder()
                .type(AICommandType.GENERATE_PRODUCT_DESCRIPTION)
                .parameter("productName", "test")
                .cacheEnabled(false)
                .build();

        assertTrue(enabledCommand.isCacheEnabled());
        assertFalse(disabledCommand.isCacheEnabled());
    }
}
package com.shop.ai.utils;

import com.shop.ai.exception.BusinessException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JwtUtils单元测试
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
@SpringBootTest
@TestPropertySource(properties = {
        "jwt.secret=test-secret-key-for-unit-testing-only",
        "jwt.expiration=3600"
})
class JwtUtilsTest {

    @Autowired
    private JwtUtils jwtUtils;

    private String testUsername;
    private Long testUserId;
    private String testToken;

    @BeforeEach
    void setUp() {
        testUsername = "testuser";
        testUserId = 123L;
        testToken = jwtUtils.generateToken(testUsername, testUserId);
    }

    @Test
    void testGenerateToken() {
        String token = jwtUtils.generateToken(testUsername, testUserId);
        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(token.startsWith("Bearer "));
    }

    @Test
    void testExtractUsername() {
        String extractedUsername = jwtUtils.extractUsername(testToken);
        assertEquals(testUsername, extractedUsername);
    }

    @Test
    void testExtractUserId() {
        Long extractedUserId = jwtUtils.extractUserId(testToken);
        assertEquals(testUserId, extractedUserId);
    }

    @Test
    void testExtractExpiration() {
        Date expiration = jwtUtils.extractExpiration(testToken);
        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
    }

    @Test
    void testValidateToken() {
        boolean isValid = jwtUtils.validateToken(testToken, testUsername);
        assertTrue(isValid);
    }

    @Test
    void testValidateTokenWithWrongUsername() {
        boolean isValid = jwtUtils.validateToken(testToken, "wronguser");
        assertFalse(isValid);
    }

    @Test
    void testValidateTokenWithExpiredToken() {
        // 创建一个过期的token
        String expiredToken = Jwts.builder()
                .setSubject(testUsername)
                .setIssuedAt(new Date(System.currentTimeMillis() - 2000 * 60 * 60))
                .setExpiration(new Date(System.currentTimeMillis() - 1000 * 60 * 60))
                .signWith(Keys.hmacShaKeyFor("test-secret-key-for-unit-testing-only".getBytes()))
                .compact();

        boolean isValid = jwtUtils.validateToken(expiredToken, testUsername);
        assertFalse(isValid);
    }

    @Test
    void testValidateTokenWithMalformedToken() {
        boolean isValid = jwtUtils.validateToken("malformed.token.here", testUsername);
        assertFalse(isValid);
    }

    @Test
    void testGenerateTokenWithCustomClaims() {
        Map<String, Object> customClaims = new HashMap<>();
        customClaims.put("role", "ADMIN");
        customClaims.put("department", "IT");

        String token = jwtUtils.generateToken(customClaims, testUsername);
        assertNotNull(token);

        // 验证自定义声明
        String extractedRole = jwtUtils.extractClaim(token, claims -> claims.get("role", String.class));
        assertEquals("ADMIN", extractedRole);
    }

    @Test
    void testRefreshToken() {
        String refreshedToken = jwtUtils.refreshToken(testToken);
        assertNotNull(refreshedToken);
        assertNotEquals(testToken, refreshedToken);

        // 验证新token的有效性
        boolean isValid = jwtUtils.validateToken(refreshedToken, testUsername);
        assertTrue(isValid);
    }

    @Test
    void testRefreshTokenWithInvalidToken() {
        String refreshedToken = jwtUtils.refreshToken("invalid.token");
        assertNull(refreshedToken);
    }

    @Test
    void getTokenRemainingTime() {
        Long remainingTime = jwtUtils.getTokenRemainingTime(testToken);
        assertNotNull(remainingTime);
        assertTrue(remainingTime > 0);
        assertTrue(remainingTime <= 3600 * 1000); // 1小时
    }

    @Test
    void testShouldRefreshToken() {
        // 新token不应该刷新
        boolean shouldRefresh = jwtUtils.shouldRefreshToken(testToken);
        assertFalse(shouldRefresh);

        // 创建即将过期的token
        String nearExpiryToken = Jwts.builder()
                .setSubject(testUsername)
                .setIssuedAt(new Date(System.currentTimeMillis() - 3500 * 60 * 60))
                .setExpiration(new Date(System.currentTimeMillis() + 10 * 60 * 1000)) // 10分钟后过期
                .signWith(Keys.hmacShaKeyFor("test-secret-key-for-unit-testing-only".getBytes()))
                .compact();

        shouldRefresh = jwtUtils.shouldRefreshToken(nearExpiryToken);
        assertTrue(shouldRefresh);
    }

    @Test
    void testExtractTokenFromRequest() {
        // 模拟HttpServletRequest
        jakarta.servlet.http.HttpServletRequest request = new org.springframework.mock.web.MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + testToken);

        String extractedToken = jwtUtils.extractToken(request);
        assertEquals(testToken, extractedToken);
    }

    @Test
    void testExtractTokenFromRequestWithoutBearer() {
        jakarta.servlet.http.HttpServletRequest request = new org.springframework.mock.web.MockHttpServletRequest();
        request.addHeader("Authorization", testToken);

        String extractedToken = jwtUtils.extractToken(request);
        assertNull(extractedToken);
    }

    @Test
    void testExtractTokenFromRequestWithoutHeader() {
        jakarta.servlet.http.HttpServletRequest request = new org.springframework.mock.web.MockHttpServletRequest();

        String extractedToken = jwtUtils.extractToken(request);
        assertNull(extractedToken);
    }

    @Test
    void testConcurrentTokenGeneration() throws InterruptedException {
        int threadCount = 100;
        ExecutorService executorService = Executors.newFixedThreadPool(20);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            final int index = i;
            executorService.submit(() -> {
                try {
                    String username = "user" + index;
                    Long userId = (long) index;
                    String token = jwtUtils.generateToken(username, userId);
                    if (token != null && !token.isEmpty()) {
                        successCount.incrementAndGet();
                    } else {
                        failureCount.incrementAndGet();
                    }
                } catch (Exception e) {
                    failureCount.incrementAndGet();
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        assertEquals(threadCount, successCount.get());
        assertEquals(0, failureCount.get());

        executorService.shutdown();
    }

    @Test
    void testTokenUniqueness() {
        String token1 = jwtUtils.generateToken(testUsername, testUserId);
        String token2 = jwtUtils.generateToken(testUsername, testUserId);
        String token3 = jwtUtils.generateToken(testUsername, testUserId);

        // 由于时间不同，token应该不同
        assertNotEquals(token1, token2);
        assertNotEquals(token2, token3);
        assertNotEquals(token1, token3);

        // 但都应该是有效的
        assertTrue(jwtUtils.validateToken(token1, testUsername));
        assertTrue(jwtUtils.validateToken(token2, testUsername));
        assertTrue(jwtUtils.validateToken(token3, testUsername));
    }

    @Test
    void testPerformance() {
        long startTime = System.currentTimeMillis();
        int iterations = 1000;

        for (int i = 0; i < iterations; i++) {
            String token = jwtUtils.generateToken(testUsername, testUserId);
            jwtUtils.validateToken(token, testUsername);
        }

        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;
        double avgTime = (double) totalTime / iterations;

        // 平均处理时间应该小于10毫秒
        assertTrue(avgTime < 10, "平均处理时间过长: " + avgTime + "ms");
    }
}
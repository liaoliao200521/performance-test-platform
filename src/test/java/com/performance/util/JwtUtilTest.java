package com.performance.util;

import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {
    
    private JwtUtil jwtUtil;
    
    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        // 设置测试用的密钥和过期时间
        ReflectionTestUtils.setField(jwtUtil, "secret", "test_secret");
        ReflectionTestUtils.setField(jwtUtil, "expiration", 3600L); // 1小时
    }
    
    @Test
    void testGenerateAndExtractToken() {
        String username = "testuser";
        
        // 生成token
        String token = jwtUtil.generateToken(username);
        
        // 验证token不为空
        assertNotNull(token);
        assertFalse(token.isEmpty());
        
        // 从token中提取用户名
        String extractedUsername = jwtUtil.extractUsername(token);
        
        // 验证提取的用户名正确
        assertEquals(username, extractedUsername);
    }
    
    @Test
    void testValidateToken() {
        String username = "testuser";
        
        // 生成token
        String token = jwtUtil.generateToken(username);
        
        // 验证token有效
        Boolean isValid = jwtUtil.validateToken(token, username);
        
        // 验证结果
        assertTrue(isValid);
    }
    
    @Test
    void testValidateTokenWithWrongUsername() {
        String username = "testuser";
        String wrongUsername = "wronguser";
        
        // 生成token
        String token = jwtUtil.generateToken(username);
        
        // 验证token对错误的用户名无效
        Boolean isValid = jwtUtil.validateToken(token, wrongUsername);
        
        // 验证结果
        assertFalse(isValid);
    }
    
    @Test
    void testExtractExpiration() {
        String username = "testuser";
        
        // 生成token
        String token = jwtUtil.generateToken(username);
        
        // 提取过期时间
        Date expiration = jwtUtil.extractExpiration(token);
        
        // 验证过期时间不为空
        assertNotNull(expiration);
        
        // 验证过期时间在未来
        Date now = new Date();
        assertTrue(expiration.after(now));
    }
    
    @Test
    void testExpiredToken() {
        // 创建一个过期的token
        JwtUtil shortExpirationJwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(shortExpirationJwtUtil, "secret", "test_secret");
        ReflectionTestUtils.setField(shortExpirationJwtUtil, "expiration", 1L); // 1秒
        
        String username = "testuser";
        String token = shortExpirationJwtUtil.generateToken(username);
        
        // 等待token过期
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // 验证token已过期
        assertThrows(ExpiredJwtException.class, () -> {
            shortExpirationJwtUtil.extractUsername(token);
        });
    }
}
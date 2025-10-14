package com.performance.service;

import com.performance.model.User;
import com.performance.repository.UserRepository;
import com.performance.service.impl.UserServiceImpl;
import com.performance.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserServiceTest {
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private JwtUtil jwtUtil;
    
    @InjectMocks
    private UserServiceImpl userService;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    void testCreateUser() {
        // 准备测试数据
        User user = new User("testuser", "test@example.com");
        user.setId(1L);
        
        // 设置mock行为
        when(userRepository.save(any(User.class))).thenReturn(user);
        
        // 执行测试
        User result = userService.createUser(user);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("testuser", result.getUsername());
        assertEquals("test@example.com", result.getEmail());
        
        // 验证mock方法被调用
        verify(userRepository).save(any(User.class));
    }
    
    @Test
    void testAuthenticateUserSuccess() {
        // 准备测试数据
        String username = "testuser";
        String token = "jwtToken";
        
        User user = new User(username, "test@example.com");
        
        // 设置mock行为
        when(userRepository.findByUsername(username)).thenReturn(user);
        when(jwtUtil.generateToken(username)).thenReturn(token);
        
        // 执行测试
        String result = userService.authenticateUser(username);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(token, result);
        
        // 验证mock方法被调用
        verify(userRepository).findByUsername(username);
        verify(jwtUtil).generateToken(username);
    }
    
    @Test
    void testAuthenticateUserFailure() {
        // 准备测试数据
        String username = "nonexistent";
        
        // 设置mock行为
        when(userRepository.findByUsername(username)).thenReturn(null);
        
        // 执行测试
        String result = userService.authenticateUser(username);
        
        // 验证结果
        assertNull(result);
        
        // 验证mock方法被调用
        verify(userRepository).findByUsername(username);
        verify(jwtUtil, never()).generateToken(anyString());
    }
    
    @Test
    void testFindByUsername() {
        // 准备测试数据
        String username = "testuser";
        User user = new User(username, "test@example.com");
        
        // 设置mock行为
        when(userRepository.findByUsername(username)).thenReturn(user);
        
        // 执行测试
        User result = userService.findByUsername(username);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(username, result.getUsername());
        
        // 验证mock方法被调用
        verify(userRepository).findByUsername(username);
    }
    
    @Test
    void testGetUserById() {
        // 准备测试数据
        Long userId = 1L;
        User user = new User("testuser", "test@example.com");
        user.setId(userId);
        
        // 设置mock行为
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        
        // 执行测试
        User result = userService.getUserById(userId);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(userId, result.getId());
        assertEquals("testuser", result.getUsername());
        
        // 验证mock方法被调用
        verify(userRepository).findById(userId);
    }
    
    @Test
    void testGetUserByIdNotFound() {
        // 准备测试数据
        Long userId = 1L;
        
        // 设置mock行为
        when(userRepository.findById(userId)).thenReturn(Optional.empty());
        
        // 执行测试
        User result = userService.getUserById(userId);
        
        // 验证结果
        assertNull(result);
        
        // 验证mock方法被调用
        verify(userRepository).findById(userId);
    }
}
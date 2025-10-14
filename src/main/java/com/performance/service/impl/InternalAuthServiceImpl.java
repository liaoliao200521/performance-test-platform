package com.performance.service.impl;

import com.performance.model.User;
import com.performance.repository.UserRepository;
import com.performance.service.InternalAuthService;
import com.performance.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 内部鉴权服务实现类
 * 实现内部网站鉴权逻辑
 */
@Service
public class InternalAuthServiceImpl implements InternalAuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Override
    public boolean authenticateByEmployeeId(String employeeId) {
        User user = userRepository.findByEmployeeId(employeeId);
        return user != null;
    }
    
    @Override
    public boolean authenticateByUsername(String username) {
        User user = userRepository.findByUsername(username);
        return user != null;
    }
    
    @Override
    public void syncInternalUsers() {
        // 实现内部用户同步逻辑
        // 这里可以连接到内部系统的用户目录进行同步
        // 暂时留空
    }
    
    @Override
    public boolean validateInternalToken(String token) {
        try {
            if (token != null && token.startsWith("Bearer ")) {
                String jwtToken = token.substring(7);
                String username = jwtUtil.extractUsername(jwtToken);
                return username != null && !jwtUtil.isTokenExpired(jwtToken);
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }
    
    @Override
    public User getUserFromInternalToken(String token) {
        try {
            if (token != null && token.startsWith("Bearer ")) {
                String jwtToken = token.substring(7);
                String username = jwtUtil.extractUsername(jwtToken);
                if (username != null && !jwtUtil.isTokenExpired(jwtToken)) {
                    return userRepository.findByUsername(username);
                }
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}
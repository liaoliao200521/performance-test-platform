package com.performance.service.impl;

import com.performance.model.User;
import com.performance.repository.UserRepository;
import com.performance.service.UserService;
import com.performance.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 * 实现用户相关的业务逻辑处理
 */
@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Override
    public User createUser(User user) {
        return userRepository.save(user);
    }
    
    @Override
    public User updateUser(Long id, User user) {
        Optional<User> existingUser = userRepository.findById(id);
        if (existingUser.isPresent()) {
            User updatedUser = existingUser.get();
            updatedUser.setUsername(user.getUsername());
            updatedUser.setEmail(user.getEmail());
            updatedUser.setEmployeeId(user.getEmployeeId());
            updatedUser.setDepartment(user.getDepartment());
            updatedUser.setRoles(user.getRoles());
            
            return userRepository.save(updatedUser);
        }
        return null;
    }
    
    @Override
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
    
    @Override
    public User getUserById(Long id) {
        Optional<User> user = userRepository.findById(id);
        return user.orElse(null);
    }
    
    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    @Override
    public Page<User> findUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }
    
    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    
    @Override
    public User findByEmployeeId(String employeeId) {
        return userRepository.findByEmployeeId(employeeId);
    }
    
    @Override
    public void assignRolesToUser(Long userId, List<Long> roleIds) {
        // 这里需要RoleService的支持，暂时留空
    }
    
    // 实现新添加的方法
    
    @Override
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
    
    @Override
    public Page<User> findAll(Pageable pageable) {
        return userRepository.findAll(pageable);
    }
    
    @Override
    public Page<User> findByIsActive(Boolean isActive, Pageable pageable) {
        // 这个方法需要User实体中有isActive字段，暂时返回所有用户
        return userRepository.findAll(pageable);
    }
    
    @Override
    public Set<String> getUserRoles(Long id) {
        Optional<User> user = userRepository.findById(id);
        if (user.isPresent()) {
            return user.get().getRoles().stream()
                    .map(role -> "ROLE_" + role.getName())
                    .collect(Collectors.toSet());
        }
        return Set.of();
    }
    
    @Override
    public void updateDepartment(Long id, String department) {
        Optional<User> user = userRepository.findById(id);
        if (user.isPresent()) {
            User updatedUser = user.get();
            updatedUser.setDepartment(department);
            userRepository.save(updatedUser);
        }
    }
    
    @Override
    public void lockUser(Long id) {
        // 实现用户锁定逻辑
        // 这需要User实体中有locked字段，暂时留空
    }
    
    @Override
    public void unlockUser(Long id) {
        // 实现用户解锁逻辑
        // 这需要User实体中有locked字段，暂时留空
    }
    
    @Override
    public String authenticateUser(String username) {
        User user = userRepository.findByUsername(username);
        if (user != null) {
            // 内部网站鉴权，直接返回JWT token
            return jwtUtil.generateToken(username);
        }
        return null;
    }
    
    @Override
    public User getUserFromToken(String token) {
        try {
            String username = jwtUtil.extractUsername(token);
            return userRepository.findByUsername(username);
        } catch (Exception e) {
            return null;
        }
    }
}
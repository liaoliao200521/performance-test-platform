package com.performance.service;

import com.performance.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * 用户服务接口
 * 负责用户相关的业务逻辑处理
 */
public interface UserService {
    
    /**
     * 创建用户
     */
    User createUser(User user);
    
    /**
     * 更新用户
     */
    User updateUser(Long id, User user);
    
    /**
     * 删除用户
     */
    void deleteUser(Long id);
    
    /**
     * 根据ID获取用户
     */
    User getUserById(Long id);
    
    /**
     * 获取所有用户
     */
    List<User> getAllUsers();
    
    /**
     * 分页查询用户
     */
    Page<User> findUsers(Pageable pageable);
    
    /**
     * 根据用户名查找用户
     */
    User findByUsername(String username);
    
    /**
     * 根据邮箱查找用户
     */
    User findByEmail(String email);
    
    /**
     * 根据员工ID查找用户
     */
    User findByEmployeeId(String employeeId);
    
    /**
     * 为用户分配角色
     */
    void assignRolesToUser(Long userId, List<Long> roleIds);
    
    // 以下是从UserController中调用但缺失的方法
    
    /**
     * 根据ID查找用户（返回Optional）
     */
    Optional<User> findById(Long id);
    
    /**
     * 分页查询所有用户
     */
    Page<User> findAll(Pageable pageable);
    
    /**
     * 根据激活状态分页查询用户
     */
    Page<User> findByIsActive(Boolean isActive, Pageable pageable);
    
    /**
     * 获取用户角色
     */
    Set<String> getUserRoles(Long id);
    
    /**
     * 更新用户部门信息
     */
    void updateDepartment(Long id, String department);
    
    /**
     * 锁定用户
     */
    void lockUser(Long id);
    
    /**
     * 解锁用户
     */
    void unlockUser(Long id);
    
    /**
     * 认证用户（内部网站鉴权）
     */
    String authenticateUser(String username);
    
    /**
     * 从token中获取用户信息
     */
    User getUserFromToken(String token);
}
package com.performance.service;

import com.performance.model.User;

/**
 * 内部鉴权服务接口
 * 负责处理内部网站鉴权逻辑
 */
public interface InternalAuthService {
    
    /**
     * 根据员工ID进行内部鉴权
     */
    boolean authenticateByEmployeeId(String employeeId);
    
    /**
     * 根据用户名进行内部鉴权
     */
    boolean authenticateByUsername(String username);
    
    /**
     * 同步内部用户信息
     */
    void syncInternalUsers();
    
    /**
     * 验证内部系统令牌
     */
    boolean validateInternalToken(String token);
    
    /**
     * 根据内部系统令牌获取用户信息
     */
    User getUserFromInternalToken(String token);
}
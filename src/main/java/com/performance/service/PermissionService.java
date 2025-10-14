package com.performance.service;

import com.performance.model.Permission;

import java.util.List;

/**
 * 权限服务接口
 * 负责权限相关的业务逻辑处理
 */
public interface PermissionService {
    
    /**
     * 创建权限
     */
    Permission createPermission(Permission permission);
    
    /**
     * 更新权限
     */
    Permission updatePermission(Long id, Permission permission);
    
    /**
     * 删除权限
     */
    void deletePermission(Long id);
    
    /**
     * 根据ID获取权限
     */
    Permission getPermissionById(Long id);
    
    /**
     * 获取所有权限
     */
    List<Permission> getAllPermissions();
    
    /**
     * 根据权限名称查找权限
     */
    Permission findByName(String name);
    
    /**
     * 为角色分配权限
     */
    void assignPermissionsToRole(Long roleId, List<Long> permissionIds);
}
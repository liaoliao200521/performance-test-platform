package com.performance.service;

import com.performance.model.Role;

import java.util.List;

/**
 * 角色服务接口
 * 负责角色相关的业务逻辑处理
 */
public interface RoleService {
    
    /**
     * 创建角色
     */
    Role createRole(Role role);
    
    /**
     * 更新角色
     */
    Role updateRole(Long id, Role role);
    
    /**
     * 删除角色
     */
    void deleteRole(Long id);
    
    /**
     * 根据ID获取角色
     */
    Role getRoleById(Long id);
    
    /**
     * 获取所有角色
     */
    List<Role> getAllRoles();
    
    /**
     * 根据角色名称查找角色
     */
    Role findByName(String name);
    
    /**
     * 为角色分配权限
     */
    void assignPermissionsToRole(Long roleId, List<Long> permissionIds);
}
package com.performance.service.impl;

import com.performance.model.Permission;
import com.performance.repository.PermissionRepository;
import com.performance.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 权限服务实现类
 * 实现权限相关的业务逻辑处理
 */
@Service
public class PermissionServiceImpl implements PermissionService {
    
    @Autowired
    private PermissionRepository permissionRepository;
    
    @Override
    public Permission createPermission(Permission permission) {
        return permissionRepository.save(permission);
    }
    
    @Override
    public Permission updatePermission(Long id, Permission permission) {
        Optional<Permission> existingPermission = permissionRepository.findById(id);
        if (existingPermission.isPresent()) {
            Permission updatedPermission = existingPermission.get();
            updatedPermission.setName(permission.getName());
            updatedPermission.setDescription(permission.getDescription());
            return permissionRepository.save(updatedPermission);
        }
        return null;
    }
    
    @Override
    public void deletePermission(Long id) {
        permissionRepository.deleteById(id);
    }
    
    @Override
    public Permission getPermissionById(Long id) {
        Optional<Permission> permission = permissionRepository.findById(id);
        return permission.orElse(null);
    }
    
    @Override
    public List<Permission> getAllPermissions() {
        return permissionRepository.findAll();
    }
    
    @Override
    public Permission findByName(String name) {
        return permissionRepository.findByName(name);
    }
    
    @Override
    public void assignPermissionsToRole(Long roleId, List<Long> permissionIds) {
        // 实现权限分配逻辑
        // 这需要与Role实体进行关联，暂时留空
    }
}
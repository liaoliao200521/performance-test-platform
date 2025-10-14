package com.performance.service.impl;

import com.performance.model.Role;
import com.performance.repository.RoleRepository;
import com.performance.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 角色服务实现类
 * 实现角色相关的业务逻辑处理
 */
@Service
public class RoleServiceImpl implements RoleService {
    
    @Autowired
    private RoleRepository roleRepository;
    
    @Override
    public Role createRole(Role role) {
        return roleRepository.save(role);
    }
    
    @Override
    public Role updateRole(Long id, Role role) {
        Optional<Role> existingRole = roleRepository.findById(id);
        if (existingRole.isPresent()) {
            Role updatedRole = existingRole.get();
            updatedRole.setName(role.getName());
            updatedRole.setDescription(role.getDescription());
            updatedRole.setPermissions(role.getPermissions());
            return roleRepository.save(updatedRole);
        }
        return null;
    }
    
    @Override
    public void deleteRole(Long id) {
        roleRepository.deleteById(id);
    }
    
    @Override
    public Role getRoleById(Long id) {
        Optional<Role> role = roleRepository.findById(id);
        return role.orElse(null);
    }
    
    @Override
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }
    
    @Override
    public Role findByName(String name) {
        return roleRepository.findByName(name);
    }
    
    @Override
    public void assignPermissionsToRole(Long roleId, List<Long> permissionIds) {
        // 实现权限分配逻辑
        // 这里需要PermissionService的支持，暂时留空
    }
}
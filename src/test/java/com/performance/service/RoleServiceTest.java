package com.performance.service;

import com.performance.model.Role;
import com.performance.repository.RoleRepository;
import com.performance.service.impl.RoleServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RoleServiceTest {
    
    @Mock
    private RoleRepository roleRepository;
    
    @InjectMocks
    private RoleServiceImpl roleService;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    void testCreateRole() {
        // 准备测试数据
        Role role = new Role("ADMIN", "Administrator role");
        Role savedRole = new Role("ADMIN", "Administrator role");
        savedRole.setId(1L);
        
        // 设置mock行为
        when(roleRepository.save(any(Role.class))).thenReturn(savedRole);
        
        // 执行测试
        Role result = roleService.createRole(role);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("ADMIN", result.getName());
        assertEquals("Administrator role", result.getDescription());
        
        // 验证mock方法被调用
        verify(roleRepository).save(any(Role.class));
    }
    
    @Test
    void testGetRoleById() {
        // 准备测试数据
        Long roleId = 1L;
        Role role = new Role("ADMIN", "Administrator role");
        role.setId(roleId);
        
        // 设置mock行为
        when(roleRepository.findById(roleId)).thenReturn(Optional.of(role));
        
        // 执行测试
        Role result = roleService.getRoleById(roleId);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(roleId, result.getId());
        assertEquals("ADMIN", result.getName());
        
        // 验证mock方法被调用
        verify(roleRepository).findById(roleId);
    }
    
    @Test
    void testGetRoleByIdNotFound() {
        // 准备测试数据
        Long roleId = 1L;
        
        // 设置mock行为
        when(roleRepository.findById(roleId)).thenReturn(Optional.empty());
        
        // 执行测试
        Role result = roleService.getRoleById(roleId);
        
        // 验证结果
        assertNull(result);
        
        // 验证mock方法被调用
        verify(roleRepository).findById(roleId);
    }
    
    @Test
    void testUpdateRole() {
        // 准备测试数据
        Long roleId = 1L;
        Role existingRole = new Role("USER", "User role");
        existingRole.setId(roleId);
        
        Role updatedRoleData = new Role("ADMIN", "Administrator role");
        
        Role updatedRole = new Role("ADMIN", "Administrator role");
        updatedRole.setId(roleId);
        
        // 设置mock行为
        when(roleRepository.findById(roleId)).thenReturn(Optional.of(existingRole));
        when(roleRepository.save(any(Role.class))).thenReturn(updatedRole);
        
        // 执行测试
        Role result = roleService.updateRole(roleId, updatedRoleData);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(roleId, result.getId());
        assertEquals("ADMIN", result.getName());
        assertEquals("Administrator role", result.getDescription());
        
        // 验证mock方法被调用
        verify(roleRepository).findById(roleId);
        verify(roleRepository).save(any(Role.class));
    }
    
    @Test
    void testUpdateRoleNotFound() {
        // 准备测试数据
        Long roleId = 1L;
        Role updatedRoleData = new Role("ADMIN", "Administrator role");
        
        // 设置mock行为
        when(roleRepository.findById(roleId)).thenReturn(Optional.empty());
        
        // 执行测试
        Role result = roleService.updateRole(roleId, updatedRoleData);
        
        // 验证结果
        assertNull(result);
        
        // 验证mock方法被调用
        verify(roleRepository).findById(roleId);
        verify(roleRepository, never()).save(any(Role.class));
    }
    
    @Test
    void testDeleteRole() {
        // 准备测试数据
        Long roleId = 1L;
        
        // 执行测试
        roleService.deleteRole(roleId);
        
        // 验证mock方法被调用
        verify(roleRepository).deleteById(roleId);
    }
    
    @Test
    void testFindByName() {
        // 准备测试数据
        String roleName = "ADMIN";
        Role role = new Role(roleName, "Administrator role");
        
        // 设置mock行为
        when(roleRepository.findByName(roleName)).thenReturn(role);
        
        // 执行测试
        Role result = roleService.findByName(roleName);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(roleName, result.getName());
        
        // 验证mock方法被调用
        verify(roleRepository).findByName(roleName);
    }
}
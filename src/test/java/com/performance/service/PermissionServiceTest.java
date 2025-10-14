package com.performance.service;

import com.performance.model.Permission;
import com.performance.repository.PermissionRepository;
import com.performance.service.impl.PermissionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PermissionServiceTest {
    
    @Mock
    private PermissionRepository permissionRepository;
    
    @InjectMocks
    private PermissionServiceImpl permissionService;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    void testCreatePermission() {
        // 准备测试数据
        Permission permission = new Permission("USER_READ", "Read user information");
        Permission savedPermission = new Permission("USER_READ", "Read user information");
        savedPermission.setId(1L);
        
        // 设置mock行为
        when(permissionRepository.save(any(Permission.class))).thenReturn(savedPermission);
        
        // 执行测试
        Permission result = permissionService.createPermission(permission);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("USER_READ", result.getName());
        assertEquals("Read user information", result.getDescription());
        
        // 验证mock方法被调用
        verify(permissionRepository).save(any(Permission.class));
    }
    
    @Test
    void testGetPermissionById() {
        // 准备测试数据
        Long permissionId = 1L;
        Permission permission = new Permission("USER_READ", "Read user information");
        permission.setId(permissionId);
        
        // 设置mock行为
        when(permissionRepository.findById(permissionId)).thenReturn(Optional.of(permission));
        
        // 执行测试
        Permission result = permissionService.getPermissionById(permissionId);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(permissionId, result.getId());
        assertEquals("USER_READ", result.getName());
        
        // 验证mock方法被调用
        verify(permissionRepository).findById(permissionId);
    }
    
    @Test
    void testGetPermissionByIdNotFound() {
        // 准备测试数据
        Long permissionId = 1L;
        
        // 设置mock行为
        when(permissionRepository.findById(permissionId)).thenReturn(Optional.empty());
        
        // 执行测试
        Permission result = permissionService.getPermissionById(permissionId);
        
        // 验证结果
        assertNull(result);
        
        // 验证mock方法被调用
        verify(permissionRepository).findById(permissionId);
    }
    
    @Test
    void testUpdatePermission() {
        // 准备测试数据
        Long permissionId = 1L;
        Permission existingPermission = new Permission("USER_READ", "Read user information");
        existingPermission.setId(permissionId);
        
        Permission updatedPermissionData = new Permission("USER_WRITE", "Write user information");
        
        Permission updatedPermission = new Permission("USER_WRITE", "Write user information");
        updatedPermission.setId(permissionId);
        
        // 设置mock行为
        when(permissionRepository.findById(permissionId)).thenReturn(Optional.of(existingPermission));
        when(permissionRepository.save(any(Permission.class))).thenReturn(updatedPermission);
        
        // 执行测试
        Permission result = permissionService.updatePermission(permissionId, updatedPermissionData);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(permissionId, result.getId());
        assertEquals("USER_WRITE", result.getName());
        assertEquals("Write user information", result.getDescription());
        
        // 验证mock方法被调用
        verify(permissionRepository).findById(permissionId);
        verify(permissionRepository).save(any(Permission.class));
    }
    
    @Test
    void testUpdatePermissionNotFound() {
        // 准备测试数据
        Long permissionId = 1L;
        Permission updatedPermissionData = new Permission("USER_WRITE", "Write user information");
        
        // 设置mock行为
        when(permissionRepository.findById(permissionId)).thenReturn(Optional.empty());
        
        // 执行测试
        Permission result = permissionService.updatePermission(permissionId, updatedPermissionData);
        
        // 验证结果
        assertNull(result);
        
        // 验证mock方法被调用
        verify(permissionRepository).findById(permissionId);
        verify(permissionRepository, never()).save(any(Permission.class));
    }
    
    @Test
    void testDeletePermission() {
        // 准备测试数据
        Long permissionId = 1L;
        
        // 执行测试
        permissionService.deletePermission(permissionId);
        
        // 验证mock方法被调用
        verify(permissionRepository).deleteById(permissionId);
    }
    
    @Test
    void testFindByName() {
        // 准备测试数据
        String permissionName = "USER_READ";
        Permission permission = new Permission(permissionName, "Read user information");
        
        // 设置mock行为
        when(permissionRepository.findByName(permissionName)).thenReturn(permission);
        
        // 执行测试
        Permission result = permissionService.findByName(permissionName);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(permissionName, result.getName());
        
        // 验证mock方法被调用
        verify(permissionRepository).findByName(permissionName);
    }
}
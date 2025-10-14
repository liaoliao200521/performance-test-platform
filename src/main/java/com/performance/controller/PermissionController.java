package com.performance.controller;

import com.performance.model.Permission;
import com.performance.service.PermissionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 权限管理控制器
 * 提供权限管理的RESTful API接口
 */
@Api(tags = "权限管理")
@RestController
@RequestMapping("/api/permissions")
@CrossOrigin(origins = "*")
public class PermissionController {
    
    private static final Logger logger = LoggerFactory.getLogger(PermissionController.class);
    
    @Autowired
    private PermissionService permissionService;
    
    /**
     * 创建权限
     */
    @ApiOperation("创建权限")
    @PostMapping
    public ResponseEntity<?> createPermission(@ApiParam("权限信息") @RequestBody Permission permission) {
        try {
            logger.info("Creating permission: {}", permission.getName());
            Permission createdPermission = permissionService.createPermission(permission);
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "message", "权限创建成功",
                    "data", createdPermission
            ));
            
        } catch (Exception e) {
            logger.error("Failed to create permission: {}", permission.getName(), e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "权限创建失败: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 更新权限
     */
    @ApiOperation("更新权限")
    @PutMapping("/{id}")
    public ResponseEntity<?> updatePermission(
            @ApiParam("权限ID") @PathVariable Long id,
            @ApiParam("权限信息") @RequestBody Permission permission) {
        try {
            logger.info("Updating permission: {}", id);
            Permission updatedPermission = permissionService.updatePermission(id, permission);
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "message", "权限更新成功",
                    "data", updatedPermission
            ));
            
        } catch (Exception e) {
            logger.error("Failed to update permission: {}", id, e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "权限更新失败: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 删除权限
     */
    @ApiOperation("删除权限")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePermission(@ApiParam("权限ID") @PathVariable Long id) {
        try {
            logger.info("Deleting permission: {}", id);
            permissionService.deletePermission(id);
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "message", "权限删除成功"
            ));
            
        } catch (Exception e) {
            logger.error("Failed to delete permission: {}", id, e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "权限删除失败: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 获取权限详情
     */
    @ApiOperation("获取权限详情")
    @GetMapping("/{id}")
    public ResponseEntity<?> getPermission(@ApiParam("权限ID") @PathVariable Long id) {
        try {
            logger.info("Getting permission: {}", id);
            Permission permission = permissionService.getPermissionById(id);
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "data", permission
            ));
            
        } catch (Exception e) {
            logger.error("Failed to get permission: {}", id, e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "获取权限失败: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 获取所有权限
     */
    @ApiOperation("获取所有权限")
    @GetMapping
    public ResponseEntity<?> getAllPermissions() {
        try {
            logger.info("Getting all permissions");
            List<Permission> permissions = permissionService.getAllPermissions();
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "data", permissions
            ));
            
        } catch (Exception e) {
            logger.error("Failed to get all permissions", e);
            return ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "message", "获取权限列表失败: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 为角色分配权限
     */
    @ApiOperation("为角色分配权限")
    @PostMapping("/assign-to-role")
    public ResponseEntity<?> assignPermissionsToRole(
            @ApiParam("角色ID") @RequestParam Long roleId,
            @ApiParam("权限ID列表") @RequestBody List<Long> permissionIds) {
        try {
            logger.info("Assigning permissions to role: {}", roleId);
            permissionService.assignPermissionsToRole(roleId, permissionIds);
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "message", "权限分配成功"
            ));
            
        } catch (Exception e) {
            logger.error("Failed to assign permissions to role: {}", roleId, e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "权限分配失败: " + e.getMessage()
            ));
        }
    }
}
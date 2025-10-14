package com.performance.controller;

import com.performance.model.Role;
import com.performance.service.RoleService;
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
 * 角色管理控制器
 * 提供角色管理的RESTful API接口
 */
@Api(tags = "角色管理")
@RestController
@RequestMapping("/api/roles")
@CrossOrigin(origins = "*")
public class RoleController {
    
    private static final Logger logger = LoggerFactory.getLogger(RoleController.class);
    
    @Autowired
    private RoleService roleService;
    
    /**
     * 创建角色
     */
    @ApiOperation("创建角色")
    @PostMapping
    public ResponseEntity<?> createRole(@ApiParam("角色信息") @RequestBody Role role) {
        try {
            logger.info("Creating role: {}", role.getName());
            Role createdRole = roleService.createRole(role);
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "message", "角色创建成功",
                    "data", createdRole
            ));
            
        } catch (Exception e) {
            logger.error("Failed to create role: {}", role.getName(), e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "角色创建失败: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 更新角色
     */
    @ApiOperation("更新角色")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateRole(
            @ApiParam("角色ID") @PathVariable Long id,
            @ApiParam("角色信息") @RequestBody Role role) {
        try {
            logger.info("Updating role: {}", id);
            Role updatedRole = roleService.updateRole(id, role);
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "message", "角色更新成功",
                    "data", updatedRole
            ));
            
        } catch (Exception e) {
            logger.error("Failed to update role: {}", id, e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "角色更新失败: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 删除角色
     */
    @ApiOperation("删除角色")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRole(@ApiParam("角色ID") @PathVariable Long id) {
        try {
            logger.info("Deleting role: {}", id);
            roleService.deleteRole(id);
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "message", "角色删除成功"
            ));
            
        } catch (Exception e) {
            logger.error("Failed to delete role: {}", id, e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "角色删除失败: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 获取角色详情
     */
    @ApiOperation("获取角色详情")
    @GetMapping("/{id}")
    public ResponseEntity<?> getRole(@ApiParam("角色ID") @PathVariable Long id) {
        try {
            logger.info("Getting role: {}", id);
            Role role = roleService.getRoleById(id);
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "data", role
            ));
            
        } catch (Exception e) {
            logger.error("Failed to get role: {}", id, e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "获取角色失败: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 获取所有角色
     */
    @ApiOperation("获取所有角色")
    @GetMapping
    public ResponseEntity<?> getAllRoles() {
        try {
            logger.info("Getting all roles");
            List<Role> roles = roleService.getAllRoles();
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "data", roles
            ));
            
        } catch (Exception e) {
            logger.error("Failed to get all roles", e);
            return ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "message", "获取角色列表失败: " + e.getMessage()
            ));
        }
    }
}
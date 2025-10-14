package com.performance.controller;

import com.performance.model.User;
import com.performance.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 用户管理控制器
 */
@Api(tags = "用户管理")
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {
    
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    
    @Autowired
    private UserService userService;
    
    /**
     * 创建用户
     */
    @ApiOperation("创建用户")
    @PostMapping
    public ResponseEntity<?> createUser(
            @ApiParam("用户信息") @Valid @RequestBody User user) {
        try {
            logger.info("Creating user: {}", user.getUsername());
            User createdUser = userService.createUser(user);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "用户创建成功");
            response.put("data", createdUser);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            logger.error("Failed to create user: {}", user.getUsername(), e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "用户创建失败: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    /**
     * 根据ID获取用户
     */
    @ApiOperation("根据ID获取用户")
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(
            @ApiParam("用户ID") @PathVariable Long id) {
        try {
            logger.info("Getting user by ID: {}", id);
            Optional<User> user = userService.findById(id);
            
            if (!user.isPresent()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "用户不存在");
                
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", user.get());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Failed to get user by ID: {}", id, e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取用户失败: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 更新用户
     */
    @ApiOperation("更新用户")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(
            @ApiParam("用户ID") @PathVariable Long id,
            @ApiParam("用户信息") @Valid @RequestBody User userDetails) {
        try {
            logger.info("Updating user with ID: {}", id);
            User updatedUser = userService.updateUser(id, userDetails);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "用户更新成功");
            response.put("data", updatedUser);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Failed to update user with ID: {}", id, e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "用户更新失败: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    /**
     * 删除用户
     */
    @ApiOperation("删除用户")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(
            @ApiParam("用户ID") @PathVariable Long id) {
        try {
            logger.info("Deleting user with ID: {}", id);
            userService.deleteUser(id);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "用户删除成功");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Failed to delete user with ID: {}", id, e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "用户删除失败: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    /**
     * 分页获取用户列表
     */
    @ApiOperation("分页获取用户列表")
    @GetMapping
    public ResponseEntity<?> getAllUsers(
            @ApiParam("页码") @RequestParam(defaultValue = "0") int page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") int size,
            @ApiParam("排序字段") @RequestParam(defaultValue = "id") String sortBy,
            @ApiParam("排序方向") @RequestParam(defaultValue = "asc") String sortDir) {
        try {
            logger.info("Getting all users with pagination - page: {}, size: {}", page, size);
            
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<User> usersPage = userService.findAll(pageable);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", usersPage.getContent());
            response.put("currentPage", usersPage.getNumber());
            response.put("totalItems", usersPage.getTotalElements());
            response.put("totalPages", usersPage.getTotalPages());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Failed to get users with pagination", e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取用户列表失败: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 根据激活状态获取用户列表
     */
    @ApiOperation("根据激活状态获取用户列表")
    @GetMapping("/status/{isActive}")
    public ResponseEntity<?> getUsersByStatus(
            @ApiParam("激活状态") @PathVariable Boolean isActive,
            @ApiParam("页码") @RequestParam(defaultValue = "0") int page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") int size) {
        try {
            logger.info("Getting users by status: {} - page: {}, size: {}", isActive, page, size);
            
            Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
            Page<User> usersPage = userService.findByIsActive(isActive, pageable);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", usersPage.getContent());
            response.put("currentPage", usersPage.getNumber());
            response.put("totalItems", usersPage.getTotalElements());
            response.put("totalPages", usersPage.getTotalPages());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Failed to get users by status: {}", isActive, e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取用户列表失败: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * 获取用户角色
     */
    @ApiOperation("获取用户角色")
    @GetMapping("/{id}/roles")
    public ResponseEntity<?> getUserRoles(
            @ApiParam("用户ID") @PathVariable Long id) {
        try {
            logger.info("Getting roles for user ID: {}", id);
            java.util.Set<String> roles = userService.getUserRoles(id);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", roles);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Failed to get roles for user ID: {}", id, e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取用户角色失败: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    /**
     * 为用户分配角色
     */
    @ApiOperation("为用户分配角色")
    @PostMapping("/{id}/roles")
    public ResponseEntity<?> assignRolesToUser(
            @ApiParam("用户ID") @PathVariable Long id,
            @ApiParam("角色ID列表") @RequestBody List<Long> roleIds) {
        try {
            logger.info("Assigning roles to user ID: {}", id);
            userService.assignRolesToUser(id, roleIds);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "角色分配成功");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Failed to assign roles to user ID: {}", id, e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "角色分配失败: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    /**
     * 更新用户部门信息
     */
    @ApiOperation("更新用户部门信息")
    @PutMapping("/{id}/department")
    public ResponseEntity<?> updateDepartment(
            @ApiParam("用户ID") @PathVariable Long id,
            @ApiParam("部门信息") @RequestBody Map<String, String> departmentData) {
        try {
            logger.info("Updating department for user ID: {}", id);
            
            String department = departmentData.get("department");
            if (department == null || department.isEmpty()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "部门信息不能为空");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            
            userService.updateDepartment(id, department);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "部门信息更新成功");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Failed to update department for user ID: {}", id, e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "部门信息更新失败: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    /**
     * 锁定用户
     */
    @ApiOperation("锁定用户")
    @PostMapping("/{id}/lock")
    public ResponseEntity<?> lockUser(
            @ApiParam("用户ID") @PathVariable Long id) {
        try {
            logger.info("Locking user ID: {}", id);
            userService.lockUser(id);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "用户锁定成功");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Failed to lock user ID: {}", id, e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "用户锁定失败: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    /**
     * 解锁用户
     */
    @ApiOperation("解锁用户")
    @PostMapping("/{id}/unlock")
    public ResponseEntity<?> unlockUser(
            @ApiParam("用户ID") @PathVariable Long id) {
        try {
            logger.info("Unlocking user ID: {}", id);
            userService.unlockUser(id);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "用户解锁成功");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Failed to unlock user ID: {}", id, e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "用户解锁失败: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
}